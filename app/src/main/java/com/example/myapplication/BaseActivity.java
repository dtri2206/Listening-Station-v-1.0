package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    private IdleManager idleManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        idleManager = IdleManager.getInstance(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        idleManager.userInteraction();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        idleManager.userInteraction();
        return super.dispatchTouchEvent(ev);
    }

    public void stopIdleManager() {
        if (idleManager != null) {
            idleManager.stopIdleTimer();
            Log.d("BaseActivity", "🛑 IdleManager đã tạm dừng");
        }
    }

    public void startIdleManager() {
        if (idleManager != null) {
            idleManager.startIdleTimer();
            Log.d("BaseActivity", "▶️ IdleManager đã kích hoạt lại");
        }
    }

    public IdleManager getIdleManager() {
        return idleManager;
    }

}
