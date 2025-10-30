package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;
import android.view.MotionEvent;

public class IdleManager {
    private static IdleManager instance;
    private Handler handler = new Handler();
    private Context appContext;
    private Runnable idleRunnable;

    private static final long IDLE_TIMEOUT = 5 * 60 * 1000;

    private IdleManager(Context context) {
        this.appContext = context.getApplicationContext();
        idleRunnable = new Runnable() {
            @Override
            public void run() {
                showIdleVideo();
            }
        };
    }

    public static synchronized IdleManager getInstance(Context context) {
        if (instance == null) {
            instance = new IdleManager(context);
        }
        return instance;
    }

    public void userInteraction() {
        handler.removeCallbacks(idleRunnable);
        handler.postDelayed(idleRunnable, IDLE_TIMEOUT);
    }

    private void showIdleVideo() {
        Log.e("IdleManager", "⏰ Idle mode - hiển thị video nghỉ");
        Intent intent = new Intent(appContext, IdleVideoActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        appContext.startActivity(intent);
    }

    public void startIdleTimer() {
        handler.removeCallbacks(idleRunnable);
        handler.postDelayed(idleRunnable, IDLE_TIMEOUT);
    }

    public void stopIdleTimer() {
        handler.removeCallbacks(idleRunnable);
    }

}

