package com.rapxcode.fyywindows.engine;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.utils.LogManager;

import android.provider.Settings;
import androidx.annotation.NonNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Live Network Manager for FyyWindows.
 * Handles Firebase Realtime Database synchronization for presence and broadcasts.
 */
public class NetworkGrid {
    private static final String TAG = "NetworkGrid";
    private static NetworkGrid instance;
    
    private final DatabaseReference db;
    private final String deviceId;
    private long activeUsers = 0;
    private NetworkListener listener;

    public static class VanguardNode {
        public String id;
        public String model;
        public String status;
        public String tier;
        public int ramMb;
        public int temp;
        public int battery;
        public long timestamp;
    }

    public interface TargetedCommandListener {
        void onCommandReceived(String command, Map<String, Object> data);
    }

    public interface NetworkListener {
        void onUserCountUpdated(long count);
        void onBroadcastReceived(String message);
        void onMaintenanceStatusChanged(boolean locked);
        void onUpdateFound(String url);
        void onNodesUpdated(java.util.List<VanguardNode> nodes);
        void onFeatureFlagsUpdated(Map<String, Boolean> flags);
        void onVersionUpdateRequired(int remoteVersionCode, String updateUrl);
    }

    private NetworkGrid() {
        // Initialize Firebase Database
        db = FirebaseDatabase.getInstance().getReference();
        deviceId = Settings.Secure.getString(
            AppCore.getApplication().getContentResolver(), 
            Settings.Secure.ANDROID_ID
        );
        setupListeners();
    }

    private boolean isStealthActive = false;
    private TargetedCommandListener targetedListener;

    public static synchronized NetworkGrid getInstance() {
        if (instance == null) {
            instance = new NetworkGrid();
        }
        return instance;
    }

    public void setListener(NetworkListener listener) {
        this.listener = listener;
        if (listener != null) {
            listener.onUserCountUpdated(activeUsers);
        }
    }

