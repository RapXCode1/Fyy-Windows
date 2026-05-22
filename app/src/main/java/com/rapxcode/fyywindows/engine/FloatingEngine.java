package com.rapxcode.fyywindows.engine;

import android.content.Context;
import android.graphics.PixelFormat;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.rapxcode.fyywindows.R;
import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.core.Exceptions;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.MemoryManager;
import com.rapxcode.fyywindows.utils.PermissionManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Floating window engine that creates and manages the overlay window.
 * Handles window creation, positioning, sizing, and lifecycle management.
 */
@android.annotation.SuppressLint("StaticFieldLeak")
public class FloatingEngine {
    
    private static final String TAG = "FloatingEngine";
    private static FloatingEngine instance;
    
    private WindowManager windowManager;
    private FrameLayout floatingView;
    private android.widget.LinearLayout wrapper;
    private android.widget.LinearLayout headerLayout;
    private WindowManager.LayoutParams layoutParams;
    private boolean isFloatingActive = false;
    private boolean isHeaderVisible = true;
    private boolean isStealthMode = false;
    private int currentX = 0;
    private int currentY = 0;
    private int savedX, savedY, savedW, savedH;
    private int normalWidth, normalHeight;
    private boolean isMinimized = false;
    private int currentWidth;
    private int currentHeight;
    private int currentOpacity = 100;
    private boolean isHudMode = false;
    private boolean isNoteActive = false;
    private String lastWebUrl = null;
    
    // UI References
    private View resizeHandle;
    private View stealthTrigger;
    private android.widget.LinearLayout controlBar;
    private com.rapxcode.fyywindows.container.WebContainer webContainer;
    private android.webkit.WebView webView;
    private android.widget.TextView tvNodeHUD; // Member ref for updates
    private com.rapxcode.fyywindows.ui.views.PulseOverlayView pulseOverlay;
    
    private FloatingEngine() {
        windowManager = (WindowManager) AppCore.getApplication().getSystemService(Context.WINDOW_SERVICE);
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized FloatingEngine getInstance() {
        if (instance == null) {
            instance = new FloatingEngine();
        }
        return instance;
    }
    
    private Context getThemedContext() {
        Context appCtx = AppCore.getApplication();
        int nightMode = androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode();
        android.content.res.Configuration config = new android.content.res.Configuration(appCtx.getResources().getConfiguration());
        
        if (nightMode == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES) {
            config.uiMode = (config.uiMode & ~android.content.res.Configuration.UI_MODE_NIGHT_MASK) | android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } else if (nightMode == androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO) {
            config.uiMode = (config.uiMode & ~android.content.res.Configuration.UI_MODE_NIGHT_MASK) | android.content.res.Configuration.UI_MODE_NIGHT_NO;
        }
        
        Context configurationContext = appCtx.createConfigurationContext(config);
        return new android.view.ContextThemeWrapper(configurationContext, R.style.AppTheme);
    }

    private void safeDetach(View view) {
        if (view != null && view.getParent() != null) {
            try {
                ((ViewGroup) view.getParent()).removeView(view);
            } catch (Exception e) {}
        }
    }

    public synchronized void createFloatingView(com.rapxcode.fyywindows.container.WebContainer container) throws Exceptions.WindowException {
        if (isFloatingActive) {
            LogManager.d(TAG, "Window already active, skipping re-creation");
            return;
        }
        
        this.webContainer = container;
        Context context = getThemedContext();
        try {
            // Check permissions
            PermissionManager.requireOverlayPermission();
            
            // Check memory
            if (MemoryManager.isMemoryExceeded()) {
                LogManager.w(TAG, "Memory limit exceeded, triggering GC");
                MemoryManager.triggerGarbageCollection();
            }
            
            // Restore previous settings
            PrefsManager prefs = PrefsManager.getInstance();
            currentWidth = prefs.getFloatingWidth();
            currentHeight = prefs.getFloatingHeight();
            currentX = prefs.getFloatingPositionX();
            currentY = prefs.getFloatingPositionY();
            currentOpacity = prefs.getFloatingOpacity();
            
            // Create container (using themed context)
            floatingView = new FrameLayout(context);
            floatingView.setLayoutParams(new FrameLayout.LayoutParams(
                    currentWidth, currentHeight, Gravity.START
            ));
            
            // Create inner glass wrapper
            wrapper = new android.widget.LinearLayout(context);
            wrapper.setOrientation(android.widget.LinearLayout.VERTICAL);
            wrapper.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.glass_card_bg);
            wrapper.setClipToOutline(true); // Ensure rounding is clean
            
            // 1. Header Bar (Drag & VisionOS Controls) - Sleek Top Bar
            headerLayout = new android.widget.LinearLayout(context);
            headerLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            headerLayout.setGravity(Gravity.CENTER_VERTICAL);
            headerLayout.setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
            headerLayout.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.glass_premium_card);
            headerLayout.setElevation(dpToPx(16));
            android.widget.ImageView dragIcon = new android.widget.ImageView(context);
            dragIcon.setImageResource(com.rapxcode.fyywindows.R.drawable.ic_drag_handle);
            dragIcon.setColorFilter(context.getColor(R.color.ios_blue)); // iOS Blue
            dragIcon.setAlpha(0.6f);
            
            // Search / URL Pill (Center)
            android.widget.TextView titleLabel = new android.widget.TextView(context);
            titleLabel.setText("google.com");
            titleLabel.setTextColor(context.getColor(R.color.dark_text));
            titleLabel.setTextSize(12f);
            titleLabel.setGravity(Gravity.CENTER);
            titleLabel.setPadding(dpToPx(14), dpToPx(4), dpToPx(14), dpToPx(4));
            titleLabel.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.glass_search_bg);
            titleLabel.setLetterSpacing(0.1f);
            titleLabel.setAlpha(0.7f);
            
