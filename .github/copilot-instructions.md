# FyyWindows Development Instructions

## Project Overview
FyyWindows - Professional Floating Window Engine for Android (Pure Java, Clean Modular Architecture)

## Key Principles
- **Stability First**: Prioritize stability over visuals
- **Performance**: <20MB APK, <200MB RAM, <5% idle CPU
- **Clean Architecture**: Modular 7-layer system (Presentation, Control, Engine, Service, Container, Utility, Core)
- **Maintainability**: Production-ready code with comments, no hardcoding

## Package Structure
- `com.rapxcode.fyywindows.core` - App lifecycle, config, constants, exceptions
- `com.rapxcode.fyywindows.ui` - Activities (LoginActivity, DashboardActivity)
- `com.rapxcode.fyywindows.engine` - Floating/Gesture/License/Trigger/Visibility engines
- `com.rapxcode.fyywindows.service` - Foreground/Sensor/Boot services
- `com.rapxcode.fyywindows.container` - WebView/App containers, floating layout
- `com.rapxcode.fyywindows.controller` - FloatingController, FeatureController
- `com.rapxcode.fyywindows.utils` - PermissionManager, PrefsManager, MemoryManager, DeviceUtils, LogManager

## Build Config
- Gradle: 8.x
- Target SDK: 34
- Min SDK: 26 (Android 8)
- Language: Pure Java
- Theme: Material Design Dark

## Implementation Status
- [ ] Phase 1: Gradle Configuration
- [ ] Phase 2: Core Architecture Foundation
- [ ] Phase 3: Authentication & License System
- [ ] Phase 4: Dashboard UI & Control Panel
- [ ] Phase 5: Floating Engine Core
- [ ] Phase 6: Service Layer & Background Management
- [ ] Phase 7: Visibility & Utility Engines
- [ ] Phase 8: Utility & Settings Infrastructure
- [ ] Phase 9: Polish, Testing & Documentation
