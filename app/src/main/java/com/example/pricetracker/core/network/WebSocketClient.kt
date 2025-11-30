package com.example.pricetracker.core.network

import com.example.pricetracker.core.util.Constants
import com.example.pricetracker.core.util.CoroutineDispatchers
import com.example.pricetracker.core.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class WebSocketClient(
    private val okHttpClient: OkHttpClient,
    private val dispatchers: CoroutineDispatchers = CoroutineDispatchers.Default,
    private val endpoint: String = DEFAULT_ENDPOINT,
    private val reconnectionStrategy: ReconnectionStrategy = ReconnectionStrategy()
) {

    private var scopeJob = SupervisorJob()
    private var scope = CoroutineScope(scopeJob + dispatchers.io)
    private val _connectionState = MutableStateFlow<WebSocketState>(WebSocketState.Disconnected)
    val connectionState: StateFlow<WebSocketState> = _connectionState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = Constants.WebSocket.MESSAGE_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var shouldReconnect = false

    suspend fun start() = withContext(dispatchers.io) {
        // Recreate scope if it was cancelled
        if (scopeJob.isActive.not()) {
            scopeJob = SupervisorJob()
            scope = CoroutineScope(scopeJob + dispatchers.io)
        }
        if (shouldReconnect && webSocket != null) return@withContext
        shouldReconnect = true
        reconnectionStrategy.reset()
        connectInternal()
    }

    suspend fun stop() = withContext(dispatchers.io) {
        Logger.d("Stopping WebSocket connection")
        shouldReconnect = false
        reconnectJob?.cancel()
        reconnectJob = null
        webSocket?.close(Constants.WebSocket.CLOSE_CODE_NORMAL, null)
        webSocket = null
        _connectionState.value = WebSocketState.Disconnected
        // Cancel the scope job for cleanup - it will be recreated in start() if needed
        scopeJob.cancel()
    }

    fun send(message: String): Boolean {
        val sent = webSocket?.send(message) ?: false
        if (!sent) {
            Logger.w("Failed to send WebSocket message")
        }
        return sent
    }

    private fun connectInternal() {
        if (webSocket != null) return
        Logger.d("Connecting to WebSocket: $endpoint")
        _connectionState.value = WebSocketState.Connecting
        val request = Request.Builder().url(endpoint).build()
        webSocket = okHttpClient.newWebSocket(request, socketListener)
    }

    private val socketListener = object : WebSocketListener() {

        override fun onOpen(webSocket: WebSocket, response: Response) {
            reconnectionStrategy.reset()
            Logger.i("WebSocket connected to $endpoint")
            _connectionState.value = WebSocketState.Connected(endpoint)
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            val emitted = _messages.tryEmit(text)
            if (!emitted) {
                Logger.w("WebSocket message buffer full, dropping message")
            }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(code, reason)
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            Logger.i("WebSocket closed: code=$code, reason=$reason")
            this@WebSocketClient.webSocket = null
            if (shouldReconnect) {
                scheduleReconnect()
            } else {
                _connectionState.value = WebSocketState.Disconnected
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            Logger.e("WebSocket connection failed", t)
            this@WebSocketClient.webSocket = null
            _connectionState.value = WebSocketState.Failed(t)
            if (shouldReconnect) {
                scheduleReconnect()
            }
        }
    }

    private fun scheduleReconnect() {
        reconnectJob?.cancel()
        val schedule = reconnectionStrategy.next()
        Logger.d("Scheduling reconnect: attempt=${schedule.attempt}, delay=${schedule.delayMs}ms")
        _connectionState.value = WebSocketState.Reconnecting(
            attempt = schedule.attempt,
            delayMs = schedule.delayMs
        )
        // Recreate scope if it was cancelled
        if (scopeJob.isActive.not()) {
            scopeJob = SupervisorJob()
            scope = CoroutineScope(scopeJob + dispatchers.io)
        }
        reconnectJob = scope.launch {
            delay(schedule.delayMs)
            if (shouldReconnect) {
                connectInternal()
            }
        }
    }

    companion object {
        private const val DEFAULT_ENDPOINT = Constants.WebSocket.DEFAULT_ENDPOINT
    }
}

