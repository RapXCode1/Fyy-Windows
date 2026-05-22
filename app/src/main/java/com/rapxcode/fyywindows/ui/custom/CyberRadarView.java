package com.rapxcode.fyywindows.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class CyberRadarView extends View {

    private Paint radarPaint;
    private Paint gridPaint;
    private Matrix matrix;
    private float sweepAngle = 0f;
    private ValueAnimator animator;
    private boolean isScanning = false;
    
    // Core colors for Sentinel Radar
    private final int CORE_COLOR = Color.parseColor("#00FFFF"); // Nebula Cyan
    private final int TAIL_COLOR = Color.parseColor("#00000000"); // Transparent

    public CyberRadarView(Context context) {
        super(context);
        init();
    }

    public CyberRadarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CyberRadarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        radarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setColor(Color.parseColor("#3300FFFF")); // Light cyan grid
        gridPaint.setStrokeWidth(2f);
        
        matrix = new Matrix();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float cx = w / 2f;
        float cy = h / 2f;
        
        // Gradient from Transparent -> Glow -> Transparent
        int[] colors = {TAIL_COLOR, TAIL_COLOR, CORE_COLOR, TAIL_COLOR};
        float[] positions = {0f, 0.5f, 0.95f, 1f};
        
        SweepGradient gradient = new SweepGradient(cx, cy, colors, positions);
        radarPaint.setShader(gradient);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) - 4f;

        // Draw 3 concentric grid circles
        canvas.drawCircle(cx, cy, radius, gridPaint);
        canvas.drawCircle(cx, cy, radius * 0.66f, gridPaint);
        canvas.drawCircle(cx, cy, radius * 0.33f, gridPaint);
        
        // Draw crosshairs
        canvas.drawLine(cx, 0, cx, getHeight(), gridPaint);
        canvas.drawLine(0, cy, getWidth(), cy, gridPaint);

        // Rotate and draw the radar beam
        if (isScanning) {
            matrix.setRotate(sweepAngle, cx, cy);
            radarPaint.getShader().setLocalMatrix(matrix);
            canvas.drawCircle(cx, cy, radius, radarPaint);
        }
    }

    public void startScan() {
        if (animator != null && animator.isRunning()) return;
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        isScanning = true;
        animator = ValueAnimator.ofFloat(0f, 360f);
        animator.setDuration(2500); // 2.5 seconds per sweep
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(animation -> {
            sweepAngle = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public void stopScan() {
        isScanning = false;
        setLayerType(View.LAYER_TYPE_NONE, null);
        if (animator != null) {
            animator.cancel();
        }
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopScan();
    }
}
