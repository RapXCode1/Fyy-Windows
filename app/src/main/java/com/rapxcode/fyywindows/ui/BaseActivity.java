package com.rapxcode.fyywindows.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.rapxcode.fyywindows.core.Config;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Base activity class for all activities in FyyWindows.
 * Applies saved theme (light/dark) before content is inflated.
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected Config config;
    protected String TAG;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme BEFORE super.onCreate so the theme applies correctly.
        applyThemeFromPrefs();

        super.onCreate(savedInstanceState);

        config = Config.getInstance(this);
        TAG = getSimpleName();

        LogManager.d(TAG, "Activity created");
    }

    /**
     * Apply the user's chosen theme mode.
     * 0 = Follow System, 1 = Light, 2 = Dark
     */
    protected void applyThemeFromPrefs() {
        int mode = PrefsManager.getInstance().getThemeMode();
        switch (mode) {
            case 1:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case 2:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    /**
     * Toggle between light (1) and dark (2) mode, saving preference.
     * Recreates the activity to apply immediately.
     */
    protected void toggleTheme() {
        int current = PrefsManager.getInstance().getThemeMode();
        int next = (current == 1) ? 2 : 1;
        PrefsManager.getInstance().setThemeMode(next);
        
        // Log the change
        LogManager.i(TAG, "Switching theme to: " + (next == 2 ? "Dark" : "Light"));
        
        // This will automatically trigger activity recreation if the mode changed
        applyThemeFromPrefs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        LogManager.d(TAG, "Activity resumed");
    }

    @Override
    protected void onPause() {
        super.onPause();
        LogManager.d(TAG, "Activity paused");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LogManager.d(TAG, "Activity destroyed");
    }

    protected String getSimpleName() {
        return this.getClass().getSimpleName();
    }

    protected void showToast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    protected void showLongToast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show();
    }
}