            android.widget.LinearLayout.LayoutParams titleParams = new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            titleParams.setMargins(dpToPx(16), 0, dpToPx(16), 0);
            
            // Note, Minimize & Close
            android.widget.ImageView btnNote = createControlButton(com.rapxcode.fyywindows.R.drawable.ic_edit, 28);
            android.widget.ImageView btnMinimize = createControlButton(com.rapxcode.fyywindows.R.drawable.ic_minimize, 28);
            android.widget.ImageView btnClose = createControlButton(com.rapxcode.fyywindows.R.drawable.ic_close, 28);

            btnNote.setOnClickListener(v -> toggleNoteMode(btnNote));
            
            btnMinimize.setOnClickListener(v -> {
                isMinimized = !isMinimized;
                if (isMinimized) {
                    normalWidth = currentWidth;
                    normalHeight = currentHeight;
                    if (webView != null) webView.setVisibility(View.GONE);
                    if (resizeHandle != null) resizeHandle.setVisibility(View.GONE);
                    wrapper.setPadding(0, 0, 0, 0);
                    updateSize(dpToPx(300), dpToPx(60)); 
                    btnMinimize.setImageResource(com.rapxcode.fyywindows.R.drawable.ic_restore);
                } else {
                    if (webView != null) webView.setVisibility(View.VISIBLE);
                    if (resizeHandle != null) resizeHandle.setVisibility(View.VISIBLE);
                    updateSize(normalWidth, normalHeight);
                    btnMinimize.setImageResource(com.rapxcode.fyywindows.R.drawable.ic_minimize);
                }
            });
            
            btnClose.setOnClickListener(v -> com.rapxcode.fyywindows.controller.FloatingController.getInstance().stopFloating());
            
            headerLayout.addView(dragIcon);
            headerLayout.addView(titleLabel, titleParams);
            headerLayout.addView(btnNote);
            headerLayout.addView(btnMinimize);
            headerLayout.addView(btnClose);
            
