package com.rapxcode.fyywindows.ui;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.rapxcode.fyywindows.R;
import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.utils.PrefsManager;

public class SplashActivity extends AppCompatActivity {

    private View progressBar;
    private TextView tvLog;
    private final String[] bootLogs = {
        "Initializing core...",
        "Establishing secure link",
        "Synchronizing workspace",
        "System access authorized",
        "Kernel verified",
        "System Ready"
    };
    private int logIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progressBar = findViewById(R.id.view_progress_bar);
        tvLog = findViewById(R.id.tv_splash_log);
        View cardLogo = findViewById(R.id.card_splash_logo);

        if (cardLogo != null) {
            cardLogo.setAlpha(0f);
            cardLogo.setScaleX(0.8f);
            cardLogo.setScaleY(0.8f);
            cardLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
        }

        startBootSequence();
    }

    private void startBootSequence() {
        // 1. Progress Bar Animation (GPU Accelerated ScaleX)
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(3000);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.addUpdateListener(animation -> {
            float val = (float) animation.getAnimatedValue();
            if (progressBar != null) progressBar.setScaleX(val);
        });

        // Add elegant text updates
        final Handler handler = new Handler(Looper.getMainLooper());
        final int interval = 3000 / bootLogs.length;
        for (int i = 0; i < bootLogs.length; i++) {
            final int index = i;
            handler.postDelayed(() -> {
                if (tvLog != null) {
                    tvLog.setText(bootLogs[index]);
                    // Subtly fade the text
                    tvLog.setAlpha(0.5f);
                    tvLog.animate().alpha(1f).setDuration(300).start();
                }
            }, i * interval);
        }

        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                finalizeBoot();
            }
        });
        
        anim.start();
    }

    private void finalizeBoot() {
        // Check onboarding first — show once on fresh install
        boolean onboardingShown = getSharedPreferences("FyyOnboarding", MODE_PRIVATE)
            .getBoolean("onboarding_shown", false);

        if (!onboardingShown) {
            startActivity(new Intent(this, OnboardingActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
            return;
        }

        // Normal routing: FREE → Login, else → Dashboard
        String license = PrefsManager.getInstance().getLicenseLevel();
        Intent intent = Constants.LICENSE_FREE.equals(license)
            ? new Intent(this, LoginActivity.class)
            : new Intent(this, DashboardActivity.class);

        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
