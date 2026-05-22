# FyyWindows - Professional Floating Engine

Professional floating window engine for Android with clean modular architecture, license system, and gesture controls.

## Overview

**FyyWindows** is an advanced floating window system designed for developers and power users. It provides:
- Independent floating window system (not tied to Activity lifecycle)
- SHA-256 license validation (Free/Premium/Admin tiers)
- Gesture-based controls (drag, double-tap, long-press)
- Sensor-based activation (accelerometer shake detection)
- Modern Material Design UI with dark theme
- Minimal APK (<20MB) and lightweight footprint (<200MB RAM)

## Quick Start

### Prerequisites
- Android Studio 2024.1 or later
- Android SDK 34
- Minimum Android API 26 (Android 8)
- Java 11 or later

### Project Setup

1. **Clone or Open Project**
   ```bash
   git clone <repo-url>
   cd FyyWindows
   ```

2. **Build the Project**
   ```bash
   ./gradlew assembleDebug
   ```

3. **Install on Device**
   ```bash
   ./gradlew installDebug
   ```

## Architecture

### Modular 7-Layer System

```
┌─────────────────────────────────┐
│  Presentation Layer             │  Activities, UI Components
├─────────────────────────────────┤
│  Control Layer                  │  Controllers
├─────────────────────────────────┤
│  Engine Layer                   │  Floating, Gesture, License, Trigger, Visibility
├─────────────────────────────────┤
│  Service Layer                  │  Foreground, Sensor, Boot Services
├─────────────────────────────────┤
│  Container Layer                │  WebView, App Launcher
├─────────────────────────────────┤
│  Utility Layer                  │  Permissions, Preferences, Memory, Logging
├─────────────────────────────────┤
│  Core Layer                     │  App Lifecycle, Config, Constants, Exceptions
└─────────────────────────────────┘
```

### Package Structure

```
com.rapxcode.fyywindows/
├── core/                    # App lifecycle and config
│   ├── AppCore.java        # App singleton lifecycle
│   ├── Config.java         # Configuration management
│   ├── Constants.java      # All constants
│   └── Exceptions.java     # Custom exceptions
├── ui/                      # Activities and UI
│   ├── BaseActivity.java   # Base activity class
│   ├── LoginActivity.java  # License validation UI
│   └── DashboardActivity.java # Control panel
├── engine/                  # Core engines
│   ├── FloatingEngine.java    # Window management
│   ├── GestureEngine.java     # Touch detection
│   ├── LicenseEngine.java     # License validation
│   ├── TriggerEngine.java     # Shake detection
│   └── VisibilityEngine.java  # Icon control
├── service/                 # Background services
│   ├── BaseService.java       # Base service class
│   ├── FloatingService.java   # Floating window service
│   └── BootReceiver.java      # Boot completion receiver
├── container/               # Content containers
│   ├── WebContainer.java      # WebView wrapper
│   └── AppContainer.java      # App launcher
├── controller/              # Feature controllers
│   ├── FloatingController.java # Floating orchestrator
│   └── FeatureController.java  # Feature gating
└── utils/                   # Utilities
    ├── LogManager.java        # Centralized logging
    ├── PermissionManager.java # Permission checks
    ├── PrefsManager.java      # SharedPreferences wrapper
    ├── MemoryManager.java     # Memory monitoring
    └── DeviceUtils.java       # Device info
```

## Features

### Free Tier
- Basic floating WebView
- Manual activation
- Position/size memory
- Hide/restore icon

### Premium Tier
- All Free features
- Resize controls (width/height sliders)
- Opacity control (30-100%)
- App launcher
- Gesture controls (drag, double-tap, long-press)

### Admin Tier
- All Premium features
- Advanced settings
- Over-the-air update checks (placeholder)
- Developer tools

## License Configuration

### Testing License Keys

The app validates licenses using SHA-256 hashing. Test keys:

- **Free**: `free`
- **Premium**: `premium`
- **Admin**: `admin`

### Adding Release Keys

1. Generate SHA-256 hash of your license key:
   ```bash
   echo -n "your-license-key" | sha256sum
   ```

