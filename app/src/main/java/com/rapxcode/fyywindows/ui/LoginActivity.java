package com.rapxcode.fyywindows.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.rapxcode.fyywindows.R;
import com.rapxcode.fyywindows.engine.LicenseEngine;
import com.rapxcode.fyywindows.utils.LogManager;

import java.util.concurrent.Executor;

/**
 * Quantum V7 Neural Login.
 * Integrated Bio-Neural Authentication and cinematic transitions.
 */
public class LoginActivity extends BaseActivity {

    private EditText licenseKeyInput;
    private com.google.android.material.card.MaterialCardView loginFreeButton;
    private com.google.android.material.card.MaterialCardView loginPremiumButton;
    private LicenseEngine licenseEngine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        licenseEngine = LicenseEngine.getInstance();
        initializeViews();
    }

    private void initializeViews() {
        licenseKeyInput = findViewById(R.id.license_key_input);
        loginFreeButton = findViewById(R.id.btn_login_free);
        loginPremiumButton = findViewById(R.id.btn_login_premium);

        loginPremiumButton.setOnClickListener(v -> attemptPremiumLogin());
        loginFreeButton.setOnClickListener(v -> initiateFreeEntry());
    }

    private void attemptPremiumLogin() {
        String key = licenseKeyInput.getText().toString().trim();
        try {
            if (licenseEngine.validateLicense(key)) {
                if (licenseEngine.isAdmin()) {
                    showToast("Administrator access granted");
                } else {
                    showToast("Succesfully logged in");
                }
                transitionToDashboard();
            }
        } catch (Exception e) {
            showToast("Invalid activation key");
            LogManager.e("Login", "License error", e);
        }
    }

    private void initiateFreeEntry() {
        licenseEngine.resetToFree();
        showToast("Entering trial mode");
        transitionToDashboard();
    }

    private void transitionToDashboard() {
        showToast("Synchronizing system...");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 800);
    }

    protected void showToast(String msg) {
        super.showToast(msg);
    }
}
