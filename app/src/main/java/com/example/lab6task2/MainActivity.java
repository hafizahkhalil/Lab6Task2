package com.example.lab6task2;

import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    // Step 2: Constants
    private static final float SHAKE_THRESHOLD = 2.7f;
    private static final int SHAKE_COOLDOWN = 800; // milliseconds

    // Variables
    private long lastShakeTime = 0;
    private int shakeCount = 0;

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView shakeCounterLabel;
    private RelativeLayout shakeRootLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        shakeCounterLabel = findViewById(R.id.shakeCounterLabel);
        shakeRootLayout = findViewById(R.id.shakeRootLayout);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    // Step 3: Shake Logic
    @Override
    public void onSensorChanged(SensorEvent event) {

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Normalize to Earth's gravity
        float gX = x / 9.81f;
        float gY = y / 9.81f;
        float gZ = z / 9.81f;

        // Calculate gForce
        float gForce = (float) Math.sqrt(
                gX * gX +
                        gY * gY +
                        gZ * gZ
        );

        if (gForce > SHAKE_THRESHOLD) {

            long currentTime = System.currentTimeMillis();

            // Cooldown check
            if (currentTime - lastShakeTime > SHAKE_COOLDOWN) {

                lastShakeTime = currentTime;

                // Step 4: UI Actions
                shakeCount++;
                shakeCounterLabel.setText("Shake Count: " + shakeCount);

                changeBackgroundColor();

                Toast.makeText(this, "Shake detected!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void changeBackgroundColor() {
        Random random = new Random();
        int color = Color.rgb(
                random.nextInt(256),
                random.nextInt(256),
                random.nextInt(256)
        );
        shakeRootLayout.setBackgroundColor(color);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed
    }

    // Step 5: Lifecycle
    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
        );
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}
