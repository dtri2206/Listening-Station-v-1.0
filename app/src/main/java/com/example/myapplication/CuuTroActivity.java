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
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class CuuTroActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH = 1734;
    private EditText etKhuVuc, etSoNguoi, etNhuCau, etDuongXa, etLienLac;
    private ImageButton btnVoiceKhuVuc, btnVoiceSoNguoi, btnVoiceNhuCau, btnVoiceDuongXa, btnVoiceLienLac;
    private Button btnHoanTat;
    private LinearLayout chatPopup;
    private TextView tvChatLog, tvChatHeader;
    private ScrollView chatScrollView;
    private SharedPreferences prefs;
    private EditText currentField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cuutro);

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
        etKhuVuc = findViewById(R.id.etKhuVuc);
        etSoNguoi = findViewById(R.id.etSoNguoi);
        etNhuCau = findViewById(R.id.etNhuCau);
        etDuongXa = findViewById(R.id.etDuongXa);
        etLienLac = findViewById(R.id.etLienLac);

        btnVoiceKhuVuc = findViewById(R.id.btnVoiceKhuVuc);
        btnVoiceSoNguoi = findViewById(R.id.btnVoiceSoNguoi);
        btnVoiceNhuCau = findViewById(R.id.btnVoiceNhuCau);
        btnVoiceDuongXa = findViewById(R.id.btnVoiceDuongXa);
        btnVoiceLienLac = findViewById(R.id.btnVoiceLienLac);
        btnHoanTat = findViewById(R.id.btnHoanTat);

        simulateCodingData();
        loadData();
    }

    // TODO TEST DATA
    private void simulateCodingData() {
        setClickListenerSimulate(etKhuVuc, 1, "Xã Tân Phú đang bị ngập lụt");
        setClickListenerSimulate(etSoNguoi, 2, "Khoảng 150 hộ dân");
        setClickListenerSimulate(etNhuCau, 3, "Cần lương thực, nước uống, chăn mền");
        setClickListenerSimulate(etDuongXa, 4, "Đường ngập sâu, xe không vào được");
        setClickListenerSimulate(etLienLac, 5, "Anh Nam - Cán bộ xã: 0909 123 456");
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
        setVoiceListener(btnVoiceKhuVuc, etKhuVuc);
        setVoiceListener(btnVoiceSoNguoi, etSoNguoi);
        setVoiceListener(btnVoiceNhuCau, etNhuCau);
        setVoiceListener(btnVoiceDuongXa, etDuongXa);
        setVoiceListener(btnVoiceLienLac, etLienLac);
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

                // TODO SPOKEN TEXT
                int idxAction = 0;
                if(currentField.getId() == R.id.etKhuVuc) idxAction = 1;
                if(currentField.getId() == R.id.etSoNguoi) idxAction = 2;
                if(currentField.getId() == R.id.etNhuCau) idxAction = 3;
                if(currentField.getId() == R.id.etDuongXa) idxAction = 4;
                if(currentField.getId() == R.id.etLienLac) idxAction = 5;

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
        stopMicBlink(btnVoiceKhuVuc);
        stopMicBlink(btnVoiceSoNguoi);
        stopMicBlink(btnVoiceNhuCau);
        stopMicBlink(btnVoiceDuongXa);
        stopMicBlink(btnVoiceLienLac);
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("cuutroKhuVuc", etKhuVuc.getText().toString());
        editor.putString("cuutroSoNguoi", etSoNguoi.getText().toString());
        editor.putString("cuutroNhuCau", etNhuCau.getText().toString());
        editor.putString("cuutroDuongXa", etDuongXa.getText().toString());
        editor.putString("cuutroLienLac", etLienLac.getText().toString());
        editor.apply();
    }

    private void loadData() {
        etKhuVuc.setText(prefs.getString("cuutroKhuVuc", ""));
        etSoNguoi.setText(prefs.getString("cuutroSoNguoi", ""));
        etNhuCau.setText(prefs.getString("cuutroNhuCau", ""));
        etDuongXa.setText(prefs.getString("cuutroDuongXa", ""));
        etLienLac.setText(prefs.getString("cuutroLienLac", ""));
    }

    private void showSummaryDialog() {
        final String summary = "🚨 **TÓM TẮT THÔNG TIN CỨU TRỢ KHẨN CẤP**\n\n" +
                "📍 Khu vực xảy ra sự cố: " + etKhuVuc.getText().toString() + "\n" +
                "👨‍👩‍👧‍👦 Số người/hộ bị ảnh hưởng: " + etSoNguoi.getText().toString() + "\n" +
                "🆘 Nhu cầu khẩn cấp: " + etNhuCau.getText().toString() + "\n" +
                "🚗 Tình hình đường xá: " + etDuongXa.getText().toString() + "\n" +
                "📞 Liên hệ địa phương: " + etLienLac.getText().toString() + "\n\n" +
                "💚 Em xin phép lưu lại thông tin này để đội ngũ Trạm Lắng Nghe có thể xem xét hỗ trợ sớm nhất ạ.";

        new AlertDialog.Builder(CuuTroActivity.this)
                .setTitle("Tóm tắt thông tin")
                .setMessage(summary)
                .setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        processSendToGemini(6, "");
                    }
                })
                .setNegativeButton("Chỉnh lại", null)
                .show();
    }

    private void processSendToGemini(int idxMessage, String msgServer){
        String msg = msgServer;
        if(msg.isEmpty()){
            switch (idxMessage){
                case 0: msg = "Tôi cần hỗ trợ về CỨU TRỢ KHẨN CẤP"; break;
                case 6: msg = "Xác nhận thông tin cứu trợ đã đúng"; break;
                default: break;
            }
        }
        GeminiService.INSTANCE.sendMessage(msg, new Function1<String, Unit>() {
            @Override
            public Unit invoke(final String reply) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e("CuuTroActivity", "reply - " + reply);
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
            @Override public void onStart() {}
            @Override public void onDone() { if (idxActionAfter == 6) finish(); }
            @Override public void onError() {}
        });
    }
}

