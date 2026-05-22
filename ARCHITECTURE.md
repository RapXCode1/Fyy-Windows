# FyyWindows Architecture Documentation

## System Design Overview

FyyWindows employs a **Clean Architecture** pattern with 7 discrete layers, each with a specific responsibility. This design ensures:
- **Maintainability**: Clear separation of concerns
- **Testability**: Each layer can be tested independently
- **Scalability**: Easy to add new features
- **Reusability**: Components can be used across the app

## Layer Breakdown

### 1. Core Layer (Foundation)
**Location**: `com.rapxcode.fyywindows.core`

Provides the foundation for the entire application:
- **AppCore.java**: Singleton managing app initialization and lifecycle
  - Initializes Config, logging, and global state
  - Manages API level checks
  - Thread-safe singleton pattern
- **Config.java**: Centralized configuration management
  - Wraps SharedPreferences with type safety
  - Manages license levels
  - Feature availability checks
- **Constants.java**: All magic strings, numbers, and configuration values
  - API levels
  - Permission strings
  - License hashes
  - Floating window dimensions
  - SharedPreferences keys
- **Exceptions.java**: Custom exception hierarchy
  - PermissionDeniedException
  - LicenseException
  - ServiceException
  - WindowException
  - SensorException

### 2. Utility Layer (Support Services)
**Location**: `com.rapxcode.fyywindows.utils`

Provides utilities for common operations:
- **LogManager.java**: Centralized logging with tag prefix
  - All logs tagged with "FyyWindows" for easy filtering
  - Methods for debug, info, warning, error levels
  - Optional Throwable parameter for stack traces
- **PermissionManager.java**: Runtime permission checking
  - isPermissionGranted(permission)
  - Specific checks (overlay, foreground, internet)
  - Throws exception if permission not granted
  - API level aware
- **PrefsManager.java**: SharedPreferences wrapper
  - Type-safe getter/setter methods
  - Automatic bounds checking
  - Default value handling
  - Grouped methods by feature
- **MemoryManager.java**: Memory monitoring and management
  - getCurrentMemoryUsageMB()
  - isMemoryExceeded()
  - getMemoryUsagePercent()
  - Triggers GC when needed
- **DeviceUtils.java**: Device information and capabilities
  - Device model, manufacturer
  - API level detection
  - Sensor availability checks
  - Memory metrics

### 3. Engine Layer (Core Business Logic)
**Location**: `com.rapxcode.fyywindows.engine`

Implements core features:
- **FloatingEngine.java**: Window management
  - Uses WindowManager API with TYPE_APPLICATION_OVERLAY
  - Handles window creation, positioning, sizing, opacity
  - LayoutParams configuration for overlay
  - Position/size persistence
  - Memory leak prevention
- **GestureEngine.java**: Touch input detection
  - GestureDetector for multi-touch events
  - Callbacks: onDrag, onDoubleTap, onLongPress
  - Smooth motion without lag
  - Debouncing and cooldown timers
- **LicenseEngine.java**: License validation
  - SHA-256 hashing of license keys
  - License level determination
  - Persistence via PrefsManager
  - Offline (no network) validation
  - Demo mode support for testing
- **TriggerEngine.java**: Sensor-based activation
  - Accelerometer listening
  - Shake detection with configurable threshold
  - Cooldown timer (2 seconds)
  - OnShakeListener callback interface
  - Thread-safe sensor event handling
- **VisibilityEngine.java**: App icon control
  - PackageManager component disabling
  - Hide/restore icon functionality
  - State persistence
  - Graceful error handling

### 4. Service Layer (Background Operations)
**Location**: `com.rapxcode.fyywindows.service`

Background services for persistent operations:
- **BaseService.java**: Abstract base service
  - Common lifecycle handling
  - Logging framework
  - START_STICKY behavior
- **FloatingService.java**: Foreground service for floating window
  - Manages floating window lifecycle
  - Creates foreground notification with actions
  - WebView initialization and cleanup
  - NotificationChannel creation (Android 8+)
  - Handles notification actions via intent
- **BootReceiver.java**: Boot completion receiver
  - Listens for Intent.ACTION_BOOT_COMPLETED
  - Can auto-start floating (optional)
  - Must be exported=true in manifest

### 5. Container Layer (Content Management)
**Location**: `com.rapxcode.fyywindows.container`

Manages content within floating window:
- **WebContainer.java**: WebView wrapper
  - WebView lifecycle management
  - URL loading and reloading
  - JavaScript enabled
  - Custom WebViewClient for error handling
  - Proper destroy() cleanup
- **AppContainer.java**: External app launcher
  - PackageManager app querying
  - ApplicationInfo parsing
  - App icon and metadata retrieval
  - Safe intent launching with error handling
  - Filters out system apps

### 6. Control Layer (Feature Orchestration)
**Location**: `com.rapxcode.fyywindows.controller`

High-level feature management:
- **FloatingController.java**: Floating window orchestrator
  - startFloating() - starts service
  - stopFloating() - stops service
  - updateSize, updateOpacity, updateURL
  - Permission and state validation
  - Intent-based service communication
- **FeatureController.java**: Feature availability gating
  - Feature name constants
  - isFeatureAvailable(feature) - license and permission checks
  - Tier-specific feature matrix
  - Access logging

### 7. Presentation Layer (User Interface)
**Location**: `com.rapxcode.fyywindows.ui`

