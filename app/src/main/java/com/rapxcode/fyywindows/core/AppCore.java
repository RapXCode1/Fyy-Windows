package com.rapxcode.fyywindows.core;

import android.app.Application;
import android.os.Build;

import com.rapxcode.fyywindows.utils.LogManager;

/**
 * Application singleton managing app initialization, lifecycle, and global state.
 * Initializes all global singletons and manages app-wide configuration.
 */
public class AppCore {
    
    private static AppCore instance;
    private static Application application;
    private static Config config;
    
    private AppCore() {
        // Prevent instantiation - use getInstance
    }
    
    /**
     * Initialize AppCore with application context.
     * Must be called from Application.onCreate().
     */
    public static synchronized void init(Application app) {
        if (instance == null) {
            instance = new AppCore();
            application = app;
            config = Config.getInstance(app);
            
            LogManager.i("AppCore", "FyyWindows initialized");
            LogManager.d("AppCore", "Device: " + Build.DEVICE + ", API: " + Build.VERSION.SDK_INT);
            LogManager.d("AppCore", "Version: " + Constants.ENGINE_VERSION);

            // Apply global theme mode once on startup
            int mode = com.rapxcode.fyywindows.utils.PrefsManager.getInstance().getThemeMode();
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                mode == 2 ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES 
                         : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
            );

            // Initialize Firebase Crashlytics (only in release, auto-disabled in debug)
            com.google.firebase.crashlytics.FirebaseCrashlytics crashlytics =
                com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance();
            crashlytics.setCrashlyticsCollectionEnabled(!android.os.Build.FINGERPRINT.contains("generic"));
            String licenseLevel = com.rapxcode.fyywindows.utils.PrefsManager.getInstance().getLicenseLevel();
            crashlytics.setCustomKey("license_level", licenseLevel != null ? licenseLevel : "FREE");
            crashlytics.setCustomKey("app_version", Constants.APP_VERSION_NAME);

            // Initialize Live Core
            com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().reportStatus("ONLINE");
        }
    }
    
    /**
     * Get AppCore singleton instance.
     */
    public static AppCore getInstance() {
        if (instance == null) {
            throw new RuntimeException("AppCore not initialized. Call AppCore.init(application) first.");
        }
        return instance;
    }
    
    /**
     * Get application context.
     */
    public static Application getApplication() {
        if (application == null) {
            throw new RuntimeException("AppCore not initialized");
        }
        return application;
    }
    
    /**
     * Get configuration instance.
     */
    public static Config getConfig() {
        if (config == null) {
            throw new RuntimeException("AppCore not initialized");
        }
        return config;
    }
    
    /**
     * Check if app is running on Android 11+.
     */
    public static boolean isAndroid11OrAbove() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
    }
    
    /**
     * Check if app is running on Android 12+.
     */
    public static boolean isAndroid12OrAbove() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }
    
    /**
     * Check if app is running on Android 13+.
     */
    public static boolean isAndroid13OrAbove() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }
    
    /**
     * Get Android API level.
     */
    public static int getApiLevel() {
        return Build.VERSION.SDK_INT;
    }
    
    /**
     * Get device model name.
     */
    public static String getDeviceModel() {
        return Build.MODEL;
    }
    
    /**
     * Get manufacturer name.
     */
    public static String getManufacturer() {
        return Build.MANUFACTURER;
    }
}
