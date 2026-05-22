package com.rapxcode.fyywindows.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;

/**
 * SharedPreferences wrapper for centralized settings management.
 */
public final class PrefsManager {
    
    private static PrefsManager instance;
    private final SharedPreferences prefs;
    
    private PrefsManager(Context context) {
        this.prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized PrefsManager getInstance() {
        if (instance == null) {
            instance = new PrefsManager(AppCore.getApplication());
        }
        return instance;
    }
    
    // ==================== License Methods ====================
    
    public String getLicenseLevel() {
        return prefs.getString(Constants.PREF_LICENSE_LEVEL, Constants.LICENSE_FREE);
    }
    
    public void setLicenseLevel(String level) {
        prefs.edit().putString(Constants.PREF_LICENSE_LEVEL, level).apply();
    }
    
    // ==================== Floating Window Size & Position ====================
    
    public int getFloatingWidth() {
        return prefs.getInt(Constants.PREF_FLOATING_WIDTH, Constants.FLOATING_DEFAULT_WIDTH);
    }
    
    public void setFloatingWidth(int width) {
        prefs.edit().putInt(Constants.PREF_FLOATING_WIDTH, width).apply();
    }
    
    public int getFloatingHeight() {
        return prefs.getInt(Constants.PREF_FLOATING_HEIGHT, Constants.FLOATING_DEFAULT_HEIGHT);
    }
    
    public void setFloatingHeight(int height) {
        prefs.edit().putInt(Constants.PREF_FLOATING_HEIGHT, height).apply();
    }
    
    public int getFloatingPositionX() {
        return prefs.getInt(Constants.PREF_FLOATING_POSITION_X, 0);
    }
    
    public void setFloatingPositionX(int x) {
        prefs.edit().putInt(Constants.PREF_FLOATING_POSITION_X, x).apply();
    }
    
    public int getFloatingPositionY() {
        return prefs.getInt(Constants.PREF_FLOATING_POSITION_Y, 0);
    }
    
    public void setFloatingPositionY(int y) {
        prefs.edit().putInt(Constants.PREF_FLOATING_POSITION_Y, y).apply();
    }
    
    public void setFloatingPosition(int x, int y) {
        prefs.edit()
                .putInt(Constants.PREF_FLOATING_POSITION_X, x)
                .putInt(Constants.PREF_FLOATING_POSITION_Y, y)
                .apply();
    }
    
    // ==================== Floating Window Appearance ====================
    
    public int getFloatingOpacity() {
        return prefs.getInt(Constants.PREF_FLOATING_OPACITY, Constants.FLOATING_DEFAULT_OPACITY);
    }
    
    public void setFloatingOpacity(int opacity) {
        int bounded = Math.max(Constants.FLOATING_MIN_OPACITY, 
                              Math.min(Constants.FLOATING_MAX_OPACITY, opacity));
        prefs.edit().putInt(Constants.PREF_FLOATING_OPACITY, bounded).apply();
    }
    
    // ==================== URL Configuration ====================
    
    public String getDefaultURL() {
        return prefs.getString(Constants.PREF_DEFAULT_URL, Constants.DEFAULT_FLOATING_URL);
    }
    
    public void setDefaultURL(String url) {
        prefs.edit().putString(Constants.PREF_DEFAULT_URL, url).apply();
    }
    
    // ==================== Feature Toggles ====================
    
    public boolean isFloatingEnabled() {
        return prefs.getBoolean(Constants.PREF_FLOATING_ENABLED, false);
    }
    
    public void setFloatingEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_FLOATING_ENABLED, enabled).apply();
    }
    
    public boolean isShakeEnabled() {
        return prefs.getBoolean(Constants.PREF_SHAKE_ENABLED, false);
    }
    
    public void setShakeEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_SHAKE_ENABLED, enabled).apply();
    }
    
    public boolean isAntiDetectionEnabled() {
        return prefs.getBoolean(Constants.PREF_ANTI_DETECTION, false);
    }
    
    public void setAntiDetectionEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_ANTI_DETECTION, enabled).apply();
    }
    
    public boolean isIconHidden() {
        return prefs.getBoolean(Constants.PREF_ICON_HIDDEN, false);
    }
    
    public void setIconHidden(boolean hidden) {
        prefs.edit().putBoolean(Constants.PREF_ICON_HIDDEN, hidden).apply();
    }

    public boolean isEchoEnabled() {
        return prefs.getBoolean(Constants.PREF_ECHO_ENABLED, false);
    }

    public void setEchoEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_ECHO_ENABLED, enabled).apply();
    }

    public boolean isGhostMode() {
        return prefs.getBoolean(Constants.PREF_GHOST_MODE, false);
    }

    public void setGhostMode(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_GHOST_MODE, enabled).apply();
    }

    public boolean isPrivacyEnabled() {
        return prefs.getBoolean(Constants.PREF_PRIVACY_ENABLED, false);
    }

    public void setPrivacyEnabled(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_PRIVACY_ENABLED, enabled).apply();
    }

    public boolean getStealthMode() {
        return prefs.getBoolean(Constants.PREF_STEALTH_MODE, false);
    }

    public void setStealthMode(boolean enabled) {
        prefs.edit().putBoolean(Constants.PREF_STEALTH_MODE, enabled).apply();
    }
    
    // ==================== Trigger Settings ====================
    
    public int getShakeSensitivity() {
        return prefs.getInt(Constants.PREF_SHAKE_SENSITIVITY, Constants.SHAKE_THRESHOLD);
    }
    
    public void setShakeSensitivity(int sensitivity) {
        int bounded = Math.max(0, Math.min(100, sensitivity));
        prefs.edit().putInt(Constants.PREF_SHAKE_SENSITIVITY, bounded).apply();
    }
    
    // ==================== UI Settings ====================
    
    /**
     * Get theme mode.
     * 0 = Follow System, 1 = Light, 2 = Dark
     */
    public int getThemeMode() {
        return prefs.getInt(Constants.PREF_THEME_MODE, 0);
    }
    
    public void setThemeMode(int mode) {
        prefs.edit().putInt(Constants.PREF_THEME_MODE, mode).apply();
    }
    
    // ==================== Utility Methods ====================
    
    /**
     * Clear all preferences.
     */
    public void clearAll() {
        prefs.edit().clear().apply();
    }
    
    /**
     * Reset to defaults.
     */
    public void resetToDefaults() {
        prefs.edit()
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
    
    /**
     * Get SharedPreferences instance directly if needed.
     */
    public SharedPreferences getPreferences() {
        return prefs;
    }
}