Activities and user interfaces:
- **BaseActivity.java**: Abstract base activity
  - Common initialization (logging, config)
  - Toast helper methods
  - Lifecycle logging
- **LoginActivity.java**: License validation UI
  - Three login modes (Free/Premium/Admin)
  - License key input
  - Validation with error handling
  - Navigation to DashboardActivity on success
- **DashboardActivity.java**: Control panel
  - Floating window controls
  - Feature toggles (license-gated)
  - URL configuration
  - Size/opacity sliders (Premium+)
  - App launcher (Premium+)
  - Settings navigation

## Key Design Patterns

### 1. Singleton Pattern
Used for all managers and engines:
```java
public static synchronized EngineClass getInstance() {
    if (instance == null) {
        instance = new EngineClass();
    }
    return instance;
}
```
**Benefit**: Single resource access, thread-safe, lazy initialization

### 2. Factory Pattern
AppContainer uses factory method pattern:
```java
public static List<AppInfo> getInstalledApps()
```
**Benefit**: Centralized object creation

### 3. Observer Pattern
Event-driven architecture:
```java
// GestureEngine
public interface OnGestureListener {
    void onDrag(int x, int y);
    void onDoubleTap();
    void onLongPress();
}
```
**Benefit**: Decoupled event handling

### 4. Strategy Pattern
Different license tiers have different feature sets
**Benefit**: Runtime behavior change based on license

## Lifecycle Management

### App Startup Flow
```
Application.onCreate()
  ├─ AppCore.init(this)
  ├─ Config initialization
  ├─ Logging setup
  └─ Global state ready

LoginActivity.onCreate()
  ├─ Load license config
  ├─ Show login options
  └─ Wait for user input

[User selects login mode]
  ├─ LicenseEngine.validateLicense()
  ├─ SHA-256 validation
  ├─ Store license level
  └─ Navigate to DashboardActivity

DashboardActivity.onCreate()
  ├─ Load feature config based on license
  ├─ Show available controls
  ├─ Register listeners
  └─ Ready for user interaction
```

### Floating Window Lifecycle
```
User taps "Activate Floating"
  ├─ FloatingController.startFloating()
  ├─ Context.startForegroundService()
  └─ Intent to FloatingService

FloatingService.onStartCommand()
  ├─ FloatingEngine.createFloatingView()
  ├─ WindowManager.addView()
  ├─ Create WebContainer
  ├─ Load WebView content
  ├─ Start foreground notification
  └─ Return START_STICKY

[Floating window active]
  ├─ GestureEngine detects touches
  ├─ User can drag, resize, etc.
  └─ Service persists across activity lifecycle

User taps "Close" or notification action
  ├─ FloatingController.stopFloating()
  ├─ FloatingService.stopFloating()
  ├─ WebView.destroy()
  ├─ FloatingEngine.removeFloatingView()
  ├─ WindowManager.removeView()
  └─ Service stops gracefully
```

## State Management

### SharedPreferences Structure
```
FyyWindowsPrefs {
  license_level              // "FREE", "PREMIUM", or "ADMIN"
  floating_width             // int (150-800)
  floating_height            // int (150-1000)
  floating_pos_x             // int
  floating_pos_y             // int
  floating_opacity           // int (30-100)
  default_url                // String (default: "https://google.com")
  floating_enabled           // boolean
  shake_enabled              // boolean
  anti_detection             // boolean
  icon_hidden                // boolean
  shake_sensitivity          // int (0-100)
}
```

### Runtime State
- **FloatingEngine**: Current window position, size, opacity
- **TriggerEngine**: Last shake time, sensor listener registration
- **LicenseEngine**: Current license level (backed by SharedPreferences)

## Memory Management

### Prevention Strategies
- **WebView Lifecycle**: Properly destroy in onDestroy
- **View References**: No static references to views
- **Sensor Listeners**: Unregister in onDestroy
- **Callback Cleanup**: Clear listeners in destroy methods
- **Memory Monitoring**: Trigger GC when limit exceeded

### Target Metrics
- APK Size: < 20MB (ProGuard obfuscation)
- RAM Usage: < 200MB active
- CPU: < 5% idle
- Startup Time: < 1.5 seconds

## Security Considerations

### License Validation
- Offline-only (no network verification needed)
- SHA-256 hashing (no plaintext keys stored)
- Hash comparison in secure method
- License level persisted in SharedPreferences

### Permissions
- All permissions declared in manifest
- Runtime permission checks before use
- Clear error messages for denied permissions
- Graceful fallback when permission not available

### Privacy
- No personal data collection
- No telemetry/analytics
- No external requests (offline-first)
- No ads or trackers
- Respects Android overlay policy

## Testing Strategy

### Unit Tests
- **LicenseEngineTest**: Validation logic
- **PrefsManagerTest**: Preference operations
- **DeviceUtilsTest**: Device info accuracy
- **MemoryManagerTest**: Memory monitoring

### Instrumented Tests
- **FloatingServiceTest**: Service lifecycle
- **DashboardActivityTest**: UI interactions (Espresso)
- **GestureDetectionTest**: Touch event handling
- **PermissionTest**: Runtime permission checks

## Future Extensions

### AI Module Integration
Placeholder interface for future AI capabilities:
```java
public interface AIModule {
    void initializeAI();
    void processUserInput(String input);
    String generateResponse();
}
```

### Shizuku Integration
Support for privileged operations via Shizuku

### Plugin Architecture
Dynamic module loading framework

---

**Document Version**: 1.0  
**Last Updated**: April 4, 2026
