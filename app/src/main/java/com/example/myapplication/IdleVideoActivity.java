package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class IdleVideoActivity extends AppCompatActivity {

    private FullScreenVideoView videoView;
    private TextView tvMessage;
    public static boolean flagStartApp = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_idle_video);

        videoView = findViewById(R.id.videoViewIdle);
        tvMessage = findViewById(R.id.tvMessage);

        try {
            Intent intent = getIntent();
            flagStartApp = intent.getBooleanExtra("VideoStartApp", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(flagStartApp){
            tvMessage.setText("Chạm để bắt đầu");
        } else {
            tvMessage.setText("Chạm để tiếp tục");
        }

        Log.e(" ", "tvMessage = " + tvMessage.getText());

        // Hiệu ứng fade-in khi mở
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.idle_clip);
        videoView.setVideoURI(uri);

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                mp.setLooping(true);
                videoView.start();
            }
        });

        // Hiệu ứng fade-in cho chữ
        ScaleAnimation pulse = new ScaleAnimation(
                1.0f, 1.2f, 1.0f, 1.2f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(800);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        tvMessage.startAnimation(pulse);

    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            tvMessage.clearAnimation();
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            return true;
        }
        return super.onTouchEvent(event);
    }

}
