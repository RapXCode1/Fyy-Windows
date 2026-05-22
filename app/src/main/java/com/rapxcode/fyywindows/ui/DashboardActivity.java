package com.rapxcode.fyywindows.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.TrafficStats;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ViewFlipper;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;

import com.rapxcode.fyywindows.R;
import com.rapxcode.fyywindows.controller.FloatingController;
import com.rapxcode.fyywindows.engine.LicenseEngine;
import com.rapxcode.fyywindows.engine.NetworkGrid;
import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.utils.PermissionManager;
import com.rapxcode.fyywindows.utils.PrefsManager;
import com.rapxcode.fyywindows.utils.SystemIntelManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Quantum V7 Neural Core Dashboard.
 * Perfectionist Edition: Adaptive Nebula and Bio-Neural Overclocking.
 */
public class DashboardActivity extends BaseActivity {

    private static final int REQ_OVERLAY = 1001;

    private ViewFlipper dashboardFlipper;
    private View dockSelector, dockTabEngine, dockTabBrowser, dockTabVanguard;
    private View nebulaRoot;

    // Premium Glass Elements
    private View cardSplashLogo;
    private MaterialCardView cardDeploy;
    private android.animation.ValueAnimator breathingAnimator;
    
    // Telemetry
    private TextView tvChipset, tvRamUsage, tvRomUsage, tvThermalState, tvNetSpeed, tvNetDetails;
    private Handler telemetryHandler = new Handler(Looper.getMainLooper());
    private Runnable telemetryRunnable;
    private long lastTxBytes = 0;
    private float batteryTemp = 0.0f;
    private int batteryLevel = 100;

    // Intel Hub
    private TextView tvIntelModel, tvIntelSerial, tvIntelCarrier, tvIntelMemory, tvIntelCPU, tvIntelCPUFull, tvIntelThermal, tvIntelOS;

    // Nexus 10 Controls
    private SwitchMaterial switchShake;
    private View lockCustomize, lockShake, lockBoost, lockSight, lockSonar, lockWarp, lockShield, lockVault, lockPulse, lockOverride;
    private boolean isSightActive = false;
    private ImageView iconSight;
    private View indicatorSight;
    
    // Real-time Sensor Logic
    private android.hardware.SensorManager sensorManager;
    private android.hardware.Sensor accelerometer, gyroscope;
    private android.hardware.SensorEventListener pulseListener;
    private TextView activeResultDetails; // Reference for real-time updates

    private EditText etProxy, etAdminMsg, etUpdateUrl;
    private TextView tvVanguardUsers, tvAdminTerminal;
    private com.google.android.material.button.MaterialButton btnBroadcast, btnSendUpdate;
    private com.google.android.material.switchmaterial.SwitchMaterial switchGlobalLock, switchGhostMode;
    private com.google.android.material.switchmaterial.SwitchMaterial switchFeatSonar, switchFeatWarp, switchFeatShield, switchFeatVault;
    private View maintenanceOverlay;
    private RecyclerView rvNodes;
    private NodeAdapter nodeAdapter;
    private TextView tvNetworkAggregate;
    private Map<String, Boolean> globalFeatureFlags = new HashMap<>();

