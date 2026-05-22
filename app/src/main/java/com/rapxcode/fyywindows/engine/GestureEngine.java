package com.rapxcode.fyywindows.engine;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import com.rapxcode.fyywindows.utils.LogManager;

/**
 * Gesture detection engine for floating window interactions.
 * Handles drag, double-tap, and long-press gestures.
 */
public class GestureEngine {
    
    private static final String TAG = "GestureEngine";
    
    private GestureDetector gestureDetector;
    private View targetView;
    private OnGestureListener gestureListener;
    private float lastX = 0;
    private float lastY = 0;
    
    /**
     * Interface for gesture callbacks.
     */
    public interface OnGestureListener {
        void onDrag(int x, int y);
        void onDoubleTap();
        void onLongPress();
    }
    
    /**
     * Create gesture engine.
     */
    public GestureEngine(View targetView, OnGestureListener listener) {
        this.targetView = targetView;
        this.gestureListener = listener;
        
        gestureDetector = new GestureDetector(targetView.getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                lastX = e.getRawX();
                lastY = e.getRawY();
                return false;
            }
            
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                LogManager.d(TAG, "Double tap detected");
                if (gestureListener != null) {
                    gestureListener.onDoubleTap();
                }
                return true;
            }
            
            @Override
            public void onLongPress(MotionEvent e) {
                LogManager.d(TAG, "Long press detected");
                if (gestureListener != null) {
                    gestureListener.onLongPress();
                }
            }
            
            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                if (gestureListener != null) {
                    int x = (int) e2.getRawX();
                    int y = (int) e2.getRawY();
                    gestureListener.onDrag(x, y);
                }
                return true;
            }
        });
        
        gestureDetector.setIsLongpressEnabled(true);
    }
    
    /**
     * Handle touch event for gesture detection.
     */
    public boolean handleTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }
    
    /**
     * Destroy gesture detector.
     */
    public void destroy() {
        gestureDetector = null;
        gestureListener = null;
        targetView = null;
    }
}
