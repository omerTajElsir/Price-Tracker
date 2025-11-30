# Price Tracker

A real-time stock price tracking Android application built with Jetpack Compose. The app connects to a WebSocket server to receive live stock price updates and displays them in a clean, modern UI with support for dark and light themes.

## Features

- Real-time stock price tracking via WebSocket
- Automatic reconnection with exponential backoff
- Modern Material Design 3 UI with dark/light theme support
- Smooth animations and visual feedback for price changes
- Clean architecture with separation of concerns
- Comprehensive unit tests

## Screenshots

<img src="screenshots/light-connected.png" width="30%" alt="Light Theme Connected"> <img src="screenshots/dark-connected.png" width="30%" alt="Dark Theme Connected"> <img src="screenshots/disconnected.png" width="30%" alt="Disconnected State">

### App Demo
![App Recording](screenshots/recording.gif)

## How to Run

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK 17** or later
- **Android SDK** with API level 24 (Android 7.0) or higher
- **Gradle** 8.12.3 or compatible version

### Setup Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd PriceTracker
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the `PriceTracker` directory
   - Wait for Gradle sync to complete

3. **Sync Gradle dependencies**
   ```bash
   ./gradlew build
   ```
   Or use Android Studio's "Sync Project with Gradle Files" option

4. **Run the app**
   - Connect an Android device via USB with USB debugging enabled, or
   - Start an Android emulator (API 24 or higher)
   - Click the "Run" button in Android Studio, or
   - Execute from command line:
     ```bash
     ./gradlew installDebug
     ```

### Building from Command Line

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing configuration)
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test
```

## Architecture

The application follows **Clean Architecture** principles with clear separation between layers:

### Layer Structure

```
app/src/main/java/com/example/pricetracker/
├── core/                    # Core utilities and shared components
│   ├── designsystem/        # UI components and theming
│   ├── network/             # WebSocket client and reconnection logic
│   └── util/                # Constants, dispatchers, logging
├── di/                      # Dependency injection (manual DI)
├── feature/
│   └── stocklist/
│       ├── data/            # Data layer
│       │   ├── datasource/  # WebSocket data source
│       │   ├── mapper/      # DTO to domain mapping
│       │   ├── model/       # Data models (DTOs)
│       │   ├── repository/  # Repository implementation
│       │   └── util/        # Price generator (mock)
│       ├── domain/          # Domain layer
│       │   ├── model/       # Domain models
│       │   ├── repository/  # Repository interface
│       │   └── usecase/     # Business logic use cases
│       └── presentation/   # Presentation layer
│           ├── component/   # Reusable UI components
│           └── *.kt         # ViewModel, State, Screen
└── MainActivity.kt          # Application entry point
```

### Architecture Components

#### 1. **Presentation Layer**
- **ViewModel**: Manages UI state and handles user intents
- **State**: Immutable state objects using Kotlin data classes
- **Screen**: Jetpack Compose UI components
- **Intent**: User actions (start/stop tracking, retry connection)

#### 2. **Domain Layer**
- **Use Cases**: Encapsulate business logic
  - `StartTrackingUseCase`: Initiates WebSocket connection
  - `StopTrackingUseCase`: Closes WebSocket connection
  - `ObserveStocksUseCase`: Observes stock price updates
  - `ObserveConnectionUseCase`: Observes connection status
- **Repository Interface**: Abstraction for data operations
- **Domain Models**: Business entities (Stock, ConnectionStatus, PriceChange)

#### 3. **Data Layer**
- **Repository Implementation**: Coordinates data sources
- **Data Source**: WebSocket client wrapper
- **Mappers**: Convert DTOs to domain models
- **Price Generator**: Mock price generator for demonstration

#### 4. **Core Layer**
- **WebSocketClient**: Handles WebSocket connections with OkHttp
- **ReconnectionStrategy**: Exponential backoff reconnection logic
- **Design System**: Reusable UI components and theming

### Data Flow

```
User Action (Intent)
    ↓
ViewModel (handles intent)
    ↓
Use Case (business logic)
    ↓
Repository (data coordination)
    ↓
DataSource (WebSocket)
    ↓
WebSocketClient (OkHttp)
    ↓
[Network Response]
    ↓
Repository (maps DTO → Domain)
    ↓
Use Case (returns Flow)
    ↓
ViewModel (updates State)
    ↓
Compose UI (reacts to state)
```

### Key Technologies

- **Jetpack Compose**: Modern declarative UI framework
- **Kotlin Coroutines & Flow**: Asynchronous programming
- **OkHttp**: HTTP client with WebSocket support
- **Gson**: JSON serialization/deserialization
- **Material Design 3**: Modern design system
- **MVVM Pattern**: Architecture pattern for UI

## Assumptions and Trade-offs

### Assumptions

1. **WebSocket Endpoint**: The app assumes a WebSocket server at `wss://ws.postman-echo.com/raw` that echoes messages back. In production, this would be replaced with a real stock price WebSocket API.