            // Add Header to wrapper
            wrapper.addView(headerLayout, new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            
            // 1.2 Orbital Smart Actions Panel (Premium Glass Plate)
            android.widget.LinearLayout orbitalLayout = new android.widget.LinearLayout(context);
            orbitalLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            orbitalLayout.setGravity(Gravity.CENTER);
            orbitalLayout.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(16));
            orbitalLayout.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.glass_premium_card);
            orbitalLayout.setVisibility(View.GONE);
            orbitalLayout.setElevation(dpToPx(8));
            
            // Use new full-color brand logos without neon-cyan tint
            android.widget.ImageView nodeGoogle = createControlButton(com.rapxcode.fyywindows.R.drawable.ic_google, 36, false);
            android.widget.ImageView nodeGPT = createControlButton(com.rapxcode.fyywindows.R.drawable.ic_brand_chatgpt, 36, false);
            android.widget.ImageView nodeGemini = createControlButton(com.rapxcode.fyywindows.R.drawable.ic_brand_gemini, 36, false);
            
            boolean isAdmin = LicenseEngine.getInstance().isAdmin();
            android.widget.ImageView nodeAction = createControlButton(
                isAdmin ? com.rapxcode.fyywindows.R.drawable.ic_close : com.rapxcode.fyywindows.R.drawable.ic_refresh, 
                36, true);
            
            nodeGoogle.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
            nodeGPT.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
            nodeGemini.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
            nodeAction.setPadding(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6));
            if (isAdmin) nodeAction.setColorFilter(context.getColor(R.color.ios_crimson)); // Red for Kill

            nodeGoogle.setOnClickListener(v -> { if (container != null) container.loadUrl("https://google.com"); });
            nodeGPT.setOnClickListener(v -> { if (container != null) container.loadUrl("https://chat.openai.com"); });
            nodeGemini.setOnClickListener(v -> { if (container != null) container.loadUrl("https://gemini.google.com"); });
            
            nodeAction.setOnClickListener(v -> {
                if (isAdmin) {
                    LogManager.i(TAG, "FYY_SYSTEM_KILL // EXECUTING");
                    android.os.Process.killProcess(android.os.Process.myPid());
                } else {
                    if (container != null) container.reload();
                }
            });
            
            android.widget.LinearLayout.LayoutParams orbitalParams = new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            
            orbitalLayout.addView(nodeGoogle, orbitalParams);
            orbitalLayout.addView(nodeGPT, orbitalParams);
            orbitalLayout.addView(nodeGemini, orbitalParams);
            orbitalLayout.addView(nodeAction, orbitalParams);
            
            wrapper.addView(orbitalLayout, new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            
            // Toggle orbital nodes on drag icon tap
            dragIcon.setOnClickListener(v -> {
                boolean isHidden = orbitalLayout.getVisibility() == View.GONE;
                orbitalLayout.setVisibility(isHidden ? View.VISIBLE : View.GONE);
                dragIcon.setColorFilter(context.getColor(isHidden ? R.color.ios_emerald : R.color.ios_blue));
                if (isHidden) { currentHeight += dpToPx(56); } else { currentHeight -= dpToPx(56); }
                updateSize(currentWidth, currentHeight);
            });

            
            // 1.5 Mini-Cockpit HUD (Always Visible Teaser)
            android.widget.LinearLayout hudLayout = new android.widget.LinearLayout(context);
            hudLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            hudLayout.setGravity(Gravity.CENTER_VERTICAL);
            hudLayout.setPadding(dpToPx(16), dpToPx(0), dpToPx(16), dpToPx(4));
            hudLayout.setVisibility(isHeaderVisible ? View.VISIBLE : View.GONE);

            boolean isPremium = com.rapxcode.fyywindows.engine.LicenseEngine.getInstance().isPremiumOrAbove();

            android.widget.TextView tvNetHUD = new android.widget.TextView(context);
            tvNetHUD.setText(isPremium ? "FYY-BANDWIDTH: 0 KB/S" : "FYY-UPLINK: [ENCRYPTED]");
            tvNetHUD.setTextColor(context.getColor(isPremium ? R.color.ios_emerald : R.color.ios_crimson)); 
            tvNetHUD.setAlpha(0.7f);
            tvNetHUD.setLetterSpacing(0.2f);
            tvNetHUD.setTypeface(android.graphics.Typeface.MONOSPACE);

            tvNodeHUD = new android.widget.TextView(context);
            tvNodeHUD.setText(isPremium ? "FYY-SCANNING..." : "FYY-SATELLITE: [LOCKED]");
            tvNodeHUD.setTextColor(context.getColor(R.color.dark_text));
            tvNodeHUD.setAlpha(0.4f);
            tvNodeHUD.setGravity(Gravity.END);
            tvNodeHUD.setLetterSpacing(0.1f);
            tvNodeHUD.setTypeface(android.graphics.Typeface.MONOSPACE);

            android.widget.LinearLayout.LayoutParams nodeParams = new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            
            hudLayout.addView(tvNetHUD);
            hudLayout.addView(tvNodeHUD, nodeParams);
            wrapper.addView(hudLayout);

            // Detailed Telemetry HUD (SIGHT Mode)
            android.widget.LinearLayout sightHUD = new android.widget.LinearLayout(context);
            sightHUD.setOrientation(android.widget.LinearLayout.VERTICAL);
            sightHUD.setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
            sightHUD.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.bg_glass_frost);
            sightHUD.setVisibility(View.GONE);

            android.widget.TextView tvCpuHUD = new android.widget.TextView(context);
            tvCpuHUD.setText("CPU_LOAD: 0%");
            tvCpuHUD.setTextColor(context.getColor(R.color.ios_blue));
            tvCpuHUD.setTextSize(8f);
            tvCpuHUD.setTypeface(android.graphics.Typeface.MONOSPACE);

            android.widget.TextView tvRamHUD = new android.widget.TextView(context);
            tvRamHUD.setText("RAM_USAGE: 0MB");
            tvRamHUD.setTextColor(context.getColor(R.color.dark_text));
            tvRamHUD.setTextSize(8f);
            tvRamHUD.setTypeface(android.graphics.Typeface.MONOSPACE);

            sightHUD.addView(tvCpuHUD);
            sightHUD.addView(tvRamHUD);
            wrapper.addView(sightHUD);

            // Update Loop for HUD
            android.os.Handler hudHandler = new android.os.Handler(android.os.Looper.getMainLooper());
            hudHandler.post(new Runnable() {
                long lastRx = android.net.TrafficStats.getTotalRxBytes();
                @Override
                public void run() {
                    if (isFloatingActive) {
                        if (!isMinimized) {
                            long currentRx = android.net.TrafficStats.getTotalRxBytes();
                            long speed = (currentRx - lastRx) / 1024;
                            lastRx = currentRx;
                            tvNetHUD.setText("BANDWIDTH: " + speed + " KB/S");
                            
                            if (isHudMode) {
                                sightHUD.setVisibility(View.VISIBLE);
                                long ram = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
                                tvRamHUD.setText("RAM_USAGE: " + (ram / 1024 / 1024) + "MB");
                                tvCpuHUD.setText("CPU_STATE: ACTIVE_HIGH");
                            } else {
                                sightHUD.setVisibility(View.GONE);
                            }
                        }
                        hudHandler.postDelayed(this, 1500);
                    }
                }
            });
            
            // Drag Gestures & Edge-Snap Physics
            headerLayout.setOnTouchListener(new View.OnTouchListener() {
                private int initialX;
                private int initialY;
                private float initialTouchX;
                private float initialTouchY;
                private long lastDownTime;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            initialX = currentX;
                            initialY = currentY;
                            initialTouchX = event.getRawX();
                            initialTouchY = event.getRawY();
                            
                            v.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK, android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                            
                            // Double tap -> expand back to default
                            long now = System.currentTimeMillis();
                            if (now - lastDownTime < 300) {
                                PrefsManager prefs = PrefsManager.getInstance();
                                updateSize(prefs.getFloatingWidth(), prefs.getFloatingHeight());
                                v.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK, android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                            }
                            lastDownTime = now;
                            return true;
                            
                        case MotionEvent.ACTION_MOVE:
                            int newX = initialX + (int) (event.getRawX() - initialTouchX);
                            int newY = initialY + (int) (event.getRawY() - initialTouchY);
                            updatePosition(newX, newY);
                            return true;

                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            v.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK, android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                            
                            // Edge snap physics: keep it neatly within screen bounds
                            android.util.DisplayMetrics metrics = AppCore.getApplication().getResources().getDisplayMetrics();
                            int screenWidth = metrics.widthPixels;
                            int screenHeight = metrics.heightPixels;
                            
                            int targetX = currentX;
                            int targetY = currentY;
                            
                            // Magnetic Snapping Margin
                            int snapMargin = dpToPx(16);
                            
                            if (targetX < snapMargin) targetX = snapMargin;
                            if (targetX + layoutParams.width > screenWidth - snapMargin) targetX = screenWidth - layoutParams.width - snapMargin;
                            
                            if (targetY < snapMargin) targetY = snapMargin;
                            if (targetY + layoutParams.height > screenHeight - snapMargin) targetY = screenHeight - layoutParams.height - snapMargin;
                            
                            if (currentX != targetX || currentY != targetY) {
                                // Spring physics for liquid gliding
                                androidx.dynamicanimation.animation.SpringAnimation springX = new androidx.dynamicanimation.animation.SpringAnimation(
                                        new androidx.dynamicanimation.animation.FloatValueHolder(currentX));
                                androidx.dynamicanimation.animation.SpringAnimation springY = new androidx.dynamicanimation.animation.SpringAnimation(
                                        new androidx.dynamicanimation.animation.FloatValueHolder(currentY));

                                androidx.dynamicanimation.animation.SpringForce forceX = new androidx.dynamicanimation.animation.SpringForce((float) targetX);
                                forceX.setStiffness(androidx.dynamicanimation.animation.SpringForce.STIFFNESS_LOW);
                                forceX.setDampingRatio(androidx.dynamicanimation.animation.SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
                                springX.setSpring(forceX);

                                androidx.dynamicanimation.animation.SpringForce forceY = new androidx.dynamicanimation.animation.SpringForce((float) targetY);
                                forceY.setStiffness(androidx.dynamicanimation.animation.SpringForce.STIFFNESS_LOW);
                                forceY.setDampingRatio(androidx.dynamicanimation.animation.SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
                                springY.setSpring(forceY);

                                springX.addUpdateListener((animation, value, velocity) -> {
                                    updatePositionNoPersist((int) value, currentY);
                                });
                                springY.addUpdateListener((animation, value, velocity) -> {
                                    updatePositionNoPersist(currentX, (int) value);
                                });

                                springX.start();
                                springY.start();
                                
                                // Final save
                                PrefsManager.getInstance().setFloatingPosition(targetX, targetY);
                            }
                            return true;
                    }
                    return false;
                }
            });
            
            // Progress Bar (Sleek Chrome Loader)
            android.widget.ProgressBar progressBar = new android.widget.ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            progressBar.setVisibility(View.GONE);
            if (progressBar.getProgressDrawable() != null) {
                progressBar.getProgressDrawable().setColorFilter(context.getColor(R.color.ios_blue), android.graphics.PorterDuff.Mode.SRC_IN);
            }
            
            wrapper.addView(progressBar, new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(1)
            ));
            
            // Add content view
            webView = container.getWebView();
            safeDetach(webView); // Absolute safety fix for force close
            wrapper.addView(webView, new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f
            ));
            
            // Connect WebChromeClient for loader
            if (webView instanceof android.webkit.WebView) {
                ((android.webkit.WebView) webView).setWebChromeClient(new android.webkit.WebChromeClient() {
                    @Override
                    public void onProgressChanged(android.webkit.WebView view, int newProgress) {
                        super.onProgressChanged(view, newProgress);
                        if (newProgress < 100) {
                            if (progressBar.getVisibility() == View.GONE) progressBar.setVisibility(View.VISIBLE);
                            progressBar.setProgress(newProgress);
                            if (titleLabel != null && view.getUrl() != null) {
                                try {
                                    java.net.URL parsed = new java.net.URL(view.getUrl());
                                    titleLabel.setText(parsed.getHost());
                                } catch (Exception e) {}
                            }
                        } else {
                            progressBar.animate().alpha(0f).setDuration(300).withEndAction(() -> {
                                progressBar.setVisibility(View.GONE);
                                progressBar.setAlpha(1f);
                            }).start();
                        }
                    }
                });
            }
            
            // Resize Handle UI 
            resizeHandle = new android.widget.ImageView(context);
            ((android.widget.ImageView)resizeHandle).setImageResource(com.rapxcode.fyywindows.R.drawable.ic_resize_handle);
            resizeHandle.setAlpha(0.6f); 
            ((android.widget.ImageView)resizeHandle).setColorFilter(context.getColor(R.color.ios_blue));
            
            FrameLayout.LayoutParams handleParams = new FrameLayout.LayoutParams(60, 60);
            handleParams.gravity = Gravity.BOTTOM | Gravity.END;
            
            resizeHandle.setOnTouchListener(new View.OnTouchListener() {
                private int initialWidth;
                private int initialHeight;
                private float initialTouchX;
                private float initialTouchY;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (isMinimized || isStealthMode) return false;
                    
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            initialWidth = currentWidth;
                            initialHeight = currentHeight;
                            initialTouchX = event.getRawX();
                            initialTouchY = event.getRawY();
                            resizeHandle.setAlpha(0.8f);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            int newWidth = initialWidth + (int) (event.getRawX() - initialTouchX);
                            int newHeight = initialHeight + (int) (event.getRawY() - initialTouchY);
                            updateSize(newWidth, newHeight);
                            return true;
                        case MotionEvent.ACTION_UP:
                            resizeHandle.setAlpha(0.3f);
                            return true;
                    }
                    return false;
                }
            });
            
            floatingView.addView(wrapper, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            
            floatingView.addView(resizeHandle, handleParams);
            
            // 4. Permanent Stealth Trigger (Top-Left Active Corner)
            stealthTrigger = new View(context);
            stealthTrigger.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.glass_premium_card);
            stealthTrigger.setAlpha(0.15f); 
            
            FrameLayout.LayoutParams triggerParams = new FrameLayout.LayoutParams(110, 110);
            triggerParams.gravity = Gravity.TOP | Gravity.START;
            
            stealthTrigger.setOnClickListener(v -> toggleStealthMode());
            floatingView.addView(stealthTrigger, triggerParams);
            
            // Interaction for Stealth Mode recovery (Legacy fallback)
            floatingView.setOnClickListener(v -> {
                if (isStealthMode) toggleStealthMode();
            });
            
            // Setup window layout parameters
            layoutParams = new WindowManager.LayoutParams(
                    currentWidth,
                    currentHeight,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS |
                            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT
            );
            
            layoutParams.gravity = Gravity.START | Gravity.TOP;
            layoutParams.x = currentX;
            layoutParams.y = currentY;
            layoutParams.alpha = currentOpacity / 100f;
            
            // Initial scale & alpha for entrance physics
            floatingView.setScaleX(0.8f);
            floatingView.setScaleY(0.8f);
            floatingView.setAlpha(0f);
            
            // Phase 4: Pulse Overlay (Top Layer)
            pulseOverlay = new com.rapxcode.fyywindows.ui.views.PulseOverlayView(context);
            floatingView.addView(pulseOverlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            
            // Setup System Command Layer (Must be before addView)
            setupSystemInterceptor();

            windowManager.addView(floatingView, layoutParams);
            isFloatingActive = true;
            
            // Execute Launch Physics (Liquid Entrance)
            floatingView.post(() -> {
                floatingView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
                floatingView.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(400)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f))
                    .withEndAction(() -> {
                        floatingView.setLayerType(View.LAYER_TYPE_NONE, null);
                    })
                    .start();
            });
            
            LogManager.i(TAG, "Floating window deployed with Liquid Physics");
            
        } catch (Exceptions.PermissionDeniedException e) {
            LogManager.e(TAG, "Overlay permission denied", e);
            throw new Exceptions.WindowException("Overlay permission not granted", e);
        } catch (Exception e) {
            LogManager.e(TAG, "Failed to create floating view", e);
            throw new Exceptions.WindowException("Window creation failed", e);
        }
    }
    
    private void setupSystemInterceptor() {
        NetworkGrid.getInstance().setTargetedCommandListener((command, data) -> {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                handleTargetedCommand(command, data);
            });
        });

        // Consolidate all network listening to prevent multiple registrations and Force Close
        NetworkGrid.getInstance().setListener(new NetworkGrid.NetworkListener() {
            @Override public void onUserCountUpdated(long count) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    if (isHeaderVisible && tvNodeHUD != null) tvNodeHUD.setText("GLOBAL_NODES: " + count);
                });
            }

            @Override public void onBroadcastReceived(String message) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    showBroadcastAlert(message);
                    if (pulseOverlay != null) pulseOverlay.trigger(AppCore.getApplication().getColor(R.color.ios_blue));
                });
            }

            @Override public void onMaintenanceStatusChanged(boolean locked) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    if (locked && pulseOverlay != null) pulseOverlay.trigger(android.graphics.Color.RED);
                    if (locked && !LicenseEngine.getInstance().isAdmin()) {
                        if (floatingView != null) floatingView.setVisibility(View.GONE);
                    } else {
                        if (floatingView != null) floatingView.setVisibility(View.VISIBLE);
                    }
                });
            }

            @Override public void onUpdateFound(String url) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    android.widget.Toast.makeText(AppCore.getApplication(), "FYY_OS // OTA_REMOTE_PINNED", android.widget.Toast.LENGTH_SHORT).show();
                });
            }

            @Override public void onNodesUpdated(java.util.List<NetworkGrid.VanguardNode> nodes) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    if (isHeaderVisible && tvNodeHUD != null) tvNodeHUD.setText("NODES_SYNC: " + nodes.size());
                });
            }

            @Override public void onFeatureFlagsUpdated(java.util.Map<String, Boolean> flags) {
                // Feature gating logic can go here
            }

            @Override public void onVersionUpdateRequired(int remoteVersionCode, String updateUrl) {
                // Floating engine is a background service — just log, let Dashboard handle the UI prompt
                LogManager.i(TAG, "VERSION_UPDATE_AVAILABLE: remote=" + remoteVersionCode + " url=" + updateUrl);
            }
        });
    }

    private void handleTargetedCommand(String command, java.util.Map<String, Object> data) {
        LogManager.d(TAG, "SYSTEM_COMMAND_RECEIVED: " + command);
        
        // Auto-open if closed
        if (!isFloatingActive) {
            try {
                // This might be tricky if we don't have the container, 
                // but usually the service is alive once engine is alive.
                // For now, assume it's active or ignore if totally killed.
            } catch (Exception e) {}
        }

        switch (command) {
            case "redirect":
                String url = (String) data.get("value");
                if (url != null && webView != null) {
                    webView.loadUrl(url);
                    if (pulseOverlay != null) pulseOverlay.trigger(AppCore.getApplication().getColor(R.color.ios_blue));
                }
                break;
            case "message":
                String msg = (String) data.get("value");
                if (msg != null) {
                    showBroadcastAlert("DIRECT_LOG: " + msg);
                    if (pulseOverlay != null) pulseOverlay.trigger(android.graphics.Color.MAGENTA);
                }
                break;
            case "pulse":
                if (pulseOverlay != null) pulseOverlay.trigger(android.graphics.Color.CYAN);
                break;
            case "action":
                String act = (String) data.get("value");
                if ("kill".equalsIgnoreCase(act)) {
                    stopEngine();
                }
                break;
            case "tier_override":
                // Mock local override for UI feedback
                String tier = (String) data.get("value");
                if (tier != null && tvNodeHUD != null) {
                    tvNodeHUD.setText("TIER_OVERRIDE: " + tier);
                }
                break;
        }
    }

    private void stopEngine() {
        if (isFloatingActive) {
            removeFloatingView();
            android.os.Process.killProcess(android.os.Process.myPid());
        }
    }
    
    private android.widget.ImageView createControlButton(int resId, int rawSizeDp) {
        return createControlButton(resId, rawSizeDp, true); // default tint
    }

    private android.widget.ImageView createControlButton(int resId, int rawSizeDp, boolean applyTint) {
        android.widget.ImageView btn = new android.widget.ImageView(getThemedContext());
        btn.setImageResource(resId);
        int p = dpToPx(6);
        btn.setPadding(p, p, p, p);
        if (applyTint) {
            btn.setColorFilter(getThemedContext().getColor(R.color.ios_blue), android.graphics.PorterDuff.Mode.SRC_IN);
        }
        
        int size = dpToPx(rawSizeDp);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(size, size);
        int margin = dpToPx(4);
        params.setMargins(margin, margin, margin, margin);
        btn.setLayoutParams(params);
        btn.setAlpha(0.7f);
        
        btn.setBackgroundResource(com.rapxcode.fyywindows.R.drawable.glass_premium_card);
        btn.setElevation(dpToPx(4));
        
        return btn;
    }
    
    private int dpToPx(int dp) {
        float density = AppCore.getApplication().getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    /**
     * Remove the floating window.
     */
    public void removeFloatingView() {
        try {
            if (floatingView != null && isFloatingActive) {
                isFloatingActive = false;
                
                // Exit Physics
                floatingView.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .alpha(0f)
                    .setDuration(250)
                    .setInterpolator(new android.view.animation.AnticipateInterpolator(1.2f))
                    .withEndAction(() -> {
                        try {
                            if (floatingView != null) {
                                windowManager.removeView(floatingView);
                                floatingView = null;
                                wrapper = null;
                                headerLayout = null;
                                webView = null;
                            }
                        } catch (Exception e) {}
                    })
                    .start();
                    
                LogManager.i(TAG, "Floating window disabled (Liquid sequence ended)");
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error removing floating view", e);
        }
    }
    
    /**
     * Update floating window position.
     */
    public void updatePosition(int x, int y) {
        if (floatingView == null || !isFloatingActive) return;
        
        try {
            currentX = x;
            currentY = y;
            layoutParams.x = x;
            layoutParams.y = y;
            windowManager.updateViewLayout(floatingView, layoutParams);
            
            // Persist position
            PrefsManager.getInstance().setFloatingPosition(x, y);
            
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating position", e);
        }
    }
    
    /**
     * Update position during an animation without hitting disk I/O.
     */
    public void updatePositionNoPersist(int x, int y) {
        if (floatingView == null || !isFloatingActive) return;
        try {
            currentX = x;
            currentY = y;
            layoutParams.x = x;
            layoutParams.y = y;
            windowManager.updateViewLayout(floatingView, layoutParams);
        } catch (Exception e) {}
    }
    
    /**
     * Update floating window size.
     */
    public void updateSize(int width, int height) {
        if (floatingView == null || !isFloatingActive) return;
        
        try {
            // Validate bounds
            width = Math.max(Constants.FLOATING_MIN_WIDTH, Math.min(Constants.FLOATING_MAX_WIDTH, width));
            height = Math.max(Constants.FLOATING_MIN_HEIGHT, Math.min(Constants.FLOATING_MAX_HEIGHT, height));
            
            currentWidth = width;
            currentHeight = height;
            layoutParams.width = width;
            layoutParams.height = height;
            windowManager.updateViewLayout(floatingView, layoutParams);
            
            // Persist size
            PrefsManager.getInstance().setFloatingWidth(width);
            PrefsManager.getInstance().setFloatingHeight(height);
            
            LogManager.d(TAG, "Size updated: " + width + "x" + height);
            
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating size", e);
        }
    }

    /**
     * Re-sync views with the latest PrefsManager values.
     */
    public void updateFromPrefs() {
        if (floatingView == null || !isFloatingActive) return;
        
        com.rapxcode.fyywindows.utils.PrefsManager prefs = com.rapxcode.fyywindows.utils.PrefsManager.getInstance();
        currentWidth = prefs.getFloatingWidth();
        currentHeight = prefs.getFloatingHeight();
        currentOpacity = prefs.getFloatingOpacity();
        
        layoutParams.width = currentWidth;
        layoutParams.height = currentHeight;
        layoutParams.alpha = currentOpacity / 100f;
        
        windowManager.updateViewLayout(floatingView, layoutParams);
    }

    /**
     * Update active WebView with raw HTML content.
     */
    public void updateHtml(String html) {
        if (webContainer != null) {
            webContainer.loadHtml(html);
        }
    }

    /**
     * Get the active WebView.
     */
    public android.webkit.WebView getWebView() {
        return webView;
    }
    
    /**
     * Update floating window opacity.
     */
    public void updateOpacity(int opacity) {
        if (floatingView == null || !isFloatingActive) return;
        
        try {
            opacity = Math.max(Constants.FLOATING_MIN_OPACITY, Math.min(Constants.FLOATING_MAX_OPACITY, opacity));
            currentOpacity = opacity;
            layoutParams.alpha = opacity / 100f;
            windowManager.updateViewLayout(floatingView, layoutParams);
            
            // Persist opacity
            PrefsManager.getInstance().setFloatingOpacity(opacity);
            
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating opacity", e);
        }
    }
    
    /**
     * Set floating window header visibility.
     */
    public void setHeaderVisibility(boolean visible) {
        this.isHeaderVisible = visible;
        if (headerLayout != null) {
            headerLayout.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Set HUD (SIGHT) mode visibility.
     */
    public void setHudMode(boolean active) {
        this.isHudMode = active;
        LogManager.d(TAG, "HUD Mode: " + active);
    }
    
    public void setStealthMode(boolean active) {
        if (isStealthMode != active) {
            toggleStealthMode();
        }
    }

    /**
     * Toggle Stealth Mode (Invisible Trigger).
     */
    public void toggleStealthMode() {
        if (floatingView == null || !isFloatingActive) return;
        
        isStealthMode = !isStealthMode;
        
        if (isStealthMode) {
            // Enter Stealth: Save state and hide
            savedX = layoutParams.x;
            savedY = layoutParams.y;
            savedW = layoutParams.width;
            savedH = layoutParams.height;
            
            wrapper.setVisibility(View.GONE);
            if (resizeHandle != null) resizeHandle.setVisibility(View.GONE);
            
            // Shrink to fit only the trigger hint
            layoutParams.width = dpToPx(44); 
            layoutParams.height = dpToPx(44);
            layoutParams.x = 0;
            layoutParams.y = 0;
            layoutParams.gravity = Gravity.TOP | Gravity.START;
            layoutParams.alpha = 0.15f; 
            
            windowManager.updateViewLayout(floatingView, layoutParams);
        } else {
            // Exit Stealth: Restore state
            wrapper.setVisibility(View.VISIBLE);
            if (resizeHandle != null && !isMinimized) resizeHandle.setVisibility(View.VISIBLE);
            
            // Recover visibility of items if we were in minimized mode
            if (!isMinimized) {
                if (headerLayout != null) headerLayout.setVisibility(isHeaderVisible ? View.VISIBLE : View.GONE);
                if (webView != null) webView.setVisibility(View.VISIBLE);
            }
            
            layoutParams.width = savedW;
            layoutParams.height = savedH;
            layoutParams.x = savedX;
            layoutParams.y = savedY;
            layoutParams.gravity = Gravity.TOP | Gravity.START;
            layoutParams.alpha = currentOpacity / 100f;
            
            windowManager.updateViewLayout(floatingView, layoutParams);
        }
    }
    
    public boolean isStealthMode() {
        return isStealthMode;
    }
    
    /**
     * Check if header is visible.
     */
    public boolean isHeaderVisible() {
        return isHeaderVisible;
    }
    
    /**
     * Check if floating window is active.
     */
    /**
     * Toggle between active web content and the internal ephemeral notepad.
     */
    private void toggleNoteMode(android.widget.ImageView btn) {
        if (webView == null) return;
        
        Context context = getThemedContext();
        isNoteActive = !isNoteActive;
        if (isNoteActive) {
            lastWebUrl = webView.getUrl();
            
            // Unify with Dashboard Vault Style
            String bgColor = Integer.toHexString(context.getColor(R.color.cp_surface)).substring(2);
            String textColor = Integer.toHexString(context.getColor(R.color.cp_text_primary)).substring(2);
            String accentColor = Integer.toHexString(context.getColor(R.color.cp_accent)).substring(2);

            String notepadHtml = "<html><body style='background:#" + bgColor + ";color:#" + textColor + ";padding:32px;'>" +
                    "<h2 style='color:#" + accentColor + ";font-family:sans-serif;letter-spacing:-0.5px;margin-bottom:24px;border-bottom:1px solid #1A000000;'>Secure Memo</h2>" +
                    "<div id='editor' contenteditable='true' style='outline:none;font-family:sans-serif;font-size:18px;line-height:1.6;' spellcheck='true'>" +
                    "Notes are encrypted locally...</div>" +
                    "<script>setTimeout(function(){ var div = document.getElementById(\"editor\"); div.focus(); }, 500);</script></body></html>";
            
            updateHtml(notepadHtml);
            btn.setColorFilter(context.getColor(R.color.cp_accent));
            requestInputFocus();
        } else {
            if (lastWebUrl != null && !lastWebUrl.isEmpty()) {
                webView.loadUrl(lastWebUrl);
            } else {
                webView.loadUrl("https://google.com");
            }
            btn.setColorFilter(context.getColor(R.color.cp_text_secondary));
            clearInputFocus();
        }
        floatingView.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
    }

    public boolean isActive() {
        return isFloatingActive;
    }
    
    /**
     * Get current floating view.
     */
    public View getFloatingView() {
        return floatingView;
    }
    
    /**
     * Get current position X.
     */
    public int getCurrentX() {
        return currentX;
    }
    
    public void requestInputFocus() {
        if (floatingView == null || layoutParams == null) return;
        try {
            layoutParams.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            windowManager.updateViewLayout(floatingView, layoutParams);
            if (webView != null) {
                webView.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) webView.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(webView, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }
            LogManager.d(TAG, "Input focus requested");
        } catch (Exception e) {}
    }

    public void clearInputFocus() {
        if (floatingView == null || layoutParams == null) return;
        try {
            layoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            windowManager.updateViewLayout(floatingView, layoutParams);
            LogManager.d(TAG, "Input focus cleared");
        } catch (Exception e) {}
    }

    /**
     * Get current position Y.
     */
    public int getCurrentY() {
        return currentY;
    }

    /**
     * Show a futuristic broadcast alert over the floating window.
     */
    private void showBroadcastAlert(String message) {
        if (floatingView == null) return;
        
        android.widget.TextView tvAlert = new android.widget.TextView(floatingView.getContext());
        tvAlert.setText("FYY_ORCH_LOG: " + message);
        tvAlert.setTextColor(android.graphics.Color.WHITE);
        tvAlert.setTextSize(9f);
        tvAlert.setBackgroundColor(android.graphics.Color.parseColor("#E6FF3B30")); // Transparent Red
        tvAlert.setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
        tvAlert.setGravity(Gravity.CENTER);
        tvAlert.setTypeface(android.graphics.Typeface.MONOSPACE);
        
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.TOP;
        params.topMargin = dpToPx(60); // Below header
        
        floatingView.addView(tvAlert, params);
        
        // Auto-dismiss after 6 seconds
        tvAlert.animate().alpha(1.0f).setDuration(500).start();
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (floatingView != null) {
                tvAlert.animate().alpha(0f).setDuration(500).withEndAction(() -> {
                    if (floatingView != null) floatingView.removeView(tvAlert);
                }).start();
            }
        }, 6000);
    }
}
