package com.rapxcode.fyywindows.ui.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * PulseOverlayView - Renders an expanding "Neural Ripple" for global Admin commands.
 */
public class PulseOverlayView extends View {

    private Paint pulsePaint;
    private float pulseRadius = 0f;
    private int pulseAlpha = 0;
    private ValueAnimator animator;

    public PulseOverlayView(Context context) {
        super(context);
        init();
    }

    public PulseOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pulsePaint.setStyle(Paint.Style.STROKE);
        pulsePaint.setStrokeWidth(4f);
        pulsePaint.setColor(Color.parseColor("#00F2FF"));
        setVisibility(GONE);
    }

    public void trigger(int color) {
        if (getWidth() <= 0 || getHeight() <= 0) return; // Prevent crash/NaN if triggered before layout
        
        if (animator != null && animator.isRunning()) animator.cancel();
        
        pulsePaint.setColor(color);
        setVisibility(VISIBLE);
        
        float maxRadius = (float) Math.hypot(getWidth(), getHeight());
        animator = ValueAnimator.ofFloat(0, maxRadius);
        animator.setDuration(1200);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            pulseRadius = (float) animation.getAnimatedValue();
            pulseAlpha = (int) (255 * (1 - (pulseRadius / maxRadius)));
            invalidate();
        });
        
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                setVisibility(GONE);
            }
        });
        
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        pulsePaint.setAlpha(pulseAlpha);
        canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, pulseRadius, pulsePaint);
        // Draw a second ring
        if (pulseRadius > 100) {
            pulsePaint.setAlpha(pulseAlpha / 2);
            canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, pulseRadius - 100, pulsePaint);
        }
    }
}
