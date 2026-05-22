package com.rapxcode.fyywindows.core;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import com.rapxcode.fyywindows.utils.LogManager;

/**
 * Application lifecycle callbacks for monitoring app state.
 * Tracks active activity and app state transitions.
 */
@android.annotation.SuppressLint("StaticFieldLeak")
public class AppLifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
    
    private static final String TAG = "AppLifecycle";
    private static AppLifecycleCallbacks instance;
    private int activeActivityCount = 0;
    private Activity currentActivity = null;
    
    private AppLifecycleCallbacks() {
        // Prevent instantiation - use getInstance
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized AppLifecycleCallbacks getInstance() {
        if (instance == null) {
            instance = new AppLifecycleCallbacks();
        }
        return instance;
    }
    
    /**
     * Register callbacks with application.
     */
    public void register(Application app) {
        app.registerActivityLifecycleCallbacks(this);
        LogManager.d(TAG, "Lifecycle callbacks registered");
    }
    
    /**
     * Check if app is in foreground.
     */
    public boolean isAppInForeground() {
        return activeActivityCount > 0;
    }
    
    /**
     * Get current/last active activity.
     */
    public Activity getCurrentActivity() {
        return currentActivity;
    }
    
    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        currentActivity = activity;
        LogManager.d(TAG, "Activity created: " + activity.getClass().getSimpleName());
    }
    
    @Override
    public void onActivityStarted(Activity activity) {
        activeActivityCount++;
        currentActivity = activity;
        LogManager.d(TAG, "Activity started: " + activity.getClass().getSimpleName());
    }
    
    @Override
    public void onActivityResumed(Activity activity) {
        currentActivity = activity;
        LogManager.d(TAG, "Activity resumed: " + activity.getClass().getSimpleName());
    }
    
    @Override
    public void onActivityPaused(Activity activity) {
        LogManager.d(TAG, "Activity paused: " + activity.getClass().getSimpleName());
    }
    
    @Override
    public void onActivityStopped(Activity activity) {
        activeActivityCount--;
        if (activeActivityCount == 0) {
            LogManager.i(TAG, "App moved to background");
        }
        LogManager.d(TAG, "Activity stopped: " + activity.getClass().getSimpleName());
    }
    
    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        LogManager.d(TAG, "Activity saving state: " + activity.getClass().getSimpleName());
    }
    
    @Override
    public void onActivityDestroyed(Activity activity) {
        if (currentActivity == activity) {
            currentActivity = null;
        }
        LogManager.d(TAG, "Activity destroyed: " + activity.getClass().getSimpleName());
    }
}
