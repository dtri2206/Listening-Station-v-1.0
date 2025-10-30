package com.example.myapplication;

import android.app.Application;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import java.util.Locale;
import java.util.UUID;

public class MyApplication extends Application {

    private static MyApplication instance;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private TtsCallback currentCallback;

    // 🔹 Interface callback để Activity biết trạng thái đọc
    public interface TtsCallback {
        void onStart();
        void onDone();
        void onError();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // ✅ Khởi tạo TextToSpeech
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    int result = tts.setLanguage(new Locale("vi", "VN"));
                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                            result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e("MyApplication", "❌ Ngôn ngữ Tiếng Việt không được hỗ trợ");
                    } else {
                        ttsReady = true;
                        Log.d("MyApplication", "✅ TTS đã sẵn sàng");
                        attachUtteranceListener();
                    }
                } else {
                    Log.e("MyApplication", "❌ Lỗi khi khởi tạo TTS");
                }
            }
        });
    }

    private void attachUtteranceListener() {
        // 🔹 Gắn listener để biết khi TTS đọc xong
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                Log.d("TTS", "🔈 Bắt đầu đọc: " + utteranceId);
                if (currentCallback != null) currentCallback.onStart();
            }

            @Override
            public void onDone(String utteranceId) {
                Log.d("TTS", "✅ Đọc xong: " + utteranceId);
                if (currentCallback != null) currentCallback.onDone();
            }

            @Override
            public void onError(String utteranceId) {
                Log.e("TTS", "❌ Lỗi khi đọc: " + utteranceId);
                if (currentCallback != null) currentCallback.onError();
            }
        });
    }

    // 🔹 Hàm tiện ích để đọc văn bản và thông báo lại cho Activity
    public void speak(final String message, final TtsCallback callback) {
        if (!ttsReady || tts == null) {
            Log.w("TTS", "⚠️ TTS chưa sẵn sàng hoặc null");
            if (callback != null) callback.onError();
            return;
        }

        currentCallback = callback;

        Bundle params = new Bundle();
        String utteranceId = UUID.randomUUID().toString();

        int result = tts.speak(message, TextToSpeech.QUEUE_FLUSH, params, utteranceId);
        if (result == TextToSpeech.ERROR) {
            Log.e("TTS", "❌ Lỗi khi gọi speak()");
            if (callback != null) callback.onError();
        }
    }

    // 🔹 Getter & trạng thái chung
    public static MyApplication getInstance() {
        return instance;
    }

    public boolean isTtsReady() {
        return ttsReady;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}

