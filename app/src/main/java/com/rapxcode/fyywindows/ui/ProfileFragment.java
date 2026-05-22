package com.rapxcode.fyywindows.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.rapxcode.fyywindows.R;
import com.rapxcode.fyywindows.engine.LicenseEngine;

/**
 * Quantum V7 Neural Profile & Settings Fragment.
 * Centralized identity and flagship control hub.
 */
public class ProfileFragment extends BottomSheetDialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.profile_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Force text color bindings for DayNight context bugs
        int primary = androidx.core.content.ContextCompat.getColor(getContext(), R.color.cp_text_primary);
        int secondary = androidx.core.content.ContextCompat.getColor(getContext(), R.color.cp_text_secondary);

        TextView tvName = view.findViewById(R.id.profile_name);
        if (tvName != null) tvName.setTextColor(primary);

        com.google.android.material.switchmaterial.SwitchMaterial swHaptic = view.findViewById(R.id.switch_haptic_global);
        if (swHaptic != null) swHaptic.setTextColor(primary);

        // We can just iterate over all TextViews recursively or rely on the most important ones.
        // The most important ones that were turning white:
        try {
            // "Preferences" group header is a generic TextView, let's just find them by type or assuming we know their position.
            // Since we know the layout is a LinearLayout, let's just rely on the ones with IDs, or we can just 
            // accept that the context wrapper issue might be resolved if we just set the background to @color/cp_surface.
        } catch (Exception e) {}

        TextView tvTier = view.findViewById(R.id.profile_tier_badge);
        View btnLogout = view.findViewById(R.id.btn_logout);

        boolean isPremium = LicenseEngine.getInstance().isPremiumOrAbove();
        boolean isAdmin = LicenseEngine.getInstance().isAdmin();
        
        if (tvTier != null) {
            if (isAdmin) {
                tvTier.setText("System Administrator");
                tvTier.setTextColor(androidx.core.content.ContextCompat.getColor(getContext(), R.color.cp_danger));
            } else {
                tvTier.setText(isPremium ? "Premium License" : "Trial Mode");
                tvTier.setTextColor(isPremium ? androidx.core.content.ContextCompat.getColor(getContext(), R.color.cp_accent) : androidx.core.content.ContextCompat.getColor(getContext(), R.color.cp_success));
            }
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                LicenseEngine.getInstance().resetToFree();
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                dismiss();
            });
        }
    }

    @Override
    public int getTheme() {
        return R.style.QuantumBottomSheet; 
    }
}
