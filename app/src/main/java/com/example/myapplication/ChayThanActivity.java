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

public class ChayThanActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH = 1731;
    private EditText etBenhVien, etSoNam, etThoiGianCa, etBenhLyKhac, etDiChuyen, etChiPhiBV, etThuocNgoai, etAnO, etTroCap;
    private ImageButton btnVoiceBenhVien, btnVoiceSoNam, btnVoiceThoiGianCa, btnVoiceBenhLyKhac, btnVoiceDiChuyen, btnVoiceChiPhiBV, btnVoiceThuocNgoai, btnVoiceAnO, btnVoiceTroCap;
    private Button btnHoanTat;
    private LinearLayout chatPopup;
    private TextView tvChatLog;
    private ScrollView chatScroll;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chaythan);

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
        etBenhVien = findViewById(R.id.etBenhVien);
        etSoNam = findViewById(R.id.etSoNam);
        etThoiGianCa = findViewById(R.id.etThoiGianCa);
        etBenhLyKhac = findViewById(R.id.etBenhLyKhac);
        etDiChuyen = findViewById(R.id.etDiChuyen);
        etChiPhiBV = findViewById(R.id.etChiPhiBV);
        etThuocNgoai = findViewById(R.id.etThuocNgoai);
        etAnO = findViewById(R.id.etAnO);
        etTroCap = findViewById(R.id.etTroCap);

        btnVoiceBenhVien = findViewById(R.id.btnVoiceBenhVien);
        btnVoiceSoNam = findViewById(R.id.btnVoiceSoNam);
        btnVoiceThoiGianCa = findViewById(R.id.btnVoiceThoiGianCa);
        btnVoiceBenhLyKhac = findViewById(R.id.btnVoiceBenhLyKhac);
        btnVoiceDiChuyen = findViewById(R.id.btnVoiceDiChuyen);
        btnVoiceChiPhiBV = findViewById(R.id.btnVoiceChiPhiBV);
        btnVoiceThuocNgoai = findViewById(R.id.btnVoiceThuocNgoai);
        btnVoiceAnO = findViewById(R.id.btnVoiceAnO);
        btnVoiceTroCap = findViewById(R.id.btnVoiceTroCap);
        btnHoanTat = findViewById(R.id.btnHoanTat);

        simulateCodingData();

        loadData();
    }

    // TODO TEST DATA
    private void simulateCodingData() {
        setClickListenerSimulate(etBenhVien, 1, "Bệnh viện Gia Định");
        setClickListenerSimulate(etSoNam, 2, "5 năm");
        setClickListenerSimulate(etThoiGianCa, 3, "Sáng thứ 2");
        setClickListenerSimulate(etBenhLyKhac, 4, "Không có");
        setClickListenerSimulate(etDiChuyen, 5, "10 tiếng");
        setClickListenerSimulate(etChiPhiBV, 6, "10 triệu");
        setClickListenerSimulate(etThuocNgoai, 7, "5 triệu");
        setClickListenerSimulate(etAnO, 8, "5 triệu");
        setClickListenerSimulate(etTroCap, 9, "5 triệu");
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
    private EditText currentField;
    private void setVoiceListeners() {
        setVoiceListener(btnVoiceBenhVien, etBenhVien);
        setVoiceListener(btnVoiceSoNam, etSoNam);
        setVoiceListener(btnVoiceThoiGianCa, etThoiGianCa);
        setVoiceListener(btnVoiceBenhLyKhac, etBenhLyKhac);
        setVoiceListener(btnVoiceDiChuyen, etDiChuyen);
        setVoiceListener(btnVoiceChiPhiBV, etChiPhiBV);
        setVoiceListener(btnVoiceThuocNgoai, etThuocNgoai);
        setVoiceListener(btnVoiceAnO, etAnO);
        setVoiceListener(btnVoiceTroCap, etTroCap);
    }

    private void setVoiceListener(ImageButton button, final EditText field) {
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentField = field;
                startMicBlink(button); // 🎤 Bắt đầu chớp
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
                if(currentField.getId() == R.id.etBenhVien) idxAction = 1;
                if(currentField.getId() == R.id.etSoNam) idxAction = 2;
                if(currentField.getId() == R.id.etThoiGianCa) idxAction = 3;
                if(currentField.getId() == R.id.etBenhLyKhac) idxAction = 4;
                if(currentField.getId() == R.id.etDiChuyen) idxAction = 5;
                if(currentField.getId() == R.id.etChiPhiBV) idxAction = 6;
                if(currentField.getId() == R.id.etThuocNgoai) idxAction = 7;
                if(currentField.getId() == R.id.etAnO) idxAction = 8;
                if(currentField.getId() == R.id.etTroCap) idxAction = 9;
                processSendToGemini(idxAction, spokenText);
            }
        }
    }

    private ScrollView chatScrollView;
    private TextView tvChatHeader;
    private void createChatPopup() {
        LayoutInflater inflater = LayoutInflater.from(this);
        chatPopup = (LinearLayout) inflater.inflate(R.layout.chat_popup, null);
        tvChatLog = chatPopup.findViewById(R.id.tvChatLog);
        chatScrollView = chatPopup.findViewById(R.id.chatScrollView);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = 0;
        addContentView(chatPopup, params);
        chatPopup.setVisibility(View.GONE);

        tvChatHeader = chatPopup.findViewById(R.id.tvChatHeader);
        tvChatHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tvChatLog.getVisibility() == View.VISIBLE){
                    tvChatLog.setVisibility(View.GONE);
                    tvChatHeader.setText("💬 Nhật ký hội thoại (chạm để mở rộng)");
                }
                else{
                    tvChatLog.setVisibility(View.VISIBLE);
                    tvChatHeader.setText("💬 Nhật ký hội thoại (chạm để thu gọn)");
                }
            }
        });
    }

    private void appendChat(String text) {
        chatPopup.setVisibility(View.VISIBLE);
        tvChatLog.append(text + "\n\n");

        // Cuộn xuống cuối khung log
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
        stopMicBlink(btnVoiceBenhVien);
        stopMicBlink(btnVoiceSoNam);
        stopMicBlink(btnVoiceThoiGianCa);
        stopMicBlink(btnVoiceBenhLyKhac);
        stopMicBlink(btnVoiceDiChuyen);
        stopMicBlink(btnVoiceChiPhiBV);
        stopMicBlink(btnVoiceThuocNgoai);
        stopMicBlink(btnVoiceAnO);
        stopMicBlink(btnVoiceTroCap);
    }

    // === GEMINI CHAT ===
    private void sendToGemini(final String message) {
        appendChat("🧍 Người dùng: " + message);

        GeminiService.INSTANCE.sendMessage(message, new Function1<String, Unit>() {
            @Override
            public Unit invoke(@NotNull final String reply) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        appendChat("🤖 Trạm Lắng Nghe: " + reply);
                    }
                });
                return Unit.INSTANCE;
            }
        });
    }


    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("chaythanBenhVien", etBenhVien.getText().toString());
        editor.putString("chaythanSoNam", etSoNam.getText().toString());
        editor.putString("chaythanThoiGianCa", etThoiGianCa.getText().toString());
        editor.putString("chaythanBenhLyKhac", etBenhLyKhac.getText().toString());
        editor.putString("chaythanDiChuyen", etDiChuyen.getText().toString());
        editor.putString("chaythanChiPhiBV", etChiPhiBV.getText().toString());
        editor.putString("chaythanThuocNgoai", etThuocNgoai.getText().toString());
        editor.putString("chaythanAnO", etAnO.getText().toString());
        editor.putString("chaythanTroCap", etTroCap.getText().toString());

        editor.apply();
    }

    private void loadData() {
        etBenhVien.setText(prefs.getString("chaythanBenhVien", ""));
        etSoNam.setText(prefs.getString("chaythanSoNam", ""));
        etThoiGianCa.setText(prefs.getString("chaythanThoiGianCa", ""));
        etBenhLyKhac.setText(prefs.getString("chaythanBenhLyKhac", ""));
        etDiChuyen.setText(prefs.getString("chaythanDiChuyen", ""));
        etChiPhiBV.setText(prefs.getString("chaythanChiPhiBV", ""));
        etThuocNgoai.setText(prefs.getString("chaythanThuocNgoai", ""));
        etAnO.setText(prefs.getString("chaythanAnO", ""));
        etTroCap.setText(prefs.getString("chaythanTroCap", ""));
    }

    private void showSummaryDialog() {
        final String summary = "🩵 **TÓM TẮT THÔNG TIN GIÚP NGƯỜI CHẠY THẬN**\n\n" +
                "🏥 Bệnh viện chạy thận: " + etBenhVien.getText().toString() + "\n" +
                "📅 Số năm chạy thận: " + etSoNam.getText().toString() + "\n" +
                "🕒 Thời gian (ca chạy): " + etThoiGianCa.getText().toString() + "\n" +
                "🧬 Bệnh lý khác: " + etBenhLyKhac.getText().toString() + "\n" +
                "🚗 Di chuyển: " + etDiChuyen.getText().toString() + "\n" +
                "💰 Chi phí BV mỗi tháng: " + etChiPhiBV.getText().toString() + "\n" +
                "💊 Thuốc ngoài BV: " + etThuocNgoai.getText().toString() + "\n" +
                "🍚 Ăn ở, đi lại: " + etAnO.getText().toString() + "\n" +
                "🤝 Trợ cấp hàng tháng: " + etTroCap.getText().toString() + "\n\n" +
                "💚 Em xin phép lưu lại thông tin này để đội ngũ Trạm Lắng Nghe có thể xem xét hỗ trợ sớm nhất ạ.";

        AlertDialog.Builder builder = new AlertDialog.Builder(ChayThanActivity.this);
        builder.setTitle("Tóm tắt thông tin");
        builder.setMessage(summary);
        builder.setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                dialogInterface.dismiss();
                processSendToGemini(10, "");
            }
        });
        builder.setNegativeButton("Chỉnh lại", null);
        builder.show();
    }

    private void processSendToGemini(int idxMessage, String msgServer){
        String msg = msgServer;
        if(msg.isEmpty()){
            switch (idxMessage){
                case 0: msg = "Tôi có nhu cầu về CHẠY THẬN"; break;
                case 10: msg = "Xác nhận thông tin đã đúng"; break;
                default: break;
            }
        }
        GeminiService.INSTANCE.sendMessage(msg, new Function1<String, Unit>() {
            @Override
            public Unit invoke(final String reply) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Log.e("MainActivity", "reply - " + reply);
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
            public void onStart() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //("🔈 Bắt đầu đọc...");
                    }
                });
            }

            @Override
            public void onDone() {
                // TODO idxActionAfter
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //("✅ Đọc xong");
                        switch (idxActionAfter){
                            case 10: {
                                ChayThanActivity.this.finish();
                            } break;
                            default: break;
                        }
                    }
                });
            }

            @Override
            public void onError() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //("❌ TTS gặp lỗi khi đọc");
                    }
                });
            }
        });
    }

}
