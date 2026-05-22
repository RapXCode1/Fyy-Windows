package com.rapxcode.fyywindows.service;

import android.app.Service;
import android.content.Intent;

import com.rapxcode.fyywindows.utils.LogManager;

/**
 * Base service class for all services in FyyWindows.
 * Provides common initialization and lifecycle management.
 */
public abstract class BaseService extends Service {
    
    protected String TAG;
    
    @Override
    public void onCreate() {
        super.onCreate();
        TAG = getSimpleName();
        LogManager.d(TAG, "Service created");
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        LogManager.d(TAG, "Service started");
        return START_STICKY; // Restart service if killed
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        LogManager.d(TAG, "Service destroyed");
    }
    
    /**
     * Get simple class name for logging.
     */
    protected String getSimpleName() {
        return this.getClass().getSimpleName();
    }
}
