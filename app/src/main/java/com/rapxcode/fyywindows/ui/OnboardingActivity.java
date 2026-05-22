package com.rapxcode.fyywindows.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.rapxcode.fyywindows.R;

/**
 * OnboardingActivity — Shown once on first launch.
 * Guides new users through FyyWindows features in 3 slides.
 */
public class OnboardingActivity extends AppCompatActivity {

    private static final String PREFS_ONBOARD = "FyyOnboarding";
    private static final String KEY_SHOWN = "onboarding_shown";

    private ViewPager2 pager;
    private MaterialButton btnNext, btnSkip;
    private LinearLayout dotsContainer;

    private final int[] icons = {
        R.drawable.ic_engine_core,
        R.drawable.ic_desktop,
        R.drawable.ic_settings
    };

    private final String[] titles = {
        "Selamat Datang di FyyWindows",
        "Floating Browser Powerful",
        "Kontrol Penuh di Tangan Kamu"
    };

    private final String[] subtitles = {
        "Aplikasi floating window engine pertama yang bisa kamu kendalikan sepenuhnya. Buka browser mengambang di atas aplikasi lain kapan saja.",
        "Akses Google, ChatGPT, Gemini, dan website favoritmu dalam satu window mengambang yang bisa dipindah, diubah ukuran, dan dikustomisasi.",
        "Atur ukuran, transparansi, URL default, dan fitur canggih lainnya. Mode Admin tersedia untuk pengelola sistem dengan kontrol penuh."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if already shown
        SharedPreferences prefs = getSharedPreferences(PREFS_ONBOARD, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_SHOWN, false)) {
            goToMain();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        pager = findViewById(R.id.onboard_pager);
        btnNext = findViewById(R.id.btn_onboard_next);
        btnSkip = findViewById(R.id.btn_onboard_skip);
        dotsContainer = findViewById(R.id.onboard_dots);

        pager.setAdapter(new OnboardAdapter());
        setupDots(0);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setupDots(position);
                if (position == titles.length - 1) {
                    btnNext.setText("Mulai Sekarang ✓");
                } else {
                    btnNext.setText("Lanjut →");
                }
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = pager.getCurrentItem();
            if (current < titles.length - 1) {
                pager.setCurrentItem(current + 1, true);
            } else {
                finishOnboarding();
            }
        });

        btnSkip.setOnClickListener(v -> finishOnboarding());
    }

    private void setupDots(int selected) {
        dotsContainer.removeAllViews();
        for (int i = 0; i < titles.length; i++) {
            View dot = new View(this);
            int size = (int) (getResources().getDisplayMetrics().density * (i == selected ? 10 : 7));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(6, 0, 6, 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(i == selected ? R.drawable.pin_dot_filled_bg : R.drawable.pin_dot_empty_bg);
            dotsContainer.addView(dot);
        }
    }

    private void finishOnboarding() {
        getSharedPreferences(PREFS_ONBOARD, MODE_PRIVATE).edit()
            .putBoolean(KEY_SHOWN, true).apply();
        goToMain();
    }

    private void goToMain() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    // ==================== ViewPager2 Adapter ====================

    private class OnboardAdapter extends RecyclerView.Adapter<OnboardAdapter.SlideVH> {

        @NonNull
        @Override
        public SlideVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding_slide, parent, false);
            return new SlideVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull SlideVH holder, int position) {
            holder.icon.setImageResource(icons[position]);
            holder.title.setText(titles[position]);
            holder.subtitle.setText(subtitles[position]);

            // Fade-in animation
            holder.itemView.setAlpha(0f);
            holder.itemView.animate().alpha(1f).setDuration(400).start();
        }

        @Override
        public int getItemCount() { return titles.length; }

        class SlideVH extends RecyclerView.ViewHolder {
            ImageView icon;
            TextView title, subtitle;

            SlideVH(View v) {
                super(v);
                icon = v.findViewById(R.id.onboard_icon);
                title = v.findViewById(R.id.onboard_title);
                subtitle = v.findViewById(R.id.onboard_subtitle);
            }
        }
    }
}