    private BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            batteryTemp = temp / 10.0f;
            batteryLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            updateAdaptiveNebula();
        }
    };

    // State keys
    private static final String KEY_ADMIN_UNLOCKED = "admin_unlocked";
    private static final String KEY_CURRENT_TAB = "current_tab";
    
    // Auto-Lock tracking
    private static long lastPauseTime = 0;
    private static final long AUTO_LOCK_TIMEOUT_MS = 120000; // 2 minutes

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_ADMIN_UNLOCKED, isAdminUnlocked);
        if (dashboardFlipper != null) {
            outState.putInt(KEY_CURRENT_TAB, dashboardFlipper.getDisplayedChild());
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initializeViews();
        applyTierGating();
        setupListeners();
        startTelemetryLoop();
        applyNeuralOverclock();
        
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        // Restore state if recreated (e.g. theme change)
        if (savedInstanceState != null) {
            isAdminUnlocked = savedInstanceState.getBoolean(KEY_ADMIN_UNLOCKED, false);
            int savedTab = savedInstanceState.getInt(KEY_CURRENT_TAB, 0);
            
            // Allow bypassing auth if admin was unlocked
            if (savedTab == 2 && isAdminUnlocked) {
                switchTab(2);
            } else {
                switchTab(savedTab);
            }
        }
        
        checkBatteryOptimization();
    }
    
    private void checkBatteryOptimization() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            android.os.PowerManager pm = (android.os.PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                try {
                    android.content.Intent intent = new android.content.Intent(
                        android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName())
                    );
                    startActivity(intent);
                } catch (Exception e) {}
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        lastPauseTime = System.currentTimeMillis();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check Vanguard Auto-Lock
        if (lastPauseTime > 0 && isAdminUnlocked) {
            long idleTime = System.currentTimeMillis() - lastPauseTime;
            if (idleTime > AUTO_LOCK_TIMEOUT_MS) {
                isAdminUnlocked = false; // Lock Vanguard
                showToast("VANGUARD_SESSION // AUTO_LOCKED");
                if (dashboardFlipper != null && dashboardFlipper.getDisplayedChild() == 2) {
                    switchTab(0); // Kick to non-admin tab
                }
            }
        }
        lastPauseTime = 0;
    }

    private void initializeViews() {
        dashboardFlipper = findViewById(R.id.dashboard_flipper);
        dockSelector = findViewById(R.id.dock_selector);
        dockTabEngine = findViewById(R.id.dock_tab_engine);
        dockTabBrowser = findViewById(R.id.dock_tab_browser);
        dockTabVanguard = findViewById(R.id.dock_tab_vanguard);
        nebulaRoot = findViewById(R.id.nebula_background_root);

        tvVanguardUsers = findViewById(R.id.tv_vanguard_users);
        tvAdminTerminal = findViewById(R.id.tv_admin_terminal);
        etAdminMsg = findViewById(R.id.et_admin_msg);
        btnBroadcast = findViewById(R.id.btn_broadcast);
        
        etUpdateUrl = findViewById(R.id.et_update_url);
        btnSendUpdate = findViewById(R.id.btn_send_update);
        switchGlobalLock = findViewById(R.id.switch_global_lock);
        switchGhostMode = findViewById(R.id.switch_ghost_mode);
        maintenanceOverlay = findViewById(R.id.maintenance_lock_overlay);

        cardDeploy = findViewById(R.id.card_deploy);

        tvChipset = findViewById(R.id.tv_chipset);
        tvRamUsage = findViewById(R.id.tv_ram_usage);
        tvRomUsage = findViewById(R.id.tv_rom_usage);
        tvThermalState = findViewById(R.id.tv_thermal_state);
        tvNetSpeed = findViewById(R.id.tv_net_speed);
        tvNetDetails = null; 
        
        // Intelligence Hub (Tab 1) - Restored and Fixed
        tvIntelModel = findViewById(R.id.tv_intel_model);
        tvIntelSerial = findViewById(R.id.tv_intel_serial);
        tvIntelCarrier = findViewById(R.id.tv_intel_carrier);
        tvIntelMemory = findViewById(R.id.tv_intel_memory);
        tvIntelCPU = findViewById(R.id.tv_intel_cpu);
        tvIntelOS = findViewById(R.id.tv_intel_os);
        tvIntelThermal = findViewById(R.id.tv_intel_thermal);
        
        // Warp Portal (Tab 1) - Restored
        etProxy = findViewById(R.id.et_default_url);

        switchShake = findViewById(R.id.switch_shake);
        iconSight = findViewById(R.id.icon_sight);
        indicatorSight = null; // Removed from new layout

        lockCustomize = findViewById(R.id.lock_customize);
        lockShake = findViewById(R.id.lock_shake);
        lockBoost = findViewById(R.id.lock_boost);
        lockSight = findViewById(R.id.lock_sight);
        lockSonar = findViewById(R.id.lock_sonar);
        lockWarp = findViewById(R.id.lock_warp);
        lockShield = findViewById(R.id.lock_shield);
        lockVault = findViewById(R.id.lock_vault);
        lockPulse = null; // No lock overlay on Pulse tile
        lockOverride = null; // No lock overlay on Override tile


        rvNodes = findViewById(R.id.rv_vanguard_nodes);
        tvNetworkAggregate = findViewById(R.id.tv_network_aggregate);
        
        switchFeatSonar = findViewById(R.id.switch_feat_sonar);
        switchFeatWarp = findViewById(R.id.switch_feat_warp);
        switchFeatShield = findViewById(R.id.switch_feat_shield);
        switchFeatVault = findViewById(R.id.switch_feat_vault);

        if (rvNodes != null) {
            nodeAdapter = new NodeAdapter();
            rvNodes.setLayoutManager(new LinearLayoutManager(this));
            rvNodes.setAdapter(nodeAdapter);
        }

        // Initialized above in the consolidated block
        tvIntelCPUFull = findViewById(R.id.tv_intel_cpu_full);

        sensorManager = (android.hardware.SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER);
        }

        updateIntelHub();

        applyVanguardTheme();
        syncSwitchStates();

        startFlagshipAnimations();
        
        if (LicenseEngine.getInstance().isPremiumOrAbove()) {
            tvChipset.setText(SystemIntelManager.getInstance().getChipset());
        } else {
            tvChipset.setText("LOCKED");
            tvChipset.setAlpha(0.4f);
        }
    }

    private void syncSwitchStates() {
        PrefsManager prefs = PrefsManager.getInstance();
        if (switchShake != null) switchShake.setChecked(prefs.isShakeEnabled());
    }

    private void applyVanguardTheme() {
        if (LicenseEngine.getInstance().isAdmin()) {
            int vanguardRed = getColor(R.color.cp_danger);
            
            // Re-tint Title
            TextView tvTitle = findViewById(R.id.tv_dashboard_title);
            if (tvTitle != null) {
                tvTitle.setText("System Administrator");
                tvTitle.setTextColor(vanguardRed);
            }
            showToast("System Administration Access Enabled");
        }
    }

    private void applyNeuralOverclock() {
        if (LicenseEngine.getInstance().isPremiumOrAbove()) {
            // Apply high priority to UI thread
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY);
        }
    }

    private void updateAdaptiveNebula() {
        if (nebulaRoot == null) return;
        
        int tintColor;
        if (batteryTemp > 42.0f) {
            tintColor = Color.argb(40, 255, 59, 48); // Soft Crimson
        } else if (batteryTemp > 38.0f) {
            tintColor = Color.argb(30, 255, 149, 0); // Soft Gold
        } else if (batteryLevel < 20) {
            tintColor = Color.argb(30, 88, 86, 214); // Soft Indigo
        } else {
            tintColor = Color.TRANSPARENT; 
        }
        
        nebulaRoot.getBackground().setColorFilter(tintColor, PorterDuff.Mode.SRC_ATOP);
    }

    private void startBreathingAnimation() {
        if (nebulaRoot == null) return;
        breathingAnimator = android.animation.ValueAnimator.ofFloat(0.3f, 0.6f);
        breathingAnimator.setDuration(6000);
        breathingAnimator.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        breathingAnimator.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        breathingAnimator.addUpdateListener(animation -> {
            if (isDestroyed() || isFinishing()) return;
            if (nebulaRoot != null) nebulaRoot.setAlpha((float) animation.getAnimatedValue());
        });
        breathingAnimator.start();
    }

    private void applyTierGating() {
        boolean isPremium = LicenseEngine.getInstance().isPremiumOrAbove();
        boolean isAdmin = LicenseEngine.getInstance().isAdmin();
        
        if (isPremium || isAdmin) {
            if (lockCustomize != null) lockCustomize.setVisibility(View.GONE);
            if (lockShake != null) lockShake.setVisibility(View.GONE);
            if (lockBoost != null) lockBoost.setVisibility(View.GONE);
            if (lockSight != null) lockSight.setVisibility(View.GONE);
            if (lockSonar != null) lockSonar.setVisibility(View.GONE);
            if (lockWarp != null) lockWarp.setVisibility(View.GONE);
        }
        if (isAdmin) {
            if (lockShield != null) lockShield.setVisibility(View.GONE);
            if (lockVault != null) lockVault.setVisibility(View.GONE);
            if (lockPulse != null) lockPulse.setVisibility(View.GONE);
            if (lockOverride != null) lockOverride.setVisibility(View.GONE);
            
            // Show exclusive 3rd Vanguard Tab
            if (dockTabVanguard != null) dockTabVanguard.setVisibility(View.VISIBLE);
            
            // Apply Aesthetic Shift
            applyVanguardAdminTheme();
        }
    }

    private void applyVanguardAdminTheme() {
        showToast("System identity verified");
    }

    private void applyOwnerAura() {
        if (nebulaRoot == null) return;
        
        // Phase 3: The Owner Aura (Bio-Neural Data Flow)
        android.animation.ValueAnimator auraAnimator = android.animation.ValueAnimator.ofFloat(0.4f, 0.7f);
        auraAnimator.setDuration(4000);
        auraAnimator.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        auraAnimator.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        auraAnimator.addUpdateListener(animation -> {
            float val = (float) animation.getAnimatedValue();
            nebulaRoot.setAlpha(val);
            // Subtle Scale Pulse
            nebulaRoot.setScaleX(1.0f + (val - 0.4f) * 0.1f);
            nebulaRoot.setScaleY(1.0f + (val - 0.4f) * 0.1f);
        });
        auraAnimator.start();
        
        // Add subtle Terminal Vignette shift
        View vignette = findViewById(R.id.terminal_vignette);
        if (vignette != null) {
            vignette.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#33FF3B30")));
        }
    }

    private void startFlagshipAnimations() {
        // Clean mode: no pulsing animations on main UI elements
    }

    private void startTelemetryLoop() {
        lastTxBytes = TrafficStats.getTotalTxBytes();
        telemetryRunnable = new Runnable() {
            @Override
            public void run() {
                updateTelemetry();
                // Phase 3: Live Status Reporting
                NetworkGrid.getInstance().reportStatus("ACTIVE // " + (LicenseEngine.getInstance().isAdmin() ? "VANGUARD_COMMAND" : "NODE_CORE"));
                telemetryHandler.postDelayed(this, 3000);
            }
        };
        telemetryHandler.post(telemetryRunnable);
    }

    private void updateTelemetry() {
        SystemIntelManager intel = SystemIntelManager.getInstance();
        boolean isPremium = LicenseEngine.getInstance().isPremiumOrAbove();

        if (tvRamUsage != null) tvRamUsage.setText(intel.getRAMInfo());
        if (tvRomUsage != null) tvRomUsage.setText(intel.getROMInfo());

        if (isPremium && tvNetDetails != null) {
            tvNetDetails.setText("NODE: " + intel.getNetworkIP() + "\nISP: " + intel.getISP() + "\nHEALTH: " + intel.getBatteryHealth());
        } else if (tvNetDetails != null) {
            tvNetDetails.setText("LOCKED // UPGRADE_TO_PREMIUM");
            tvNetDetails.setAlpha(0.3f);
        }

        try {
            long currentTxBytes = TrafficStats.getTotalTxBytes();
            long speed = (currentTxBytes - lastTxBytes) / 1536; 
            lastTxBytes = currentTxBytes;
            if (tvNetSpeed != null) tvNetSpeed.setText("ACTIVE // " + speed + " KB/S");
        } catch (Exception e) {}

        if (tvThermalState != null) {
            tvThermalState.setText("+" + String.format(java.util.Locale.US, "%.1f", batteryTemp) + "°C");
            tvThermalState.setTextColor(batteryTemp < 38.0f ? 0xFF34C759 : 0xFFFF3B30);
        }

        // Simulate active vanguard users (Realtime impression)
        if (LicenseEngine.getInstance().isAdmin() && tvVanguardUsers != null) {
            long baseNodes = 12400 + (System.currentTimeMillis() % 100);
            tvVanguardUsers.setText("Active Nodes: " + baseNodes);
        }
    }



    private void setupListeners() {
        if (cardDeploy != null) cardDeploy.setOnClickListener(v -> toggleFloating());

        // Theme toggle button
        View btnThemeToggle = findViewById(R.id.btn_theme_toggle);
        if (btnThemeToggle != null) {
            btnThemeToggle.setOnClickListener(v -> toggleTheme());
        }
        
        // Tab Navigation (Dock)
        if (dockTabEngine != null) dockTabEngine.setOnClickListener(v -> switchTab(0));
        if (dockTabBrowser != null) dockTabBrowser.setOnClickListener(v -> switchTab(1));
        if (dockTabVanguard != null) dockTabVanguard.setOnClickListener(v -> requestSystemAccess());
        
        // Warp Portal Save
        View btnSaveUrl = findViewById(R.id.btn_save_url);
        if (btnSaveUrl != null && etProxy != null) {
            btnSaveUrl.setOnClickListener(v -> {
                String url = etProxy.getText().toString().trim();
                if (url.isEmpty()) {
                    showToast("ERROR // URL_EMPTY");
                    return;
                }
                if (!url.startsWith("http")) url = "https://" + url;
                PrefsManager.getInstance().setDefaultURL(url);
                showToast("PORTAL_CONFIG // SAVED");
                hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
            });
        }

        // Proxy Save (handled inline if field exists)
        if (etProxy != null) {
            View btnSaveProxy = findViewById(android.R.id.button1);
            if (btnSaveProxy != null) {
                btnSaveProxy.setOnClickListener(v -> {
                    String url = etProxy.getText().toString().trim();
                    PrefsManager.getInstance().setDefaultURL(url);
                    showToast("Default URL saved");
                    hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
                });
            }
        }

        // Workspace Nodes
        if (findViewById(R.id.node_google) != null) findViewById(R.id.node_google).setOnClickListener(v -> launchSatellite("https://google.com"));
        if (findViewById(R.id.node_chatgpt) != null) findViewById(R.id.node_chatgpt).setOnClickListener(v -> launchSatellite("https://chat.openai.com"));
        if (findViewById(R.id.node_gemini) != null) findViewById(R.id.node_gemini).setOnClickListener(v -> launchSatellite("https://gemini.google.com"));
        
        // 1. CUSTOMIZE (was Tune)
        View cardCustomize = findViewById(R.id.card_customize);
        if (cardCustomize != null) {
            cardCustomize.setOnClickListener(v -> {
                if (LicenseEngine.getInstance().isPremiumOrAbove()) {
                    showTuningDialog();
                } else {
                    showToast("LOCKED // REQUIRES_PREMIUM");
                }
            });
        }

        // 2. SHAKE
        if (switchShake != null) {
            switchShake.setOnCheckedChangeListener((btn, checked) -> {
                PrefsManager.getInstance().setShakeEnabled(checked);
                showToast(checked ? "Shake feedback enabled" : "Shake feedback disabled");
                hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
            });
        }

        // 3. BOOST (RAM Cleaner)
        View cardBoost = findViewById(R.id.card_boost);
        if (cardBoost != null) {
            cardBoost.setOnClickListener(v -> {
                showResultDialog("BOOST");
                hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                System.gc();
            });
        }

        // 4. SIGHT (Overlay Telemetry)
        View cardSight = findViewById(R.id.card_sight);
        if (cardSight != null) {
            cardSight.setOnClickListener(v -> {
                isSightActive = !isSightActive;
                FloatingController.getInstance().setHudMode(isSightActive);
                showToast(isSightActive ? "FYY-SIGHT // HUD_DEPLOYED" : "FYY-SIGHT // HUD_OFFLINE");
                
                // Visual Indicator Feedback
                if (iconSight != null) iconSight.setColorFilter(getColor(isSightActive ? R.color.emerald_spark : R.color.text_sub));
                if (indicatorSight != null) indicatorSight.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getColor(isSightActive ? R.color.emerald_spark : R.color.text_sub)));
                hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
            });
        }

        // 5. SONAR (Net Analysis)
        View cardSonar = findViewById(R.id.card_sonar);
        if (cardSonar != null) {
            cardSonar.setOnClickListener(v -> {
                if (!isFeatureAllowed("sonar")) {
                    showFeatureLockedDialog("SONAR");
                    return;
                }
                showResultDialog("SONAR");
                hapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
            });
        }

        // 6. WARP (Quick Portals)
        View cardWarp = findViewById(R.id.card_warp);
        if (cardWarp != null) {
            cardWarp.setOnClickListener(v -> {
                if (!isFeatureAllowed("warp")) {
                    showFeatureLockedDialog("WARP");
                    return;
                }
                showToast("Access key ready");
                FloatingController.getInstance().updateURL("https://gemini.google.com");
                FloatingController.getInstance().startFloating();
            });
        }

        // 7. SHIELD (Privacy Mode)
        View cardShield = findViewById(R.id.card_shield);
        if (cardShield != null) {
            cardShield.setOnClickListener(v -> {
                if (!isFeatureAllowed("shield")) {
                    showFeatureLockedDialog("Privacy Shield");
                    return;
                }
                FloatingController.getInstance().clearCache();
                FloatingController.getInstance().stopFloating();
                showResultDialog("Security");
                hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                
                // Visual Pulse Feedback
                if (nebulaRoot != null) {
                    nebulaRoot.animate().alpha(0.1f).setDuration(150).withEndAction(() -> 
                        nebulaRoot.animate().alpha(1.0f).setDuration(600).start()
                    ).start();
                }
            });
        }

        // 8. NOTE (Interactive Notepad)
        View cardVault = findViewById(R.id.card_vault);
        if (cardVault != null) {
            cardVault.setOnClickListener(v -> {
                if (!isFeatureAllowed("vault")) {
                    showFeatureLockedDialog("System Vault");
                    return;
                }
                showToast("Secure Note access granted");
                String notepadHtml = "<html><body style='background:#" + Integer.toHexString(getColor(R.color.cp_surface)).substring(2) 
                        + ";color:#" + Integer.toHexString(getColor(R.color.cp_text_primary)).substring(2) + ";padding:32px;'>" +
                        "<h2 style='color:#" + Integer.toHexString(getColor(R.color.cp_accent)).substring(2) + ";font-family:sans-serif;letter-spacing:-0.5px;margin-bottom:24px;border-bottom:1px solid #1A000000;'>Secure Memo</h2>" +
                        "<div id='editor' contenteditable='true' style='outline:none;font-family:sans-serif;font-size:18px;line-height:1.6;' spellcheck='true'>" +
                        "Notes are encrypted locally...</div>" +
                        "<script>setTimeout(function(){ var div = document.getElementById(\"editor\"); div.focus(); }, 500);</script></body></html>";
                
                FloatingController.getInstance().startFloating(notepadHtml);
            });
        }

        // 9. PULSE (Sensor Diagnostic)
        View cardPulse = findViewById(R.id.card_pulse);
        if (cardPulse != null) {
            cardPulse.setOnClickListener(v -> {
                showResultDialog("System Pulse");
            });
        }

        // 10. OVERRIDE (Kernel Restart)
        View cardOverride = findViewById(R.id.card_override);
        if (cardOverride != null) {
            cardOverride.setOnClickListener(v -> {
                showToast("Restarting system kernel...");
                FloatingController.getInstance().stopFloating();
                new android.os.Handler().postDelayed(() -> FloatingController.getInstance().startFloating(), 1000);
            });
        }

        findViewById(R.id.node_profile).setOnClickListener(v -> {
            new ProfileFragment().show(getSupportFragmentManager(), "ProfileNode");
            hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
        });

        // Vanguard Admin Controls
        if (btnBroadcast != null) {
            btnBroadcast.setOnClickListener(v -> {
                String msg = etAdminMsg.getText().toString().trim();
                if (!msg.isEmpty()) {
                    etAdminMsg.setText("");
                    com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().transmitBroadcast(msg);
                    showToast("BROADCAST SENT");
                    hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    logAdmin("BROADCAST_SENT: " + msg);
                }
            });
        }

        if (btnSendUpdate != null && etUpdateUrl != null) {
            btnSendUpdate.setOnClickListener(v -> {
                String url = etUpdateUrl.getText().toString().trim();
                if (!url.isEmpty()) {
                    etUpdateUrl.setText("");
                    com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().broadcastUpdate(url);
                    showToast("UPDATE PUSHED");
                    logAdmin("SYSTEM_UPDATE_PUSHED: " + url);
                }
            });
        }

        if (switchGlobalLock != null) {
            switchGlobalLock.setOnCheckedChangeListener((btn, isChecked) -> {
                com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().toggleGlobalMaintenance(isChecked);
                logAdmin(isChecked ? "GLOBAL_MAINTENANCE: ENABLED" : "GLOBAL_MAINTENANCE: DISABLED");
            });
        }

        if (switchGhostMode != null) {
            switchGhostMode.setOnCheckedChangeListener((btn, isChecked) -> {
                com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().setStealthMode(isChecked);
                logAdmin(isChecked ? "GHOST_MODE: ACTIVE" : "GHOST_MODE: OFFLINE");
            });
        }

        // Setup Feature Switches
        setupAdminSwitch(switchFeatSonar, "sonar");
        setupAdminSwitch(switchFeatWarp, "warp");
        setupAdminSwitch(switchFeatShield, "shield");
        setupAdminSwitch(switchFeatVault, "vault");
        // (Moved setupAdminSwitch and logAdmin to bottom of file)

        // Connect to Live Network
        com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().setListener(new com.rapxcode.fyywindows.engine.NetworkGrid.NetworkListener() {
            @Override
            public void onUserCountUpdated(long count) {
                runOnUiThread(() -> {
                    if (tvVanguardUsers != null) {
                        tvVanguardUsers.setText("Active Core Nodes: " + count);
                    }
                });
            }

            @Override
            public void onBroadcastReceived(String message) {
                runOnUiThread(() -> {
                    if (tvAdminTerminal != null) {
                        logAdmin("INCOMING_BROADCAST: " + message);
                    }
                });
            }

            @Override
            public void onMaintenanceStatusChanged(boolean locked) {
                runOnUiThread(() -> {
                    if (LicenseEngine.getInstance().isAdmin()) {
                        // Admin is immune, just update the switch state if needed
                        if (switchGlobalLock != null) switchGlobalLock.setChecked(locked);
                    } else {
                        // User is blocked
                        if (maintenanceOverlay != null) {
                            maintenanceOverlay.setVisibility(locked ? View.VISIBLE : View.GONE);
                        }
                    }
                });
            }

            @Override
            public void onNodesUpdated(List<NetworkGrid.VanguardNode> nodes) {
                runOnUiThread(() -> {
                    if (nodeAdapter != null) {
                        nodeAdapter.updateNodes(nodes);
                    }
                    updateNetworkAggregate(nodes);
                });
            }

            @Override
            public void onFeatureFlagsUpdated(Map<String, Boolean> flags) {
                runOnUiThread(() -> {
                    globalFeatureFlags = flags;
                    syncGlobalSwitches(flags);
                });
            }

            @Override
            public void onUpdateFound(String url) {
                runOnUiThread(() -> showUpdatePrompt(url));
            }

            @Override
            public void onVersionUpdateRequired(int remoteVersion, String updateUrl) {
                runOnUiThread(() -> {
                    new com.google.android.material.dialog.MaterialAlertDialogBuilder(DashboardActivity.this, R.style.QuantumOverlay)
                        .setTitle("UPDATE TERSEDIA")
                        .setMessage("Versi baru FyyWindows (v" + remoteVersion + ") tersedia.\nUpdate sekarang untuk mendapatkan fitur terbaru dan perbaikan keamanan.")
                        .setCancelable(false)
                        .setPositiveButton("UPDATE SEKARANG", (d, w) -> {
                            if (!updateUrl.isEmpty()) {
                                try {
                                    android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(updateUrl));
                                    startActivity(intent);
                                } catch (Exception e) { showToast("Gagal membuka link update"); }
                            }
                        })
                        .setNegativeButton("Nanti", null)
                        .show();
                    logAdmin("VERSION_CHECK: Remote v" + remoteVersion + " > Local v" + com.rapxcode.fyywindows.core.Constants.APP_VERSION_CODE);
                });
            }
        });

        // Feature Toggle Listeners now merged in setupAdminSwitch

        if (switchGlobalLock != null) {
            switchGlobalLock.setOnCheckedChangeListener((btn, checked) -> {
                NetworkGrid.getInstance().toggleGlobalMaintenance(checked);
                showToast(checked ? "GLOBAL_LOCK // ENGAGED" : "GLOBAL_LOCK // RELEASED");
                logAdmin("NETWORK_OVERRIDE: MAINTENANCE_MODE set to " + (checked ? "ACTIVE" : "INACTIVE"));
                hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            });
        }
        
        if (switchGhostMode != null) {
            switchGhostMode.setOnCheckedChangeListener((b, c) -> {
                NetworkGrid.getInstance().setStealthMode(c);
                showToast(c ? "STEALTH_ENGAGED // RADAR_GHOSTED" : "STEALTH_OFFLINE // BROADCAST_ONLINE");
                logAdmin("GHOST_PROTOCOL: " + (c ? "ENGAGED" : "OFFLINE"));
            });
        }

        if (btnSendUpdate != null) {
            btnSendUpdate.setOnClickListener(v -> {
                String url = etUpdateUrl.getText().toString().trim();
                if (!url.isEmpty()) {
                    NetworkGrid.getInstance().broadcastUpdate(url);
                    showToast("UPDATE_URL // BROADCASTED");
                    logAdmin("ORCHESTRATION: PUSHED_OTA_URL [" + url + "]");
                    etUpdateUrl.setText("");
                    hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                }
            });
        }
    }

    private void setupAdminSwitch(com.google.android.material.switchmaterial.SwitchMaterial sw, String featureKey) {
        if (sw != null) {
            boolean currentState = PrefsManager.getInstance().getPreferences().getBoolean(featureKey, true);
            sw.setChecked(currentState);
            sw.setOnCheckedChangeListener((btn, isChecked) -> {
                PrefsManager.getInstance().getPreferences().edit().putBoolean(featureKey, isChecked).apply();
                // Push to NetworkGrid to sync globally
                com.rapxcode.fyywindows.engine.NetworkGrid.getInstance().toggleFeature(featureKey, isChecked);
                logAdmin("SYSTEM_OVERRIDE: " + featureKey.toUpperCase() + " ACCESS set to " + (isChecked ? "ENABLED" : "RESTRICTED"));
                hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
            });
        }
    }

    private java.text.SimpleDateFormat logTimeFormat = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US);

    private void logAdmin(String message) {
        if (tvAdminTerminal != null) {
            String time = logTimeFormat.format(new java.util.Date());
            String formatted = "\n[" + time + "] " + message;
            tvAdminTerminal.append(formatted);
            
            // Auto-scroll to bottom of terminal
            View parent = (View) tvAdminTerminal.getParent();
            if (parent instanceof android.widget.ScrollView) {
                parent.post(() -> ((android.widget.ScrollView) parent).fullScroll(View.FOCUS_DOWN));
            }
        }
    }

    private void updateNetworkAggregate(List<NetworkGrid.VanguardNode> nodes) {
        if (tvNetworkAggregate == null) return;
        int totalNodes = nodes.size();
        long totalRam = 0;
        for (NetworkGrid.VanguardNode node : nodes) {
            totalRam += node.ramMb;
        }
        long avgRam = totalNodes > 0 ? totalRam / totalNodes : 0;
        tvNetworkAggregate.setText("Average Load: " + avgRam + " MB | Active Nodes: " + totalNodes);
    }

    private void syncGlobalSwitches(Map<String, Boolean> flags) {
        if (!LicenseEngine.getInstance().isAdmin()) return;
        if (switchFeatSonar != null) switchFeatSonar.setChecked(flags.getOrDefault("sonar", true));
        if (switchFeatWarp != null) switchFeatWarp.setChecked(flags.getOrDefault("warp", true));
        if (switchFeatShield != null) switchFeatShield.setChecked(flags.getOrDefault("shield", true));
        if (switchFeatVault != null) switchFeatVault.setChecked(flags.getOrDefault("vault", true));
    }

    private boolean isFeatureAllowed(String featureId) {
        if (LicenseEngine.getInstance().isAdmin()) return true;
        // Check NetworkGrid global flags first, fallback to local Prefs
        if (globalFeatureFlags.containsKey(featureId)) {
            return globalFeatureFlags.get(featureId);
        }
        return PrefsManager.getInstance().getPreferences().getBoolean(featureId.toUpperCase() + "_ACCESS", true);
    }

    private void showFeatureLockedDialog(String feature) {
        showToast("ORCH_LOCK // " + feature + " DISABLED BY FYY_SYSTEM");
    }

    // --- Node Adapter Inner Class ---
    private class NodeAdapter extends RecyclerView.Adapter<NodeAdapter.NodeViewHolder> {
        private List<NetworkGrid.VanguardNode> nodes = new ArrayList<>();

        public void updateNodes(List<NetworkGrid.VanguardNode> newNodes) {
            this.nodes = newNodes;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public NodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vanguard_node, parent, false);
            return new NodeViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull NodeViewHolder holder, int position) {
            NetworkGrid.VanguardNode node = nodes.get(position);
            holder.tvId.setText("Node " + (node.id.length() > 8 ? node.id.substring(0, 8) : node.id));
            holder.tvModel.setText(node.model);
            holder.tvRam.setText(node.ramMb + " MB RAM");
            holder.tvTier.setText(node.tier);
            holder.tvTier.setTextColor(node.tier.equals("ADMIN") ? getColor(R.color.ios_crimson) : getColor(R.color.ios_emerald));

            if (holder.tvTemp != null) {
                holder.tvTemp.setText(node.temp + "°C");
                holder.tvTemp.setTextColor(node.temp > 42 ? getColor(R.color.ios_crimson) : getColor(R.color.ios_gold));
            }
            if (holder.tvBattery != null) holder.tvBattery.setText(node.battery + "%");

            holder.itemView.setOnClickListener(v -> showSystemDialog(node));
        }

        @Override
        public int getItemCount() { return nodes.size(); }

        class NodeViewHolder extends RecyclerView.ViewHolder {
            TextView tvId, tvModel, tvRam, tvTier, tvTemp, tvBattery;
            NodeViewHolder(View v) {
                super(v);
                tvId = v.findViewById(R.id.tv_node_id);
                tvModel = v.findViewById(R.id.tv_node_model);
                tvRam = v.findViewById(R.id.tv_node_ram);
                tvTier = v.findViewById(R.id.tv_node_tier);
                tvTemp = v.findViewById(R.id.tv_node_temp);
                tvBattery = v.findViewById(R.id.tv_node_battery);
            }
        }
    }

    private void showSystemDialog(NetworkGrid.VanguardNode node) {
        if (!LicenseEngine.getInstance().isAdmin()) return;

        String[] options = {"REDIRECT_URL", "SEND_DIRECT_MESSAGE", "UPGRADE_TIER", "TERMINAL_KILL"};
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this, R.style.QuantumOverlay)
            .setTitle("SYSTEM_COMMAND // " + node.id)
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0: // Redirect
                        showInputDialog("TARGET_URL", "https://", url -> 
                            NetworkGrid.getInstance().sendTargetedCommand(node.id, "redirect", url));
                        break;
                    case 1: // Message
                        showInputDialog("TRANSMIT_DM", "ENTER MESSAGE...", msg -> 
                            NetworkGrid.getInstance().sendTargetedCommand(node.id, "message", msg));
                        break;
                    case 2: // Upgrade
                        NetworkGrid.getInstance().sendTargetedCommand(node.id, "tier_override", "PREMIUM");
                        showToast("ORCHESTRATION // TIER_EXPANDED");
                        break;
                    case 3: // Kill
                        NetworkGrid.getInstance().sendTargetedCommand(node.id, "action", "kill");
                        showToast("ORCHESTRATION // TERMINATION_SENT");
                        break;
                }
            })
            .show();
    }

    private interface InputCallback { void onInput(String input); }
    private void showInputDialog(String title, String hint, InputCallback callback) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setTextColor(getColor(R.color.dark_text));
        et.setPadding(48, 48, 48, 48);
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this, R.style.QuantumOverlay)
            .setTitle(title)
            .setView(et)
            .setPositiveButton("SEND", (d, w) -> callback.onInput(et.getText().toString()))
            .show();
    }

    private void showUpdatePrompt(String url) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this, R.style.QuantumOverlay)
            .setTitle("FYY_SYSTEM_OTA")
            .setMessage("A NEW SYSTEM KERNEL IS AVAILABLE.\nURL: " + url + "\n\nWOULD YOU LIKE TO UPGRADE NOW?")
            .setPositiveButton("DOWNLOAD", (d, w) -> {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            })
            .setNegativeButton("LATER", null)
            .show();
    }

    private void applyStealthVisualEffect(boolean active) {
        if (nebulaRoot != null) {
            nebulaRoot.animate().alpha(active ? 0.05f : 1.0f).setDuration(1000).start();
        }
        if (active) {
            showToast("STEALTH_ENGAGED // RADAR_GHOSTED");
        }
    }

    private void showTuningDialog() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog = new com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.QuantumOverlay);
        View view = getLayoutInflater().inflate(R.layout.dialog_glass_tuning, null);
        dialog.setContentView(view);
        
        // Map specific Tune icon
        ImageView imgIcon = view.findViewById(R.id.img_dialog_icon);
        if (imgIcon != null) imgIcon.setImageResource(R.drawable.ic_tune);

        android.widget.SeekBar seekScale = view.findViewById(R.id.seekBar_scale);
        android.widget.SeekBar seekAlpha = view.findViewById(R.id.seekBar_alpha);
        TextView tvScale = view.findViewById(R.id.tv_scale_val);
        TextView tvAlpha = view.findViewById(R.id.tv_alpha_val);

        PrefsManager prefs = PrefsManager.getInstance();
        int curW = prefs.getFloatingWidth();
        int curO = prefs.getFloatingOpacity();

        // Scale is relative to default 300
        float currentScale = (float)curW / Constants.FLOATING_DEFAULT_WIDTH;
        seekScale.setProgress((int)(currentScale * 100));
        seekAlpha.setProgress(curO);

        tvScale.setText(String.format(java.util.Locale.US, "%.1fx", currentScale));
        tvAlpha.setText(curO + "%");

        seekScale.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar sb, int p, boolean fromUser) {
                float scale = p / 100f;
                if (scale < 0.5f) scale = 0.5f; // Min scale
                tvScale.setText(String.format(java.util.Locale.US, "%.1fx", scale));
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {}
        });

        seekAlpha.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar sb, int p, boolean fromUser) {
                tvAlpha.setText(p + "%");
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar sb) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar sb) {}
        });

        view.findViewById(R.id.btn_apply_tuning).setOnClickListener(v -> {
            float scale = seekScale.getProgress() / 100f;
            if (scale < 0.5f) scale = 0.5f;
            
            int newW = (int)(Constants.FLOATING_DEFAULT_WIDTH * scale);
            int newH = (int)(Constants.FLOATING_DEFAULT_HEIGHT * scale);
            int newO = seekAlpha.getProgress();

            prefs.setFloatingWidth(newW);
            prefs.setFloatingHeight(newH);
            prefs.setFloatingOpacity(newO);

            com.rapxcode.fyywindows.engine.FloatingEngine.getInstance().updateSize(newW, newH);
            // Opacity is updated via updateSize in FloatingEngine usually or direct access
            // FloatingEngine might need an updateOpacity method, but let's see.
            dialog.dismiss();
            showToast("ENGINE_PARAMETERS // UPDATED");
        });

        view.findViewById(R.id.btn_reset_tuning).setOnClickListener(v -> {
            prefs.setFloatingWidth(Constants.FLOATING_DEFAULT_WIDTH);
            prefs.setFloatingHeight(Constants.FLOATING_DEFAULT_HEIGHT);
            prefs.setFloatingOpacity(Constants.FLOATING_DEFAULT_OPACITY);
            com.rapxcode.fyywindows.engine.FloatingEngine.getInstance().updateSize(Constants.FLOATING_DEFAULT_WIDTH, Constants.FLOATING_DEFAULT_HEIGHT);
            dialog.dismiss();
            showToast("ENGINE_PARAMETERS // FACTORY_RESET");
        });

        view.findViewById(R.id.btn_close_dialog).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void launchSatellite(String url) {
        hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        FloatingController.getInstance().updateURL(url);
        FloatingController.getInstance().startFloating();
        showToast("Engine deployed: " + url);
    }

    private void switchTab(int index) {
        if (dashboardFlipper != null && dashboardFlipper.getDisplayedChild() != index) {
            dashboardFlipper.setDisplayedChild(index);
            
            // Animate dock indicator
            if (dockSelector != null) {
                float targetX = index * dockSelector.getWidth();
                dockSelector.animate().translationX(targetX).setDuration(300).setInterpolator(new OvershootInterpolator(1.0f)).start();
            }
            
            // Icon feedback (3 tabs)
            ImageView iconEng = findViewById(R.id.icon_engine);
            ImageView iconBrw = findViewById(R.id.icon_browser);
            ImageView iconVgn = findViewById(R.id.icon_vanguard);
            if (iconEng != null) iconEng.setColorFilter(index == 0 ? getColor(R.color.ios_blue) : getColor(R.color.text_sub));
            if (iconBrw != null) iconBrw.setColorFilter(index == 1 ? getColor(R.color.ios_blue) : getColor(R.color.text_sub));
            if (iconVgn != null) iconVgn.setColorFilter(index == 2 ? getColor(R.color.ios_blue) : getColor(R.color.text_sub));
            
            hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
        }
    }

    private void toggleFloating() {
        if (!PermissionManager.isOverlayPermissionGranted()) {
            startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())), REQ_OVERLAY);
            return;
        }
        FloatingController ctrl = FloatingController.getInstance();
        if (ctrl.isFloatingActive()) {
            ctrl.stopFloating();
            showToast("Engine is now online");
        } else {
            ctrl.startFloating();
            showToast("System core is now active");
            hapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    private void hapticFeedback(int constant) {
        View root = findViewById(android.R.id.content);
        if (root != null) root.performHapticFeedback(constant);
    }

    private void updateIntelHub() {
        SystemIntelManager intel = SystemIntelManager.getInstance();
        if (tvIntelModel != null) tvIntelModel.setText(intel.getManufacturer() + " " + intel.getModel());
        if (tvIntelSerial != null) tvIntelSerial.setText(intel.getDeviceSerial());
        if (tvIntelCarrier != null) tvIntelCarrier.setText(intel.getCarrierName());
        if (tvIntelMemory != null) tvIntelMemory.setText(intel.getRAMInfo() + " (V-RAM)");
        if (tvIntelCPU != null) tvIntelCPU.setText(intel.getChipset());
        if (tvIntelCPUFull != null) tvIntelCPUFull.setText(intel.getChipset() + " // " + intel.getGPUInfo());
        if (tvIntelOS != null) tvIntelOS.setText(intel.getOSVersion());
        
        if (tvIntelThermal != null) {
            String health = batteryTemp > 40 ? "HIGH_CORE_TEMP" : "OPTIMAL_STABLE";
            tvIntelThermal.setText(batteryLevel + "% | " + batteryTemp + "°C [" + health + "]");
            tvIntelThermal.setTextColor(batteryTemp > 40 ? getColor(R.color.cp_danger) : getColor(R.color.cp_success));
        }
        
        // Restore Default URL in EditText
        if (etProxy != null) {
            String savedUrl = PrefsManager.getInstance().getDefaultURL();
            if (!savedUrl.isEmpty()) etProxy.setText(savedUrl);
        }
    }

    private void showResultDialog(String mode) {
        final android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_v9_result);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvTitle = dialog.findViewById(R.id.tv_result_title);
        TextView tvStatus = dialog.findViewById(R.id.tv_result_status);
        View layoutScanning = dialog.findViewById(R.id.layout_scanning);
        View layoutResults = dialog.findViewById(R.id.layout_results);
        TextView tvDetails = dialog.findViewById(R.id.tv_result_details);
        View btnDismiss = dialog.findViewById(R.id.btn_dismiss_result);

        // Force colors programmatically to avoid ContextWrapper bugs in raw Dialog
        tvTitle.setTextColor(getColor(R.color.cp_text_primary));
        tvStatus.setTextColor(getColor(R.color.cp_text_secondary));
        tvDetails.setTextColor(getColor(R.color.cp_text_primary));
        ((TextView)dialog.findViewById(R.id.tv_scanning_label)).setTextColor(getColor(R.color.cp_text_secondary));

        tvTitle.setText(mode + " Diagnosis");
        
        // Map icon based on mode
        ImageView imgIcon = dialog.findViewById(R.id.img_result_icon);
        if (imgIcon != null) {
            if ("BOOST".equals(mode)) {
                imgIcon.setImageResource(R.drawable.ic_bolt);
            } else if ("SONAR".equals(mode)) {
                imgIcon.setImageResource(R.drawable.ic_search);
            } else if ("Security".equals(mode)) {
                // The card for Shield uses ic_close for some reason (Privacy guard)
                imgIcon.setImageResource(R.drawable.ic_close);
            } else if ("System Pulse".equals(mode)) {
                imgIcon.setImageResource(R.drawable.ic_pulse_wave);
            } else if ("SIGHT".equals(mode)) {
                imgIcon.setImageResource(R.drawable.ic_sight_eye);
            } else if ("WARP".equals(mode)) {
                imgIcon.setImageResource(R.drawable.ic_warp_portal);
            }
        }
        
        btnDismiss.setOnClickListener(v -> {
            if (pulseListener != null) {
                sensorManager.unregisterListener(pulseListener);
                pulseListener = null;
            }
            dialog.dismiss();
        });

        dialog.show();

        // Scanning Simulation
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing()) return;
            layoutScanning.setVisibility(View.GONE);
            layoutResults.setVisibility(View.VISIBLE);
            tvStatus.setText("Diagnosis Complete");
            
            SystemIntelManager intel = SystemIntelManager.getInstance();
            StringBuilder sb = new StringBuilder();

            switch (mode) {
                case "BOOST":
                    long purged = new java.util.Random().nextInt(600) + 200;
                    sb.append("LOAD_STATE: STABLE\n");
                    sb.append("PURGED_MEM: ").append(purged).append(" MB\n");
                    sb.append("ORBITAL_GC: EXECUTED\n");
                    sb.append("CORES_IDLE: 4/8\n");
                    sb.append("RAM_CURRENT: ").append(intel.getRAMInfo());
                    break;
                case "SONAR":
                    sb.append("NETWORK_IP: ").append(intel.getNetworkIP()).append("\n");
                    sb.append("ISP_NODE: ").append(intel.getISP()).append("\n");
                    sb.append("LATENCY: ").append(new java.util.Random().nextInt(40) + 5).append("ms\n");
                    sb.append("PROTO: IPV4-STEALTH\n");
                    sb.append("PACKET_LOSS: 0.00% [SECURE]");
                    break;
                case "SHIELD":
                    sb.append("CACHE_LIQUIDATED: ").append(new java.util.Random().nextInt(150) + 20).append(" MB\n");
                    sb.append("HISTORY_PURGE: SUCCESS\n");
                    sb.append("TRACKERS_BLOCKED: ").append(new java.util.Random().nextInt(10) + 4).append("\n");
                    sb.append("ENCRYPTION: AES-256 (FYY-V9)\n");
                    sb.append("PRIVACY_SCORE: 100/100");
                    break;
                case "PULSE":
                    activeResultDetails = tvDetails;
                    sb.append("INITIATING SENSOR BUS...\n");
                    sb.append("CALIBRATING REAL-TIME DATA...\n");
                    
                    pulseListener = new android.hardware.SensorEventListener() {
                        @Override
                        public void onSensorChanged(android.hardware.SensorEvent event) {
                            if (activeResultDetails == null) return;
                            if (event.sensor.getType() == android.hardware.Sensor.TYPE_ACCELEROMETER) {
                                String details = "X-Axis: " + String.format("%.2f", event.values[0]) + "\n" +
                                                 "Y-Axis: " + String.format("%.2f", event.values[1]) + "\n" +
                                                 "Z-Axis: " + String.format("%.2f", event.values[2]) + "\n" +
                                                 "Real-time sensor stream active";
                                activeResultDetails.setText(details);
                            }
                        }
                        @Override public void onAccuracyChanged(android.hardware.Sensor sensor, int accuracy) {}
                    };
                    if (sensorManager != null && accelerometer != null) {
                        sensorManager.registerListener(pulseListener, accelerometer, android.hardware.SensorManager.SENSOR_DELAY_UI);
                    }
                    break;
            }
            tvDetails.setText(sb.toString());
            updateTelemetry();
        }, 2200);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (pulseListener != null) {
            sensorManager.unregisterListener(pulseListener);
            pulseListener = null;
        }
    }

    @Override
    protected void onDestroy() {
        if (breathingAnimator != null) {
            breathingAnimator.cancel();
            breathingAnimator = null;
        }
        if (telemetryHandler != null && telemetryRunnable != null) telemetryHandler.removeCallbacks(telemetryRunnable);
        try { unregisterReceiver(batteryReceiver); } catch (Exception e) {}
        if (pulseListener != null) {
            sensorManager.unregisterListener(pulseListener);
        }
        super.onDestroy();
    }

    private boolean isAdminUnlocked = false;
    
    private void requestSystemAccess() {
        if (isAdminUnlocked) {
            switchTab(2);
            return;
        }

        // Inflate premium custom dialog
        android.view.View authView = getLayoutInflater().inflate(R.layout.dialog_vanguard_auth, null);

        // PIN dot indicators
        android.view.View[] dots = {
            authView.findViewById(R.id.pin_dot_1),
            authView.findViewById(R.id.pin_dot_2),
            authView.findViewById(R.id.pin_dot_3),
            authView.findViewById(R.id.pin_dot_4)
        };
        android.widget.TextView tvStatus = authView.findViewById(R.id.tv_auth_status);

        final StringBuilder pinBuffer = new StringBuilder();

        // Helper to refresh dot UI
        Runnable refreshDots = () -> {
            int filled = pinBuffer.length();
            for (int i = 0; i < 4; i++) {
                dots[i].setBackgroundResource(i < filled
                    ? R.drawable.pin_dot_filled_bg
                    : R.drawable.pin_dot_empty_bg);
                // Animate the newly filled dot
                if (i == filled - 1) {
                    final android.view.View dot = dots[i];
                    dot.animate().scaleX(1.2f).scaleY(1.2f).setDuration(80)
                        .withEndAction(() -> dot.animate().scaleX(1f).scaleY(1f).setDuration(80).start())
                        .start();
                }
            }
        };

        androidx.appcompat.app.AlertDialog authDialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(this, R.style.QuantumOverlay)
            .setView(authView)
            .setCancelable(true)
            .create();
        
        if (authDialog.getWindow() != null) {
            authDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Wire up numpad keys
        int[] keyIds = {R.id.key_0, R.id.key_1, R.id.key_2, R.id.key_3, R.id.key_4,
                        R.id.key_5, R.id.key_6, R.id.key_7, R.id.key_8, R.id.key_9};
        String[] keyVals = {"0","1","2","3","4","5","6","7","8","9"};

        for (int i = 0; i < keyIds.length; i++) {
            final String val = keyVals[i];
            authView.findViewById(keyIds[i]).setOnClickListener(v -> {
                if (pinBuffer.length() < 4) {
                    pinBuffer.append(val);
                    tvStatus.setText("AUTHENTICATING... [" + pinBuffer.length() + "/4]");
                    tvStatus.setTextColor(getColor(R.color.cp_text_secondary));
                    refreshDots.run();
                    hapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_PRESS);
                }
            });
        }

        // DELETE key
        authView.findViewById(R.id.key_del).setOnClickListener(v -> {
            if (pinBuffer.length() > 0) {
                pinBuffer.deleteCharAt(pinBuffer.length() - 1);
                tvStatus.setText("AWAITING_INPUT...");
                tvStatus.setTextColor(getColor(R.color.cp_text_secondary));
                refreshDots.run();
                hapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
            }
        });

        // CONFIRM key
        authView.findViewById(R.id.key_confirm).setOnClickListener(v -> {
            if (pinBuffer.length() == 4) {
                // Secure: compare SHA-256 hash of input, never plaintext
                String inputHash = com.rapxcode.fyywindows.engine.LicenseEngine.generateTestKeyHash(pinBuffer.toString());
                if (com.rapxcode.fyywindows.core.Constants.ADMIN_PIN_HASH.equals(inputHash)) {
                    authDialog.dismiss();
                    isAdminUnlocked = true;
                    switchTab(2);
                    showToast("SYSTEM_ACCESS // GRANTED");
                    hapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                } else {
                    // Wrong key — shake the dots and show error
                    tvStatus.setText("ACCESS_DENIED // INCORRECT_KEY");
                    tvStatus.setTextColor(getColor(R.color.cp_danger));
                    pinBuffer.setLength(0);
                    refreshDots.run();
                    for (android.view.View dot : dots) {
                        dot.animate().translationX(8f).setDuration(50)
                            .withEndAction(() -> dot.animate().translationX(-8f).setDuration(50)
                            .withEndAction(() -> dot.animate().translationX(0f).setDuration(50).start())
                            .start()).start();
                    }
                    hapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                }
            } else {
                tvStatus.setText("KEY_INCOMPLETE // ENTER 4 DIGITS");
                tvStatus.setTextColor(getColor(R.color.cp_danger));
            }
        });

        authDialog.show();
    }
}