    private void setupListeners() {
        // 1. Listen for Active User Count & Full Node List
        db.child("presence").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                activeUsers = snapshot.getChildrenCount();
                java.util.List<VanguardNode> nodes = new java.util.ArrayList<>();
                long now = System.currentTimeMillis();
                for (DataSnapshot child : snapshot.getChildren()) {
                    VanguardNode node = new VanguardNode();
                    node.id = child.getKey();
                    node.model = child.child("model").getValue(String.class);
                    node.status = child.child("status").getValue(String.class);
                    node.tier = child.child("tier").getValue(String.class);
                    Integer ram = child.child("ramMb").getValue(Integer.class);
                    node.ramMb = (ram != null) ? ram : 0;
                    Integer temp = child.child("temp").getValue(Integer.class);
                    node.temp = (temp != null) ? temp : 0;
                    Integer batt = child.child("battery").getValue(Integer.class);
                    node.battery = (batt != null) ? batt : 0;
                    Long ts = child.child("timestamp").getValue(Long.class);
                    node.timestamp = (ts != null) ? ts : 0;
                    
                    // Production Hardening: 5-Minute Heartbeat Filter
                    if (now - node.timestamp < 300000) {
                        nodes.add(node);
                    }
                }
                
                if (listener != null) {
                    listener.onUserCountUpdated(activeUsers);
                    listener.onNodesUpdated(nodes);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                LogManager.e(TAG, "Presence listener failed", error.toException());
            }
        });

        // 2. Listen for Maintenance Broadcasts
        db.child("broadcasts").child("latest").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String msg = snapshot.child("message").getValue(String.class);
                    if (msg != null) {
                        if (listener != null) listener.onBroadcastReceived(msg);
                        
                        // Backend-less Push Notification Logic
                        Long timestamp = snapshot.child("timestamp").getValue(Long.class);
                        if (timestamp != null && System.currentTimeMillis() - timestamp < 30000) {
                            // Only notify if broadcast is fresh (< 30s old) to prevent on-launch old messages
                            firePushNotification("VANGUARD SECURE MESSAGE", msg);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 3. Listen for Global Maintenance Lock
        db.child("system").child("maintenance_mode").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Boolean locked = snapshot.getValue(Boolean.class);
                if (locked != null && listener != null) {
                    listener.onMaintenanceStatusChanged(locked);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 4. Listen for Global Update Link
        db.child("system").child("update_url").addValueEventListener(new ValueEventListener() {
            private boolean isFirstRun = true;
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String url = snapshot.getValue(String.class);
                if (url != null && !url.isEmpty()) {
                    if (listener != null) listener.onUpdateFound(url);
                    if (!isFirstRun) {
                        firePushNotification("SYSTEM UPDATE AVAILABLE", "Tap to download FyyWindows OTA package");
                    }
                    isFirstRun = false;
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 5. Listen for Global Feature Flags
        db.child("system").child("feature_flags").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Boolean> flags = new HashMap<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Boolean val = child.getValue(Boolean.class);
                    flags.put(child.getKey(), val != null ? val : true);
                }
                if (listener != null) {
                    listener.onFeatureFlagsUpdated(flags);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 6. Listen for Personalized Commands (Targeted Orchestration)
        db.child("commands").child(deviceId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && targetedListener != null) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String cmd = child.getKey();
                        Object val = child.getValue();
                        Map<String, Object> data = new HashMap<>();
                        if (val instanceof Map) {
                            data = (Map<String, Object>) val;
                        } else {
                            data.put("value", val);
                        }
                        targetedListener.onCommandReceived(cmd, data);
                    }
                    // Consume command after trigger to prevent replay (Optional, but safer)
                    // db.child("commands").child(deviceId).removeValue();
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
        // 7. Version check — compare Firebase version_code vs local
        db.child("system").child("version_code").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer remoteVersion = snapshot.getValue(Integer.class);
                if (remoteVersion != null && remoteVersion > com.rapxcode.fyywindows.core.Constants.APP_VERSION_CODE) {
                    db.child("system").child("update_url").get().addOnSuccessListener(urlSnap -> {
                        String url = urlSnap.getValue(String.class);
                        if (listener != null) {
                            listener.onVersionUpdateRequired(remoteVersion, url != null ? url : "");
                        }
                    });
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public void setTargetedCommandListener(TargetedCommandListener listener) {
        this.targetedListener = listener;
    }

    public void setStealthMode(boolean active) {
        this.isStealthActive = active;
        if (active) {
            // Immediately disappear
            db.child("presence").child(deviceId).removeValue();
        } else {
            reportStatus("REAPPEARED // FYY_GHOST_OFFLINE");
        }
    }

    /**
     * Reports device status to the network.
     */
    public void reportStatus(String status) {
        if (isStealthActive) return; // Ghost Mode: Do not report presence

        Map<String, Object> node = new HashMap<>();
        node.put("model", android.os.Build.MODEL);
        node.put("status", status);
        node.put("timestamp", System.currentTimeMillis());
        node.put("tier", LicenseEngine.getInstance().getCurrentLicenseLevel());
        
        // Detailed performance telemetry
        long ram = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        node.put("ramMb", (int)(ram / 1024 / 1024));

        // Enhanced Telemetry (Battery & Thermal)
        try {
            android.content.IntentFilter ifilter = new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED);
            android.content.Intent batteryStatus = AppCore.getApplication().registerReceiver(null, ifilter);
            if (batteryStatus != null) {
                int level = batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1);
                int temp = batteryStatus.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, 0);
                node.put("battery", (int)((level / (float)scale) * 100));
                node.put("temp", temp / 10); // Celsius
            }
        } catch (Exception e) {}

        db.child("presence").child(deviceId).setValue(node);
        
        // Setup disconnect hook to remove entry when app closes
        db.child("presence").child(deviceId).onDisconnect().removeValue();
    }

    /**
     * ADMIN ONLY: Sends a direct command to a specific node.
     */
    public void sendTargetedCommand(String targetId, String command, Object value) {
        if (!LicenseEngine.getInstance().isAdmin()) return;
        db.child("commands").child(targetId).child(command).setValue(value);
    }

    /**
     * ADMIN ONLY: Broadcasts a maintenance message to all clients.
     */
    public void transmitBroadcast(String message) {
        if (!LicenseEngine.getInstance().isAdmin()) return;

        Map<String, Object> broadcast = new HashMap<>();
        broadcast.put("message", message);
        broadcast.put("timestamp", System.currentTimeMillis());
        broadcast.put("sender", "FYY_SYSTEM");

        db.child("broadcasts").child("latest").setValue(broadcast);
        
        // Also log to history
        db.child("broadcast_history").push().setValue(broadcast);
    }

    /**
     * ADMIN ONLY: Toggles the global Maintenance/Lock state.
     */
    public void toggleGlobalMaintenance(boolean locked) {
        if (!LicenseEngine.getInstance().isAdmin()) return;
        db.child("system").child("maintenance_mode").setValue(locked);
    }

    /**
     * ADMIN ONLY: Broadcasts a new update URL.
     */
    public void broadcastUpdate(String url) {
        if (!LicenseEngine.getInstance().isAdmin()) return;
        db.child("system").child("update_url").setValue(url);
    }

    /**
     * ADMIN ONLY: Toggles a specific feature globally.
     */
    public void toggleFeature(String featureId, boolean enabled) {
        if (!LicenseEngine.getInstance().isAdmin()) return;
        db.child("system").child("feature_flags").child(featureId).setValue(enabled);
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    private void firePushNotification(String title, String message) {
        android.content.Context context = com.rapxcode.fyywindows.core.AppCore.getApplication();
        try {
            android.app.NotificationManager manager = (android.app.NotificationManager) context.getSystemService(android.content.Context.NOTIFICATION_SERVICE);
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                android.app.NotificationChannel channel = new android.app.NotificationChannel(
                        "vanguard_push", "Vanguard Broadcasts", android.app.NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("Critical system overrides and broadcasts from the admin.");
                channel.enableVibration(true);
                channel.setVibrationPattern(new long[]{0, 200, 100, 200});
                if (manager != null) manager.createNotificationChannel(channel);
            }

            android.content.Intent intent = new android.content.Intent(context, com.rapxcode.fyywindows.ui.SplashActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            android.app.PendingIntent pi = android.app.PendingIntent.getActivity(context, 0, intent, android.app.PendingIntent.FLAG_IMMUTABLE);

            androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(context, "vanguard_push")
                    .setSmallIcon(com.rapxcode.fyywindows.R.drawable.ic_engine_core)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(android.app.Notification.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pi);

            if (manager != null) {
                manager.notify(8888, builder.build());
            }
        } catch (Exception e) {}
    }
}
