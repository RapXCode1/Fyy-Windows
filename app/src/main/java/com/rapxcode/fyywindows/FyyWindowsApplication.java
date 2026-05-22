package com.rapxcode.fyywindows;

import android.app.Application;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.AppLifecycleCallbacks;
import com.rapxcode.fyywindows.utils.LogManager;

/**
 * FyyWindows main application class.
 * Initializes all global singletons and manages app lifecycle.
 */
public class FyyWindowsApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize AppCore with application context
        AppCore.init(this);
        
        // Register lifecycle callbacks
        AppLifecycleCallbacks.getInstance().register(this);
        
        LogManager.i("FyyWindowsApp", "Application created successfully");
    }
    
    @Override
    public void onTerminate() {
        super.onTerminate();
        LogManager.i("FyyWindowsApp", "Application terminated");
    }
    
    @Override
    public void onLowMemory() {
        super.onLowMemory();
        LogManager.w("FyyWindowsApp", "Low memory warning");
    }
}
