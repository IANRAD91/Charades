package com.charadesnight.app;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;
import java.util.Locale;

public class MainActivity extends BridgeActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor tiltSensor;
    private String tiltSource = "none";
    private long lastPush = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(OrientPlugin.class);
        super.onCreate(savedInstanceState);
        // Keep the screen awake for the whole game.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        goFullscreen();

        // Read the phone's gravity sensor directly and hand it to the game,
        // so forehead tilt doesn't depend on the WebView passing motion events through.
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            tiltSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
            tiltSource = "gravity";
            if (tiltSensor == null) {
                tiltSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                tiltSource = "accelerometer";
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null && tiltSensor != null) {
            sensorManager.registerListener(this, tiltSensor, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    public void onPause() {
        if (sensorManager != null) sensorManager.unregisterListener(this);
        super.onPause();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        long now = SystemClock.uptimeMillis();
        if (now - lastPush < 16) return; // about 60 readings a second is plenty
        lastPush = now;
        if (getBridge() == null) return;
        WebView webView = getBridge().getWebView();
        if (webView == null) return;
        String js = String.format(Locale.US,
            "window.__nativeTilt&&window.__nativeTilt(%.3f,%.3f,%.3f,'%s')",
            event.values[0], event.values[1], event.values[2], tiltSource);
        webView.evaluateJavascript(js, null);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) goFullscreen();
    }

    // Hide the status and navigation bars; a swipe from the edge shows them briefly.
    private void goFullscreen() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }
}
