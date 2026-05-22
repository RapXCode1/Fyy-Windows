package com.rapxcode.fyywindows.core;

/**
 * Application-wide constants.
 * Centralized repository for all magic strings, numbers, and configuration values.
 */
public final class Constants {
    
    private Constants() {
        // Prevent instantiation
        throw new AssertionError("Cannot instantiate Constants");
    }
    
    // ==================== App Information ====================
    public static final String APP_NAME = "FyyWindows";
    public static final String APP_DEVELOPER = "RapXCode";
    public static final String ENGINE_NAME = "Fyy Floating Engine";
    public static final String ENGINE_VERSION = "1.0";
    public static final int APP_VERSION_CODE = 1;
    public static final String APP_VERSION_NAME = "1.0.0";
    
    // ==================== Security Hashes (SHA-256) ====================
    // Admin PIN "3257" — SHA-256 hash (never store plaintext PIN)
    public static final String ADMIN_PIN_HASH = "7a08026f5328ca14b8ec99879f09cc2965be1800cbf33c5ec6f98a1c576c2e5";
    // Note: To change PIN, compute SHA-256 of new PIN and update this constant.
    
    // ==================== API Levels ====================
    public static final int MIN_SDK = 26;
    public static final int TARGET_SDK = 34;
    public static final int ANDROID_8 = 26;
    public static final int ANDROID_11 = 30;
    public static final int ANDROID_12 = 31;
    public static final int ANDROID_13 = 33;
    
    // ==================== Permissions ====================
    public static final String PERMISSION_OVERLAY = "android.permission.SYSTEM_ALERT_WINDOW";
    public static final String PERMISSION_FOREGROUND_SERVICE = "android.permission.FOREGROUND_SERVICE";
    public static final String PERMISSION_INTERNET = "android.permission.INTERNET";
    public static final String PERMISSION_QUERY_PACKAGES = "android.permission.QUERY_ALL_PACKAGES";
    public static final String PERMISSION_BOOT_COMPLETED = "android.permission.RECEIVE_BOOT_COMPLETED";
    public static final String PERMISSION_WAKE_LOCK = "android.permission.WAKE_LOCK";
    public static final String PERMISSION_VIBRATE = "android.permission.VIBRATE";
    
    // ==================== License Levels ====================
    public static final String LICENSE_FREE = "FREE";
    public static final String LICENSE_PREMIUM = "PREMIUM";
    public static final String LICENSE_ADMIN = "ADMIN";
    
    // ==================== License SHA-256 Hashes ====================
    // Example valid licenses for testing (all hashed with SHA-256)
    public static final String FREE_KEY_HASH = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"; // empty hash for demo
    public static final String PREMIUM_KEY_HASH = "29599be933750365966a0677feacbf69d48cdc64ac3c22ec1b02bc78cf3ddbde";
    public static final String ADMIN_KEY_HASH = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";
    
    // ==================== Floating Window ====================
    public static final int FLOATING_DEFAULT_WIDTH = 300;
    public static final int FLOATING_DEFAULT_HEIGHT = 400;
    public static final int FLOATING_MIN_WIDTH = 150;
    public static final int FLOATING_MIN_HEIGHT = 150;
    public static final int FLOATING_MAX_WIDTH = 800;
    public static final int FLOATING_MAX_HEIGHT = 1000;
    public static final int FLOATING_CONTROL_BAR_HEIGHT = 48;
    public static final int FLOATING_RESIZE_CORNER_SIZE = 32;
    public static final int FLOATING_DEFAULT_OPACITY = 100; // 0-100%
    public static final int FLOATING_MIN_OPACITY = 30;
    public static final int FLOATING_MAX_OPACITY = 100;
    
    // ==================== Default URLs ====================
    public static final String DEFAULT_FLOATING_URL = "https://google.com";
    
    // ==================== Sensor Configuration ====================
    public static final int SHAKE_THRESHOLD = 50; // Default sensitivity (0-100)
    public static final int SHAKE_COOLDOWN_MS = 2000; // 2 second cooldown
    
    // ==================== Performance Targets ====================
    public static final long APK_SIZE_LIMIT_MB = 20;
    public static final long MEMORY_USAGE_LIMIT_MB = 200;
    public static final int CPU_IDLE_MAX_PERCENT = 5;
    public static final long FLOATING_STARTUP_TIMEOUT_MS = 1500;
    
    // ==================== SharedPreferences Keys ====================
    public static final String PREFS_NAME = "FyyWindowsPrefs";
    public static final String PREF_LICENSE_LEVEL = "license_level";
    public static final String PREF_FLOATING_WIDTH = "floating_width";
    public static final String PREF_FLOATING_HEIGHT = "floating_height";
    public static final String PREF_FLOATING_POSITION_X = "floating_pos_x";
    public static final String PREF_FLOATING_POSITION_Y = "floating_pos_y";
    public static final String PREF_FLOATING_OPACITY = "floating_opacity";
    public static final String PREF_DEFAULT_URL = "default_url";
    public static final String PREF_FLOATING_ENABLED = "floating_enabled";
    public static final String PREF_SHAKE_ENABLED = "shake_enabled";
    public static final String PREF_ANTI_DETECTION = "anti_detection";
    public static final String PREF_ICON_HIDDEN = "icon_hidden";
    public static final String PREF_SHAKE_SENSITIVITY = "shake_sensitivity";
    public static final String PREF_THEME_MODE = "theme_mode";
    public static final String PREF_ECHO_ENABLED = "echo_enabled";
    public static final String PREF_GHOST_MODE = "ghost_mode";
    public static final String PREF_PRIVACY_ENABLED = "privacy_enabled";
    public static final String PREF_STEALTH_MODE = "stealth_mode";
    
    // ==================== Notification ====================
    public static final int FLOATING_SERVICE_NOTIFICATION_ID = 1001;
    public static final String FLOATING_NOTIF_CHANNEL_ID = "floating_service_channel";
    public static final String FLOATING_NOTIF_CHANNEL_NAME = "Floating Service";
    
    // ==================== Intent Actions ====================
    public static final String ACTION_CLOSE_FLOATING = "com.rapxcode.fyywindows.action.CLOSE_FLOATING";
    public static final String ACTION_HIDE_FLOATING = "com.rapxcode.fyywindows.action.HIDE_FLOATING";
    public static final String ACTION_RESTART_FLOATING = "com.rapxcode.fyywindows.action.RESTART_FLOATING";
    public static final String ACTION_OPEN_DASHBOARD = "com.rapxcode.fyywindows.action.OPEN_DASHBOARD";
    public static final String ACTION_START_FLOATING = "com.rapxcode.fyywindows.action.START_FLOATING";
    public static final String ACTION_STOP_FLOATING = "com.rapxcode.fyywindows.action.STOP_FLOATING";
    public static final String ACTION_UPDATE_URL = "com.rapxcode.fyywindows.action.UPDATE_URL";
    public static final String EXTRA_VAULT_HTML = "com.rapxcode.fyywindows.extra.VAULT_HTML";
    public static final String EXTRA_URL = "com.rapxcode.fyywindows.extra.URL";
    
    // ==================== Logging ====================
    public static final String LOG_TAG = "FyyWindows";
}