2. Add hash to [Constants.java](app/src/main/java/com/rapxcode/fyywindows/core/Constants.java):
   ```java
   public static final String YOUR_KEY_HASH = "your_sha256_hash";
   ```

3. Add to `getLicenseLevelFromHash()` method in [LicenseEngine.java](app/src/main/java/com/rapxcode/fyywindows/engine/LicenseEngine.java):
   ```java
   if (YOUR_KEY_HASH.equals(hash)) {
       return Constants.LICENSE_TIER;
   }
   ```

## Workflow

### 1. App Launch
- LoginActivity opens
- User selects login mode (Free/Premium/Admin)
- License validated with SHA-256 hash
- On success → DashboardActivity

### 2. Dashboard Control Panel
- View all available controls based on license
- Start/stop floating window
- Configure floating URL
- Adjust size, opacity (Premium+)
- Launch apps (Premium+)
- Access settings

### 3. Floating Window
- Runs as foreground service (independent of Activity)
- Drag to move (gesture detection)
- Double-tap to minimize
- Long-press to close
- Control bar with quick actions
- WebView or external app content

### 4. Shake Activation
- Accelerometer detects shake (user-configurable)
- 2-second cooldown to prevent spam
- Automatically activates floating window

## Permissions

### Required
- `SYSTEM_ALERT_WINDOW` - Overlay permission
- `FOREGROUND_SERVICE` - Background service
- `INTERNET` - Web content loading
- `QUERY_ALL_PACKAGES` - App launcher

### Optional
- `RECEIVE_BOOT_COMPLETED` - Auto-start on boot
- `WAKE_LOCK` - Keep device awake
- `VIBRATE` - Haptic feedback

## Performance Targets

- **APK Size**: < 20MB
- **RAM Usage**: < 200MB active
- **CPU**: < 5% idle
- **Startup Time**: < 1.5 seconds

## Build Configurations

### Debug Build
```bash
./gradlew assembleDebug
```
- No optimization
- Debuggable APK
- Logging enabled

### Release Build
```bash
./gradlew assembleRelease
```
- ProGuard obfuscation
- Resource shrinking
- Optimized for production

## Testing

### Unit Tests
```bash
./gradlew testDebug
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Debugging

### Enable Logging
All logs tagged with `FyyWindows` for easy filtering:

```bash
adb logcat | grep FyyWindows
```

### Common Issues

**Overlay Permission Denied**
- Settings → Apps → FyyWindows → Display over other apps → Allow

**Floating Window Not Appearing**
- Check overlay permission granted
- Verify INTERNET permission for WebView
- Check logcat for errors

**Shake Detection Not Working**
- Device must have accelerometer
- Check sensor availability in settings
- Adjust shake sensitivity slider

## Security & Privacy

- ✅ No personal data collection
- ✅ No telemetry or analytics
- ✅ No ads or trackers
- ✅ Offline-first operation
- ✅ SHA-256 license validation (no plaintext keys)
- ✅ Respects Android security policies

## Future Roadmap

- AI Module integration framework
- Shizuku integration for advanced features
- ADB control interface
- Plugin architecture
- Multiple floating windows
- Custom gesture mapping
- Advanced developer tools

## Development

### Code Quality Standards
- Production-ready code
- Comprehensive comments
- No hardcoded values (use Constants)
- Proper exception handling
- Memory leak prevention
- Clean Java naming conventions

### Architecture Principles
- **Modular Design**: Each layer has single responsibility
- **Dependency Injection**: Singletons for shared resources
- **Lifecycle Management**: Proper onCreate/onDestroy patterns
- **Memory Safety**: Destroy views, prevent leaks
- **Permission First**: Check before using permissions

## Contributing

1. Follow existing code style
2. Add comments for non-obvious logic
3. Test on multiple API levels (26-34)
4. Update relevant documentation
5. Ensure no memory leaks

## License

FyyWindows - Professional Floating Engine  
Version 1.0 Foundation Build

**Developer**: RapXCode  
**Engine**: Fyy Floating Engine (FYE)

---

**Last Updated**: April 4, 2026
