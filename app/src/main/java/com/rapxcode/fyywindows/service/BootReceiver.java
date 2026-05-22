package com.rapxcode.fyywindows.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Broadcast receiver for boot completion events.
 * Can auto-start floating service if configured.
 */
public class BootReceiver extends BroadcastReceiver {
    
    private static final String TAG = "BootReceiver";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            LogManager.i(TAG, "Device boot completed");
            
            // Auto-start floating if enabled (optional feature)
            // For now, we don't auto-start to give user control
            // PrefsManager prefs = PrefsManager.getInstance();
            // if (prefs.isFloatingEnabled()) {
            //     Intent floating = new Intent(context, FloatingService.class);
            //     context.startForegroundService(floating);
            // }
        }
    }
}
