package com.rapxcode.fyywindows.core;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Centralized application configuration management.
 * Handles app-wide configuration, feature flags, and settings.
 */
public class Config {
    
    private static Config instance;
    private final SharedPreferences preferences;
    private final Context context;
    
    private Config(Context context) {
        this.context = context.getApplicationContext();
        this.preferences = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Get singleton instance of Config.
     */
    public static synchronized Config getInstance(Context context) {
        if (instance == null) {
            instance = new Config(context);
        }
        return instance;
    }
    
    /**
     * Get application context.
     */
    public Context getContext() {
        return context;
    }
    
    /**
     * Get SharedPreferences instance.
     */
    public SharedPreferences getPreferences() {
        return preferences;
    }
    
    /**
     * Get current license level.
     */
    public String getLicenseLevel() {
        return preferences.getString(Constants.PREF_LICENSE_LEVEL, Constants.LICENSE_FREE);
    }
    
    /**
     * Set license level.
     */
    public void setLicenseLevel(String level) {
        preferences.edit().putString(Constants.PREF_LICENSE_LEVEL, level).apply();
    }
    
    /**
     * Check if feature is available for current license.
     */
    public boolean isFeatureAvailable(String feature) {
        String licenseLevel = getLicenseLevel();
        
        // Free tier features
        if (Constants.LICENSE_FREE.equals(licenseLevel)) {
            return "basic_browser".equals(feature);
        }
        
        // Premium tier features
        if (Constants.LICENSE_PREMIUM.equals(licenseLevel)) {
            return !feature.equals("admin_controls");
        }
        
        // Admin tier - all features
        if (Constants.LICENSE_ADMIN.equals(licenseLevel)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Check if license is premium or above.
     */
    public boolean isPremiumOrAbove() {
        String level = getLicenseLevel();
        return Constants.LICENSE_PREMIUM.equals(level) || Constants.LICENSE_ADMIN.equals(level);
    }
    
    /**
     * Check if license is admin.
     */
    public boolean isAdmin() {
        return Constants.LICENSE_ADMIN.equals(getLicenseLevel());
    }
    
    /**
     * Reset all configuration to defaults.
     */
    public void resetToDefaults() {
        preferences.edit()
                .putString(Constants.PREF_LICENSE_LEVEL, Constants.LICENSE_FREE)
                .putInt(Constants.PREF_FLOATING_WIDTH, Constants.FLOATING_DEFAULT_WIDTH)
                .putInt(Constants.PREF_FLOATING_HEIGHT, Constants.FLOATING_DEFAULT_HEIGHT)
                .putInt(Constants.PREF_FLOATING_POSITION_X, 0)
                .putInt(Constants.PREF_FLOATING_POSITION_Y, 0)
                .putInt(Constants.PREF_FLOATING_OPACITY, Constants.FLOATING_DEFAULT_OPACITY)
                .putString(Constants.PREF_DEFAULT_URL, Constants.DEFAULT_FLOATING_URL)
                .putBoolean(Constants.PREF_FLOATING_ENABLED, false)
                .putBoolean(Constants.PREF_SHAKE_ENABLED, false)
                .putBoolean(Constants.PREF_ANTI_DETECTION, false)
                .putBoolean(Constants.PREF_ICON_HIDDEN, false)
                .putInt(Constants.PREF_SHAKE_SENSITIVITY, Constants.SHAKE_THRESHOLD)
                .apply();
    }
}
