package com.example.myapplication;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.network.GeminiService;

import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.Locale;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class HocBongActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH = 1732;
    private EditText etTruong, etKetQua, etHocPhi, etMienGiam, etNgheChaMe, etChiTra;
    private ImageButton btnVoiceTruong, btnVoiceKetQua, btnVoiceHocPhi, btnVoiceMienGiam, btnVoiceNgheChaMe, btnVoiceChiTra;
    private Button btnHoanTat;
    private LinearLayout chatPopup;
    private TextView tvChatLog, tvChatHeader;
    private ScrollView chatScrollView;
    private SharedPreferences prefs;
    private EditText currentField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hocbong);

        prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);

        initViews();
        createChatPopup();
        setVoiceListeners();

        btnHoanTat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData();
                showSummaryDialog();
            }
        });

        processSendToGemini(0, "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveData();
    }

    private void initViews() {
        etTruong = findViewById(R.id.etTruong);
        etKetQua = findViewById(R.id.etKetQua);
        etHocPhi = findViewById(R.id.etHocPhi);
        etMienGiam = findViewById(R.id.etMienGiam);
        etNgheChaMe = findViewById(R.id.etNgheChaMe);
        etChiTra = findViewById(R.id.etChiTra);

        btnVoiceTruong = findViewById(R.id.btnVoiceTruong);
        btnVoiceKetQua = findViewById(R.id.btnVoiceKetQua);
        btnVoiceHocPhi = findViewById(R.id.btnVoiceHocPhi);
        btnVoiceMienGiam = findViewById(R.id.btnVoiceMienGiam);
        btnVoiceNgheChaMe = findViewById(R.id.btnVoiceNgheChaMe);
        btnVoiceChiTra = findViewById(R.id.btnVoiceChiTra);
        btnHoanTat = findViewById(R.id.btnHoanTat);

        simulateCodingData();
        loadData();
    }

    // TODO TEST DATA
    private void simulateCodingData() {
        setClickListenerSimulate(etTruong, 1, "Trường Tiểu học Nguyễn Văn Trỗi");
        setClickListenerSimulate(etKetQua, 2, "Học sinh giỏi");
        setClickListenerSimulate(etHocPhi, 3, "5 triệu mỗi năm");
        setClickListenerSimulate(etMienGiam, 4, "Được miễn 50%");
        setClickListenerSimulate(etNgheChaMe, 5, "Ba làm thợ hồ, mẹ nội trợ");
        setClickListenerSimulate(etChiTra, 6, "3 triệu mỗi năm");
    }

    private void setClickListenerSimulate(EditText editText, int idxActionSimulate, String spokenTextSimulate){
        editText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String spokenText = spokenTextSimulate;
                appendChat("🧍 Người dùng: " + spokenText);
                editText.setText(spokenText);
                processSendToGemini(idxActionSimulate, spokenText);
            }
        });
    }

    private void setVoiceListeners() {
        setVoiceListener(btnVoiceTruong, etTruong);
        setVoiceListener(btnVoiceKetQua, etKetQua);
        setVoiceListener(btnVoiceHocPhi, etHocPhi);
        setVoiceListener(btnVoiceMienGiam, etMienGiam);
        setVoiceListener(btnVoiceNgheChaMe, etNgheChaMe);
        setVoiceListener(btnVoiceChiTra, etChiTra);
    }

    private void setVoiceListener(ImageButton button, final EditText field) {
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentField = field;
                startMicBlink(button);
                startSpeechToText();
            }
        });
    }

    private void startSpeechToText() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "🎤 Mời bạn nói...");
        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH);
        } catch (Exception e) {
            Toast.makeText(this, "Thiết bị không hỗ trợ nhận giọng nói", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        stopAllMicBlink();

        if (requestCode == REQUEST_CODE_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty() && currentField != null) {
                String spokenText = result.get(0);
                currentField.setText(spokenText);
                appendChat("🧍 Người dùng: " + spokenText);

                // TODO FROM SPEECH
                int idxAction = 0;
                if(currentField.getId() == R.id.etTruong) idxAction = 1;
                if(currentField.getId() == R.id.etKetQua) idxAction = 2;
                if(currentField.getId() == R.id.etHocPhi) idxAction = 3;
                if(currentField.getId() == R.id.etMienGiam) idxAction = 4;
                if(currentField.getId() == R.id.etNgheChaMe) idxAction = 5;
                if(currentField.getId() == R.id.etChiTra) idxAction = 6;

                processSendToGemini(idxAction, spokenText);
            }
        }
    }

    private void createChatPopup() {
        LayoutInflater inflater = LayoutInflater.from(this);
        chatPopup = (LinearLayout) inflater.inflate(R.layout.chat_popup, null);
        tvChatLog = chatPopup.findViewById(R.id.tvChatLog);
        chatScrollView = chatPopup.findViewById(R.id.chatScrollView);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        addContentView(chatPopup, params);
        chatPopup.setVisibility(View.GONE);

        tvChatHeader = chatPopup.findViewById(R.id.tvChatHeader);
        tvChatHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tvChatLog.getVisibility() == View.VISIBLE){
                    tvChatLog.setVisibility(View.GONE);
                    tvChatHeader.setText("💬 Nhật ký hội thoại (chạm để mở rộng)");
                } else {
                    tvChatLog.setVisibility(View.VISIBLE);
                    tvChatHeader.setText("💬 Nhật ký hội thoại (chạm để thu gọn)");
                }
            }
        });
    }

    private void appendChat(String text) {
        chatPopup.setVisibility(View.VISIBLE);
        tvChatLog.append(text + "\n\n");

        chatScrollView.post(new Runnable() {
            @Override
            public void run() {
                chatScrollView.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private Animation createBlinkAnimation() {
        AlphaAnimation blink = new AlphaAnimation(1.0f, 0.3f);
        blink.setDuration(500);
        blink.setInterpolator(new LinearInterpolator());
        blink.setRepeatCount(Animation.INFINITE);
        blink.setRepeatMode(Animation.REVERSE);
        return blink;
    }

    private void startMicBlink(ImageButton micButton) {
        micButton.startAnimation(createBlinkAnimation());
        micButton.setColorFilter(Color.RED);
    }

    private void stopMicBlink(ImageButton micButton) {
        micButton.clearAnimation();
        micButton.clearColorFilter();
    }

    private void stopAllMicBlink() {
        stopMicBlink(btnVoiceTruong);
        stopMicBlink(btnVoiceKetQua);
        stopMicBlink(btnVoiceHocPhi);
        stopMicBlink(btnVoiceMienGiam);
        stopMicBlink(btnVoiceNgheChaMe);
        stopMicBlink(btnVoiceChiTra);
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("hocbongTruong", etTruong.getText().toString());
        editor.putString("hocbongKetQua", etKetQua.getText().toString());
        editor.putString("hocbongHocPhi", etHocPhi.getText().toString());
        editor.putString("hocbongMienGiam", etMienGiam.getText().toString());
        editor.putString("hocbongNgheChaMe", etNgheChaMe.getText().toString());
        editor.putString("hocbongChiTra", etChiTra.getText().toString());
        editor.apply();
    }

    private void loadData() {
        etTruong.setText(prefs.getString("hocbongTruong", ""));
        etKetQua.setText(prefs.getString("hocbongKetQua", ""));
        etHocPhi.setText(prefs.getString("hocbongHocPhi", ""));
        etMienGiam.setText(prefs.getString("hocbongMienGiam", ""));
        etNgheChaMe.setText(prefs.getString("hocbongNgheChaMe", ""));
        etChiTra.setText(prefs.getString("hocbongChiTra", ""));
    }

    private void showSummaryDialog() {
        final String summary = "🎓 **TÓM TẮT THÔNG TIN HỌC BỔNG**\n\n" +
                "🏫 Trường học: " + etTruong.getText().toString() + "\n" +
                "📘 Kết quả học tập: " + etKetQua.getText().toString() + "\n" +
                "💵 Học phí mỗi năm: " + etHocPhi.getText().toString() + "\n" +
                "🎟 Miễn giảm học phí: " + etMienGiam.getText().toString() + "\n" +
                "👨‍👩‍👧 Nghề cha mẹ/người chăm sóc: " + etNgheChaMe.getText().toString() + "\n" +
                "🤝 Gia đình có thể chi trả: " + etChiTra.getText().toString() + "\n\n" +
                "💚 Em xin phép lưu lại thông tin này để đội ngũ Trạm Lắng Nghe có thể xem xét hỗ trợ sớm nhất ạ.";

        AlertDialog.Builder builder = new AlertDialog.Builder(HocBongActivity.this);
        builder.setTitle("Tóm tắt thông tin");
        builder.setMessage(summary);
        builder.setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                dialogInterface.dismiss();
                processSendToGemini(7, "");
            }
        });
        builder.setNegativeButton("Chỉnh lại", null);
        builder.show();
    }

    private void processSendToGemini(int idxMessage, String msgServer){
        String msg = msgServer;
        if(msg.isEmpty()){
            switch (idxMessage){
                case 0: msg = "Tôi có nhu cầu về HỌC BỔNG"; break;
                case 7: msg = "Xác nhận thông tin học bổng đã đúng"; break;
                default: break;
            }
        }
        GeminiService.INSTANCE.sendMessage(msg, new Function1<String, Unit>() {
            @Override
            public Unit invoke(final String reply) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e("HocBongActivity", "reply - " + reply);
                        appendChat("🤖 Trạm Lắng Nghe: " + reply);
                        processSpeakMessage(idxMessage, reply);
                    }
                });
                return null;
            }
        });
    }

    private void processSpeakMessage(int idxActionAfter, String msg){
        MyApplication app = MyApplication.getInstance();
        app.speak(msg, new MyApplication.TtsCallback() {
            @Override
            public void onStart() {}
            @Override
            public void onDone() {
                if (idxActionAfter == 7) finish();
            }
            @Override
            public void onError() {}
        });
    }
}
