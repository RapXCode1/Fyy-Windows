package com.rapxcode.fyywindows.engine;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.core.Exceptions;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Trigger engine for shake detection and activation.
 * Uses accelerometer sensor to detect shake events.
 */
public class TriggerEngine implements SensorEventListener {
    
    private static final String TAG = "TriggerEngine";
    private static TriggerEngine instance;
    
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private OnShakeListener shakeListener;
    private float lastX = 0, lastY = 0, lastZ = 0;
    private long lastShakeTime = 0;
    private int shakeThreshold = Constants.SHAKE_THRESHOLD;
    private boolean isListening = false;
    
    /**
     * Interface for shake detection callback.
     */
    public interface OnShakeListener {
        void onShake();
    }
    
    private TriggerEngine() {
        sensorManager = (SensorManager) AppCore.getApplication().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized TriggerEngine getInstance() {
        if (instance == null) {
            instance = new TriggerEngine();
        }
        return instance;
    }
    
    /**
     * Start shake detection.
     */
    public void startShakeDetection(OnShakeListener listener) throws Exceptions.SensorException {
        if (accelerometer == null) {
            LogManager.e(TAG, "Accelerometer sensor not available");
            throw new Exceptions.SensorException("Accelerometer not available");
        }
        
        this.shakeListener = listener;
        this.shakeThreshold = PrefsManager.getInstance().getShakeSensitivity();
        
        boolean registered = sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        if (!registered) {
            LogManager.e(TAG, "Failed to register sensor listener");
            throw new Exceptions.SensorException("Failed to register sensor listener");
        }
        
        isListening = true;
        LogManager.i(TAG, "Shake detection started (sensitivity: " + shakeThreshold + ")");
    }
    
    /**
     * Stop shake detection.
     */
    public void stopShakeDetection() {
        if (isListening && sensorManager != null) {
            sensorManager.unregisterListener(this);
            isListening = false;
            LogManager.i(TAG, "Shake detection stopped");
        }
    }
    
    /**
     * Set shake sensitivity (0-100).
     */
    public void setShakeSensitivity(int sensitivity) {
        this.shakeThreshold = Math.max(0, Math.min(100, sensitivity));
        PrefsManager.getInstance().setShakeSensitivity(this.shakeThreshold);
        LogManager.d(TAG, "Shake sensitivity updated: " + this.shakeThreshold);
    }
    
    /**
     * Check if sensor is available.
     */
    public static boolean isSensorAvailable() {
        return getInstance().accelerometer != null;
    }
    
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }
        
        // Get acceleration values
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        
        // Calculate acceleration magnitude
        float acceleration = (float) Math.sqrt(x * x + y * y + z * z);
        
        // Detect shake (threshold based)
        if (acceleration > shakeThreshold) {
            long currentTime = System.currentTimeMillis();
            
            // Apply cooldown to prevent spam
            if (currentTime - lastShakeTime > Constants.SHAKE_COOLDOWN_MS) {
                lastShakeTime = currentTime;
                
                LogManager.d(TAG, "Shake detected!");
                if (shakeListener != null) {
                    shakeListener.onShake();
                }
            }
        }
        
        lastX = x;
        lastY = y;
        lastZ = z;
    }
    
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }
}
