package com.rapxcode.fyywindows.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebView;

import androidx.core.app.NotificationCompat;

import com.rapxcode.fyywindows.R;
import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.engine.FloatingEngine;
import com.rapxcode.fyywindows.ui.DashboardActivity;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Foreground service managing the floating window lifecycle.
 * Ensures floating window persists independently of activity lifecycle.
 */
public class FloatingService extends BaseService {
    
    private FloatingEngine floatingEngine;
    private com.rapxcode.fyywindows.container.WebContainer webContainer;
    private android.content.BroadcastReceiver ghostReceiver;
    private int originalVolume = -1;
    private String pendingVaultHtml = null;
    
    @Override
    public void onCreate() {
        super.onCreate();
        floatingEngine = FloatingEngine.getInstance();
        createNotificationChannel();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        
        if (intent == null) return START_STICKY;

        String action = intent.getAction();
        if (action == null) return START_STICKY;

        if (Constants.ACTION_STOP_FLOATING.equals(action)) {
            stopFloating();
            stopSelf();
            return START_NOT_STICKY;
        }

        if (Constants.ACTION_UPDATE_URL.equals(action)) {
            String url = intent.getStringExtra(Constants.EXTRA_URL);
            if (url != null && webContainer != null) {
                LogManager.i(TAG, "Hot-swapping URL: " + url);
                webContainer.loadUrl(url);
            }
            return START_STICKY;
        }
        
        // Capture potential Vault payload
        if (intent.hasExtra(Constants.EXTRA_VAULT_HTML)) {
            pendingVaultHtml = intent.getStringExtra(Constants.EXTRA_VAULT_HTML);
        } else {
            pendingVaultHtml = null;
        }
        
        // Start floating window
        startFloating();
        
        // Start foreground notification
        Notification notification = createNotification();
        startForeground(Constants.FLOATING_SERVICE_NOTIFICATION_ID, notification);
        
        LogManager.i(TAG, "FloatingService processed action: " + action);
        
        setupGhostMode();
        return START_STICKY;
    }

    private void setupGhostMode() {
        if (ghostReceiver != null) return;
        
        ghostReceiver = new android.content.BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction().equals(Intent.ACTION_SCREEN_OFF)) {
                    if (PrefsManager.getInstance().isGhostMode()) {
                        LogManager.i(TAG, "GHOST_PROTOCOL // Screen OFF. Minimizing engine.");
                        // Force hide to keep it stealthy
                        stopFloating();
                        stopSelf();
                    }
                }
            }
        };
        
        android.content.IntentFilter filter = new android.content.IntentFilter(Intent.ACTION_SCREEN_OFF);
        registerReceiver(ghostReceiver, filter);
    }
    
    @Override
    public void onDestroy() {
        handleEchoProtocol();
        if (ghostReceiver != null) {
            unregisterReceiver(ghostReceiver);
        }
        stopFloating();
        super.onDestroy();
    }

    private void handleEchoProtocol() {
        if (PrefsManager.getInstance().isEchoEnabled()) {
            android.media.AudioManager am = (android.media.AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                LogManager.i(TAG, "ECHO_PROTOCOL // Muting media on service exit.");
                am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);
            }
        }
    }
    
    /**
     * Start the floating window.
     */
    private void startFloating() {
        try {
            if (floatingEngine.isActive()) {
                LogManager.d(TAG, "Engine already active. Refreshing content.");
                if (pendingVaultHtml != null) {
                    webContainer.loadHtml(pendingVaultHtml);
                    pendingVaultHtml = null;
                } else {
                    webContainer.loadUrl(PrefsManager.getInstance().getDefaultURL());
                }
                return;
            }

            LogManager.d(TAG, "Initializing new floating engine session");
            
            // Create WebView container
            webContainer = new com.rapxcode.fyywindows.container.WebContainer(this);
            
            if (pendingVaultHtml != null) {
                webContainer.loadHtml(pendingVaultHtml);
                pendingVaultHtml = null; // consume
            } else {
                String url = PrefsManager.getInstance().getDefaultURL();
                webContainer.loadUrl(url);
            }
            
            // Create floating view
            floatingEngine.createFloatingView(webContainer);
            PrefsManager.getInstance().setFloatingEnabled(true);
            
            LogManager.i(TAG, "Floating window deployed");
            
        } catch (Exception e) {
            LogManager.e(TAG, "Failed to initialize floating window", e);
            stopSelf();
        }
    }
    
    /**
     * Stop the floating window.
     */
    private void stopFloating() {
        try {
            LogManager.d(TAG, "Stopping floating window");
            
            // Destroy WebView
            if (webContainer != null) {
                webContainer.destroy();
                webContainer = null;
            }
            
            // Remove floating view
            floatingEngine.removeFloatingView();
            PrefsManager.getInstance().setFloatingEnabled(false);
            
            LogManager.i(TAG, "Floating window stopped");
            
        } catch (Exception e) {
            LogManager.e(TAG, "Error stopping floating window", e);
        }
    }
    
    /**
     * Create foreground notification.
     */
    private Notification createNotification() {
        // Create notification channel for Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    Constants.FLOATING_NOTIF_CHANNEL_ID,
                    Constants.FLOATING_NOTIF_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
        
        // Create notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, Constants.FLOATING_NOTIF_CHANNEL_ID)
                .setContentTitle("FyyWindows")
                .setContentText("Floating window is active")
                .setSmallIcon(R.drawable.ic_engine_core)
                .setAutoCancel(false)
                .setOngoing(true);
        
        // Add actions
        builder.addAction(R.drawable.ic_engine_core, "Close",
                createNotificationAction(Constants.ACTION_CLOSE_FLOATING));
        builder.addAction(R.drawable.ic_engine_core, "Hide",
                createNotificationAction(Constants.ACTION_HIDE_FLOATING));
        builder.addAction(R.drawable.ic_engine_core, "Dashboard",
                createNotificationAction(Constants.ACTION_OPEN_DASHBOARD));
        
        // Content intent
        Intent dashboardIntent = new Intent(this, DashboardActivity.class);
        PendingIntent contentPendingIntent = PendingIntent.getActivity(this, 0, dashboardIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(contentPendingIntent);
        
        return builder.build();
    }
    
    /**
     * Create pending intent for notification action.
     */
    private PendingIntent createNotificationAction(String action) {
        Intent intent = new Intent(this, FloatingService.class);
        intent.setAction(action);
        return PendingIntent.getService(this, action.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    
    /**
     * Create notification channel for Android 8+.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    Constants.FLOATING_NOTIF_CHANNEL_ID,
                    Constants.FLOATING_NOTIF_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
    
    @Override
    public android.os.IBinder onBind(Intent intent) {
        return null;
    }
}