2. **Mock Price Generation**: Since the demo uses Postman Echo (which doesn't provide real stock data), the app generates mock stock prices locally and sends them through the WebSocket. The server echoes them back, simulating a real-time feed.

3. **Stock Symbols**: The app uses a predefined list of 25 tech stock symbols (AAPL, GOOG, TSLA, etc.). In production, this would be configurable or fetched from an API.

4. **Price Update Frequency**: Stock prices update every 2 seconds (`UPDATE_INTERVAL_MS`). This is configurable via `Constants.StockPrice.UPDATE_INTERVAL_MS`.

5. **Sorting Optimization**: The repository only re-sorts the stock list when:
   - A new stock is added
   - Price changes exceed a threshold (0.01)
   - This optimization reduces unnecessary UI recompositions.

### Trade-offs

1. **Manual Dependency Injection**: 
   - **Trade-off**: Manual DI via `AppModule` object instead of using Dagger/Hilt or Koin
   - **Reason**: Simplicity for a small project; easier to understand and maintain
   - **Impact**: Less scalable for larger projects; would benefit from DI framework at scale

2. **In-Memory Caching**:
   - **Trade-off**: Stock prices are cached in memory using a `LinkedHashMap`
   - **Reason**: Fast access and simple implementation
   - **Impact**: Data is lost on app restart; no persistence layer

3. **No Local Database**:
   - **Trade-off**: No Room database or local storage
   - **Reason**: Focus on real-time updates; historical data not required for MVP
   - **Impact**: Cannot show price history or offline functionality

4. **Exponential Backoff Reconnection**:
   - **Trade-off**: Exponential backoff with max delay of 30 seconds
   - **Reason**: Prevents battery drain and server overload
   - **Impact**: Users may wait up to 30 seconds for reconnection in worst case

5. **Message Buffer Size**:
   - **Trade-off**: WebSocket message buffer capacity of 64 with `DROP_OLDEST` strategy
   - **Reason**: Prevents memory issues during high-frequency updates
   - **Impact**: Old messages may be dropped if buffer fills up (unlikely in normal operation)

6. **Single Activity Architecture**:
   - **Trade-off**: Single `MainActivity` with Compose navigation
   - **Reason**: Simplicity for a single-screen app
   - **Impact**: Would need navigation component for multi-screen expansion

7. **No Error Recovery UI**:
   - **Trade-off**: Errors are shown via Snackbar, but no detailed error screens
   - **Reason**: Focus on core functionality
   - **Impact**: Limited error context for users

8. **Testing Strategy**:
   - **Trade-off**: Unit tests focus on business logic; limited UI tests
   - **Reason**: Faster development cycle
   - **Impact**: Less coverage of UI interactions and edge cases

## Configuration

### Constants

Key configuration values can be modified in `Constants.kt`:

```kotlin
// WebSocket Configuration
WebSocket.DEFAULT_ENDPOINT = "wss://ws.postman-echo.com/raw"
WebSocket.MESSAGE_BUFFER_CAPACITY = 64

// Stock Price Updates
StockPrice.UPDATE_INTERVAL_MS = 2_000L
StockPrice.PRICE_CHANGE_THRESHOLD = 0.01

// Reconnection Strategy
Reconnection.BASE_DELAY_MS = 1_000L
Reconnection.MAX_DELAY_MS = 30_000L
Reconnection.MAX_EXPONENT = 5
```

### Network Timeouts

Network timeouts are configured in `AppModule.kt`:

```kotlin
CONNECT_TIMEOUT_SECONDS = 10L
READ_TIMEOUT_SECONDS = 30L
WRITE_TIMEOUT_SECONDS = 30L
```

## Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

The project includes:
- Unit tests for ViewModel, Repository, and Use Cases
- Mock WebSocket client for testing
- Coroutine test utilities

## Project Structure Highlights

- **Clean Architecture**: Clear separation of concerns across layers
- **Reactive Programming**: Uses Kotlin Flow for reactive data streams
- **State Management**: Immutable state with StateFlow
- **Error Handling**: Comprehensive error handling with try-catch and Flow operators
- **Resource Management**: Proper cleanup of coroutines and WebSocket connections
- **Design System**: Reusable components with consistent theming

## Future Enhancements

Potential improvements for production:

- [ ] Real stock price API integration
- [ ] Local database for price history
- [ ] User-configurable stock watchlist
- [ ] Price alerts and notifications
- [ ] Offline mode with cached data
- [ ] Dependency injection framework (Hilt/Koin)
- [ ] Multi-module architecture
- [ ] Comprehensive UI tests
- [ ] Analytics and crash reporting
- [ ] Widget support for home screen

## License

This project is provided as-is for demonstration purposes.

