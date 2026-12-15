package com.example.stopwatchapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvTimer;
    private Button btnStart, btnStop, btnLap, btnReset;
    private ListView lvLaps;

    private Handler handler;
    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private long timeSwapBuff = 0L;
    private long updateTime = 0L;
    private boolean isRunning = false;

    private ArrayList<String> lapList;
    private ArrayAdapter<String> lapAdapter;
    private int lapCount = 0;

    private final Runnable updateTimerThread = new Runnable() {
        @Override
        public void run() {
            timeInMilliseconds = SystemClock.uptimeMillis() - startTime;
            updateTime = timeSwapBuff + timeInMilliseconds;

            int secs = (int) (updateTime / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int milliseconds = (int) ((updateTime % 1000) / 10);

            tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", mins, secs, milliseconds));
            handler.postDelayed(this, 10);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        btnLap = findViewById(R.id.btnLap);
        btnReset = findViewById(R.id.btnReset);
        lvLaps = findViewById(R.id.lvLaps);

        handler = new Handler(Looper.getMainLooper());
        lapList = new ArrayList<>();
        lapAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lapList);
        lvLaps.setAdapter(lapAdapter);

        updateButtonStates(false);

        btnStart.setOnClickListener(v -> {
            if (!isRunning) {
                startTime = SystemClock.uptimeMillis();
                handler.postDelayed(updateTimerThread, 0);
                isRunning = true;
                updateButtonStates(true);
            }
        });

        btnStop.setOnClickListener(v -> {
            if (isRunning) {
                timeSwapBuff += timeInMilliseconds;
                handler.removeCallbacks(updateTimerThread);
                isRunning = false;
                updateButtonStates(false);
            }
        });

        btnLap.setOnClickListener(v -> {
            if (isRunning) {
                lapCount++;
                String lapEntry = "Lap " + lapCount + "   —   " + tvTimer.getText().toString();
                lapList.add(0, lapEntry);
                lapAdapter.notifyDataSetChanged();
            }
        });

        btnReset.setOnClickListener(v -> {
            handler.removeCallbacks(updateTimerThread);
            isRunning = false;
            startTime = 0L;
            timeInMilliseconds = 0L;
            timeSwapBuff = 0L;
            updateTime = 0L;
            tvTimer.setText("00:00:00");

            lapList.clear();
            lapAdapter.notifyDataSetChanged();
            lapCount = 0;

            updateButtonStates(false);
        });
    }

    private void updateButtonStates(boolean running) {
        btnStart.setEnabled(!running);
        btnStart.setAlpha(running ? 0.5f : 1.0f);

        btnStop.setEnabled(running);
        btnStop.setAlpha(running ? 1.0f : 0.5f);

        btnLap.setEnabled(running);
        btnLap.setAlpha(running ? 1.0f : 0.5f);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRunning) {
            handler.removeCallbacks(updateTimerThread);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isRunning) {
            handler.postDelayed(updateTimerThread, 0);
        }
    }
}
