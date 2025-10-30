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

public class XeBaBanhActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH = 1733;
    private EditText etKhuyetTat, etCongViec, etThuNhap, etPhuongTien, etQuangDuong, etLyDo;
    private ImageButton btnVoiceKhuyetTat, btnVoiceCongViec, btnVoiceThuNhap, btnVoicePhuongTien, btnVoiceQuangDuong, btnVoiceLyDo;
    private Button btnHoanTat;
    private LinearLayout chatPopup;
    private TextView tvChatLog, tvChatHeader;
    private ScrollView chatScrollView;
    private SharedPreferences prefs;
    private EditText currentField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xebabanh);

        prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);

        initViews();
        createChatPopup();
        setVoiceListeners();

        btnHoanTat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
        etKhuyetTat = findViewById(R.id.etKhuyetTat);
        etCongViec = findViewById(R.id.etCongViec);
        etThuNhap = findViewById(R.id.etThuNhap);
        etPhuongTien = findViewById(R.id.etPhuongTien);
        etQuangDuong = findViewById(R.id.etQuangDuong);
        etLyDo = findViewById(R.id.etLyDo);

        btnVoiceKhuyetTat = findViewById(R.id.btnVoiceKhuyetTat);
        btnVoiceCongViec = findViewById(R.id.btnVoiceCongViec);
        btnVoiceThuNhap = findViewById(R.id.btnVoiceThuNhap);
        btnVoicePhuongTien = findViewById(R.id.btnVoicePhuongTien);
        btnVoiceQuangDuong = findViewById(R.id.btnVoiceQuangDuong);
        btnVoiceLyDo = findViewById(R.id.btnVoiceLyDo);
        btnHoanTat = findViewById(R.id.btnHoanTat);

        simulateCodingData();
        loadData();
    }

    // TODO TEST DATA
    private void simulateCodingData() {
        setClickListenerSimulate(etKhuyetTat, 1, "Tôi bị khuyết tật chân trái");
        setClickListenerSimulate(etCongViec, 2, "Bán vé số");
        setClickListenerSimulate(etThuNhap, 3, "3 triệu một tháng");
        setClickListenerSimulate(etPhuongTien, 4, "Đang dùng xe lăn cũ, bánh bị hỏng");
        setClickListenerSimulate(etQuangDuong, 5, "5 km mỗi ngày");
        setClickListenerSimulate(etLyDo, 6, "Tôi muốn có xe ba bánh để đi lại làm việc dễ hơn");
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
        setVoiceListener(btnVoiceKhuyetTat, etKhuyetTat);
        setVoiceListener(btnVoiceCongViec, etCongViec);
        setVoiceListener(btnVoiceThuNhap, etThuNhap);
        setVoiceListener(btnVoicePhuongTien, etPhuongTien);
        setVoiceListener(btnVoiceQuangDuong, etQuangDuong);
        setVoiceListener(btnVoiceLyDo, etLyDo);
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

                // TODO SPOKEN SPEECH
                int idxAction = 0;
                if(currentField.getId() == R.id.etKhuyetTat) idxAction = 1;
                if(currentField.getId() == R.id.etCongViec) idxAction = 2;
                if(currentField.getId() == R.id.etThuNhap) idxAction = 3;
                if(currentField.getId() == R.id.etPhuongTien) idxAction = 4;
                if(currentField.getId() == R.id.etQuangDuong) idxAction = 5;
                if(currentField.getId() == R.id.etLyDo) idxAction = 6;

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
        stopMicBlink(btnVoiceKhuyetTat);
        stopMicBlink(btnVoiceCongViec);
        stopMicBlink(btnVoiceThuNhap);
        stopMicBlink(btnVoicePhuongTien);
        stopMicBlink(btnVoiceQuangDuong);
        stopMicBlink(btnVoiceLyDo);
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("xebabanhKhuyetTat", etKhuyetTat.getText().toString());
        editor.putString("xebabanhCongViec", etCongViec.getText().toString());
        editor.putString("xebabanhThuNhap", etThuNhap.getText().toString());
        editor.putString("xebabanhPhuongTien", etPhuongTien.getText().toString());
        editor.putString("xebabanhQuangDuong", etQuangDuong.getText().toString());
        editor.putString("xebabanhLyDo", etLyDo.getText().toString());
        editor.apply();
    }

    private void loadData() {
        etKhuyetTat.setText(prefs.getString("xebabanhKhuyetTat", ""));
        etCongViec.setText(prefs.getString("xebabanhCongViec", ""));
        etThuNhap.setText(prefs.getString("xebabanhThuNhap", ""));
        etPhuongTien.setText(prefs.getString("xebabanhPhuongTien", ""));
        etQuangDuong.setText(prefs.getString("xebabanhQuangDuong", ""));
        etLyDo.setText(prefs.getString("xebabanhLyDo", ""));
    }

    private void showSummaryDialog() {
        final String summary = "🛵 **TÓM TẮT THÔNG TIN XE BA BÁNH**\n\n" +
                "♿️ Tình trạng khuyết tật: " + etKhuyetTat.getText().toString() + "\n" +
                "💼 Công việc mưu sinh: " + etCongViec.getText().toString() + "\n" +
                "💰 Thu nhập trung bình: " + etThuNhap.getText().toString() + "\n" +
                "🚲 Phương tiện hiện tại: " + etPhuongTien.getText().toString() + "\n" +
                "📏 Quãng đường di chuyển: " + etQuangDuong.getText().toString() + "\n" +
                "🌟 Lý do mong muốn có xe mới: " + etLyDo.getText().toString() + "\n\n" +
                "💚 Em xin phép lưu lại thông tin này để đội ngũ Trạm Lắng Nghe có thể xem xét hỗ trợ sớm nhất ạ.";

        AlertDialog.Builder builder = new AlertDialog.Builder(XeBaBanhActivity.this);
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
                case 0: msg = "Tôi có nhu cầu về XE BA BÁNH"; break;
                case 7: msg = "Xác nhận thông tin xe ba bánh đã đúng"; break;
                default: break;
            }
        }
        GeminiService.INSTANCE.sendMessage(msg, new Function1<String, Unit>() {
            @Override
            public Unit invoke(final String reply) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e("XeBaBanhActivity", "reply - " + reply);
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

