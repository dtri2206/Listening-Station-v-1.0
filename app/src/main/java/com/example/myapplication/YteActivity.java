package com.example.myapplication;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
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
import android.view.animation.ScaleAnimation;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.network.GeminiService;
import java.util.ArrayList;
import java.util.Locale;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;

public class YteActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH = 1731;

    private EditText etHoTen, etNamSinh, etDienThoai, etNgheNghiep,
            etThuNhap, etThuNhapKhac, etDanToc, etThuongTru, etDangSong;
    private RadioGroup rgGioiTinh, rgGiayXacNhan;
    private RadioButton rbNam, rbNu, rbKhac, rbNgheo, rbCanNgheo, rbKhoKhan, rbKhongCo;
    private Button btnHoanTatThongTin, btnGioiTinh, btnGiayXacNhan;
    private ImageButton btnVoiceHoTen, btnVoiceNamSinh, btnVoiceDienThoai, btnVoiceNgheNghiep,
            btnVoiceThuNhap, btnVoiceThuNhapKhac, btnVoiceDanToc, btnVoiceThuongTru, btnVoiceDangSong;


    private EditText etBenhVien, etChanDoan, etThoiGian, etBHYT, etChiPhi, etDaDong, etHoTro;
    private Button btnHoanTat;
    private ImageButton btnVoiceBenhVien, btnVoiceChanDoan, btnVoiceThoiGian,
            btnVoiceBHYT, btnVoiceChiPhi, btnVoiceDaDong, btnVoiceHoTro;

    private EditText currentField; // ô đang được nói vào
    private LinearLayout chatPopup; // popup log hội thoại
    private TextView tvChatLog;

    private SharedPreferences prefs;

    private SpeechRecognizer speechRecognizer;
    private Intent speechRecognizerIntent;
    private boolean isListening = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yte);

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
        etHoTen = findViewById(R.id.etHoTen);
        etNamSinh = findViewById(R.id.etNamSinh);
        etDienThoai = findViewById(R.id.etDienThoai);
        etNgheNghiep = findViewById(R.id.etNgheNghiep);
        etThuNhap = findViewById(R.id.etThuNhap);
        etThuNhapKhac = findViewById(R.id.etThuNhapKhac);
        etDanToc = findViewById(R.id.etDanToc);
        etThuongTru = findViewById(R.id.etThuongTru);
        etDangSong = findViewById(R.id.etDangSong);

        btnVoiceHoTen = findViewById(R.id.btnVoiceHoTen);
        btnVoiceNamSinh = findViewById(R.id.btnVoiceNamSinh);
        btnVoiceDienThoai = findViewById(R.id.btnVoiceDienThoai);
        btnVoiceNgheNghiep = findViewById(R.id.btnVoiceNgheNghiep);
        btnVoiceThuNhap = findViewById(R.id.btnVoiceThuNhap);
        btnVoiceThuNhapKhac = findViewById(R.id.btnVoiceThuNhapKhac);
        btnVoiceDanToc = findViewById(R.id.btnVoiceDanToc);
        btnVoiceThuongTru = findViewById(R.id.btnVoiceThuongTru);
        btnVoiceDangSong = findViewById(R.id.btnVoiceDangSong);
        btnHoanTatThongTin = findViewById(R.id.btnHoanTatThongTin);

        rgGioiTinh = findViewById(R.id.rgGioiTinh);
        rbNam = findViewById(R.id.rbNam);
        rbNu = findViewById(R.id.rbNu);
        rbKhac = findViewById(R.id.rbKhac);

        rgGiayXacNhan = findViewById(R.id.rgGiayXacNhan);
        rbNgheo = findViewById(R.id.rbNgheo);
        rbCanNgheo = findViewById(R.id.rbCanNgheo);
        rbKhoKhan = findViewById(R.id.rbKhoKhan);
        rbKhongCo = findViewById(R.id.rbKhongCo);

        btnGioiTinh = findViewById(R.id.btnGioiTinh);
        btnGioiTinh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String gioiTinhStr = "";
                int gioiTinhId = rgGioiTinh.getCheckedRadioButtonId();
                if (gioiTinhId != -1) {
                    RadioButton rb = findViewById(gioiTinhId);
                    gioiTinhStr = rb.getText().toString();
                }
                appendChat("🧍 Người dùng: " + gioiTinhStr);
                processSendToGemini(2, gioiTinhStr);
            }
        });

        btnGiayXacNhan = findViewById(R.id.btnGiayXacNhan);
        btnGiayXacNhan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String xacNhanStr = "";
                int xacNhanId = rgGiayXacNhan.getCheckedRadioButtonId();
                if (xacNhanId != -1) {
                    RadioButton rb = findViewById(xacNhanId);
                    xacNhanStr = rb.getText().toString();
                }
                appendChat("🧍 Người dùng: " + xacNhanStr);
                processSendToGemini(11, xacNhanStr);
            }
        });

        etBenhVien = findViewById(R.id.etBenhVien);
        etChanDoan = findViewById(R.id.etChanDoan);
        etThoiGian = findViewById(R.id.etThoiGian);
        etBHYT = findViewById(R.id.etBHYT);
        etChiPhi = findViewById(R.id.etChiPhi);
        etDaDong = findViewById(R.id.etDaDong);
        etHoTro = findViewById(R.id.etHoTro);
        btnHoanTat = findViewById(R.id.btnHoanTat);

        btnVoiceBenhVien = findViewById(R.id.btnVoiceBenhVien);
        btnVoiceChanDoan = findViewById(R.id.btnVoiceChanDoan);
        btnVoiceThoiGian = findViewById(R.id.btnVoiceThoiGian);
        btnVoiceBHYT = findViewById(R.id.btnVoiceBHYT);
        btnVoiceChiPhi = findViewById(R.id.btnVoiceChiPhi);
        btnVoiceDaDong = findViewById(R.id.btnVoiceDaDong);
        btnVoiceHoTro = findViewById(R.id.btnVoiceHoTro);

        //simulateCodingData();

        loadData();
    }

    // TODO TEST DATA
    private void simulateCodingData() {
        setClickListenerSimulate(etHoTen, 1, "Trương Hoàng Minh");
        setClickListenerSimulate(etNamSinh, 3, "1989");
        setClickListenerSimulate(etDienThoai, 4, "0386557355");
        setClickListenerSimulate(etNgheNghiep, 5, "Kỹ Sư");
        setClickListenerSimulate(etThuNhap, 6, "5 triệu");
        setClickListenerSimulate(etThuNhapKhac, 7, "Không có");
        setClickListenerSimulate(etDanToc, 8, "Kinh");
        setClickListenerSimulate(etThuongTru, 9, "Abcd phường Gia Định thành phố Hồ Chí Minh");
        setClickListenerSimulate(etDangSong, 10, "1234 phường Gia Định thành phố Hồ Chí Minh");

        setClickListenerSimulate(etBenhVien, 12, "Bệnh viện Gia Định");
        setClickListenerSimulate(etChanDoan, 13, "Đau thần kinh tọa");
        setClickListenerSimulate(etThoiGian, 14, "3 tháng");
        setClickListenerSimulate(etBHYT, 15, "Không có");
        setClickListenerSimulate(etChiPhi, 16, "100 triệu");
        setClickListenerSimulate(etDaDong, 17, "3 triệu");
        setClickListenerSimulate(etHoTro, 18, "50 triệu");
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
        setVoiceListener(btnVoiceHoTen, etHoTen);
        setVoiceListener(btnVoiceNamSinh, etNamSinh);
        setVoiceListener(btnVoiceDienThoai, etDienThoai);
        setVoiceListener(btnVoiceNgheNghiep, etNgheNghiep);
        setVoiceListener(btnVoiceThuNhap, etThuNhap);
        setVoiceListener(btnVoiceThuNhapKhac, etThuNhapKhac);
        setVoiceListener(btnVoiceDanToc, etDanToc);
        setVoiceListener(btnVoiceThuongTru, etThuongTru);
        setVoiceListener(btnVoiceDangSong, etDangSong);

        setVoiceListener(btnVoiceBenhVien, etBenhVien);
        setVoiceListener(btnVoiceChanDoan, etChanDoan);
        setVoiceListener(btnVoiceThoiGian, etThoiGian);
        setVoiceListener(btnVoiceBHYT, etBHYT);
        setVoiceListener(btnVoiceChiPhi, etChiPhi);
        setVoiceListener(btnVoiceDaDong, etDaDong);
        setVoiceListener(btnVoiceHoTro, etHoTro);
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
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, new Locale("vi", "VN"));
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Mời bạn nói...");
        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Thiết bị không hỗ trợ nhận giọng nói", Toast.LENGTH_SHORT).show();
        }

        /*if (speechRecognizer == null) initSpeechRecognizer();

        if (!isListening) {
            isListening = true;
            speechRecognizer.startListening(speechRecognizerIntent);
        }*/

    }


    private void initSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");

            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) {
                    Log.d("Speech", "🎤 Sẵn sàng nghe...");
                }

                @Override public void onBeginningOfSpeech() {
                    Log.d("Speech", "🚀 Bắt đầu nói...");
                }

                @Override public void onRmsChanged(float rmsdB) {
                    // Có thể dùng để animate icon mic
                }

                @Override public void onBufferReceived(byte[] buffer) {}

                @Override public void onEndOfSpeech() {
                    Log.d("Speech", "⏹ Kết thúc nói");
                }

                @Override public void onError(int error) {
                    Log.w("Speech", "⚠️ Lỗi: " + error);
                    stopListening();
                }

                @Override public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String spokenText = matches.get(0);
                        Log.e("Speech", "🗣 Kết quả: " + spokenText);
                        processResultFromSpeech(spokenText);
                    }
                    stopListening();
                }

                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        } else {
            Toast.makeText(this, "Thiết bị không hỗ trợ nhận giọng nói", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopListening() {
        if (speechRecognizer != null && isListening) {
            speechRecognizer.stopListening();
            isListening = false;
            stopAllMicBlink();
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
                processResultFromSpeech(spokenText);
            }
        }
    }

    private void processResultFromSpeech(String spokenText){
        currentField.setText(spokenText);
        appendChat("🧍 Người dùng: " + spokenText);

        // TODO FROM SPEECH
        int idxAction = 0;
        if(currentField.getId() == R.id.etHoTen) idxAction = 1;
        if(currentField.getId() == R.id.etNamSinh) idxAction = 3;
        if(currentField.getId() == R.id.etDienThoai) idxAction = 4;
        if(currentField.getId() == R.id.etNgheNghiep) idxAction = 5;
        if(currentField.getId() == R.id.etThuNhap) idxAction = 6;
        if(currentField.getId() == R.id.etThuNhapKhac) idxAction = 7;
        if(currentField.getId() == R.id.etDanToc) idxAction = 8;
        if(currentField.getId() == R.id.etThuongTru) idxAction = 9;
        if(currentField.getId() == R.id.etDangSong) idxAction = 10;

        if(currentField.getId() == R.id.etBenhVien) idxAction = 12;
        if(currentField.getId() == R.id.etChanDoan) idxAction = 13;
        if(currentField.getId() == R.id.etThoiGian) idxAction = 14;
        if(currentField.getId() == R.id.etBHYT) idxAction = 15;
        if(currentField.getId() == R.id.etChiPhi) idxAction = 16;
        if(currentField.getId() == R.id.etDaDong) idxAction = 17;
        if(currentField.getId() == R.id.etHoTro) idxAction = 18;
        processSendToGemini(idxAction, spokenText);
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

    private boolean chatExpandedOnce = false;
    private void appendChat(String text) {
        chatPopup.setVisibility(View.VISIBLE);

        if (!chatExpandedOnce) {
            tvChatLog.setVisibility(View.GONE);
            tvChatHeader.setText("💬 Nhật ký hội thoại (chạm để mở rộng)");
        }

        tvChatLog.append(text + "\n");

        // Cuộn xuống cuối khung log
        chatScrollView.post(new Runnable() {
            @Override
            public void run() {
                chatScrollView.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private Animation createBlinkAnimation() {
        /*AlphaAnimation blink = new AlphaAnimation(1.0f, 0.3f);
        blink.setDuration(500); // 0.5 giây/lần chớp
        blink.setInterpolator(new LinearInterpolator());
        blink.setRepeatCount(Animation.INFINITE);
        blink.setRepeatMode(Animation.REVERSE);
        return blink;*/

        ScaleAnimation pulse = new ScaleAnimation(
                1f, 1.2f, 1f, 1.2f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(400);
        pulse.setInterpolator(new LinearInterpolator());
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        return pulse;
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
        stopMicBlink(btnVoiceHoTen);
        stopMicBlink(btnVoiceNamSinh);
        stopMicBlink(btnVoiceDienThoai);
        stopMicBlink(btnVoiceNgheNghiep);
        stopMicBlink(btnVoiceThuNhap);
        stopMicBlink(btnVoiceThuNhapKhac);
        stopMicBlink(btnVoiceDanToc);
        stopMicBlink(btnVoiceThuongTru);
        stopMicBlink(btnVoiceDangSong);

        stopMicBlink(btnVoiceBenhVien);
        stopMicBlink(btnVoiceChanDoan);
        stopMicBlink(btnVoiceThoiGian);
        stopMicBlink(btnVoiceBHYT);
        stopMicBlink(btnVoiceChiPhi);
        stopMicBlink(btnVoiceDaDong);
        stopMicBlink(btnVoiceHoTro);
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("ttcHoTen", etHoTen.getText().toString());
        editor.putString("ttcNamSinh", etNamSinh.getText().toString());
        editor.putString("ttcSoDienThoai", etDienThoai.getText().toString());
        editor.putString("ttcNgheNghiep", etNgheNghiep.getText().toString());
        editor.putString("ttcThuNhap", etThuNhap.getText().toString());
        editor.putString("ttcThuNhapKhac", etThuNhapKhac.getText().toString());
        editor.putString("ttcDanToc", etDanToc.getText().toString());
        editor.putString("ttcThuongTru", etThuongTru.getText().toString());
        editor.putString("ttcHienTai", etDangSong.getText().toString());

        int gioiTinhId = rgGioiTinh.getCheckedRadioButtonId();
        if (gioiTinhId != -1) {
            RadioButton rb = findViewById(gioiTinhId);
            editor.putString("ttcGioiTinh", rb.getText().toString());
        }

        int xacNhanId = rgGiayXacNhan.getCheckedRadioButtonId();
        if (xacNhanId != -1) {
            RadioButton rb = findViewById(xacNhanId);
            editor.putString("ttcGiayXacNhan", rb.getText().toString());
        }

        editor.putString("yteBenhVien", etBenhVien.getText().toString());
        editor.putString("yteChanDoan", etChanDoan.getText().toString());
        editor.putString("yteThoiGian", etThoiGian.getText().toString());
        editor.putString("yteBHYT", etBHYT.getText().toString());
        editor.putString("yteChiPhi", etChiPhi.getText().toString());
        editor.putString("yteDaDong", etDaDong.getText().toString());
        editor.putString("yteHoTro", etHoTro.getText().toString());

        editor.apply();
    }

    private void loadData() {
        etHoTen.setText(prefs.getString("ttcHoTen", ""));
        etNamSinh.setText(prefs.getString("ttcNamSinh", ""));
        etDienThoai.setText(prefs.getString("ttcSoDienThoai", ""));
        etNgheNghiep.setText(prefs.getString("ttcNgheNghiep", ""));
        etThuNhap.setText(prefs.getString("ttcThuNhap", ""));
        etThuNhapKhac.setText(prefs.getString("ttcThuNhapKhac", ""));
        etDanToc.setText(prefs.getString("ttcDanToc", ""));
        etThuongTru.setText(prefs.getString("ttcThuongTru", ""));
        etDangSong.setText(prefs.getString("ttcHienTai", ""));

        String gioiTinh = prefs.getString("ttcGioiTinh", "Nam");
        if (gioiTinh.equals("Nam")) rbNam.setChecked(true);
        else if (gioiTinh.equals("Nữ")) rbNu.setChecked(true);
        else {
            rbKhac.setChecked(true);
        }

        String xacNhan = prefs.getString("ttcGiayXacNhan", "");
        if (xacNhan.equals("Hộ nghèo")) rbNgheo.setChecked(true);
        else if (xacNhan.equals("Hộ cận nghèo")) rbCanNgheo.setChecked(true);
        else if (xacNhan.equals("Hoàn cảnh khó khăn")) rbKhoKhan.setChecked(true);
        else {
            rbKhongCo.setChecked(true);
        }

        etBenhVien.setText(prefs.getString("yteBenhVien", ""));
        etChanDoan.setText(prefs.getString("yteChanDoan", ""));
        etThoiGian.setText(prefs.getString("yteThoiGian", ""));
        etBHYT.setText(prefs.getString("yteBHYT", ""));
        etChiPhi.setText(prefs.getString("yteChiPhi", ""));
        etDaDong.setText(prefs.getString("yteDaDong", ""));
        etHoTro.setText(prefs.getString("yteHoTro", ""));
    }

    private void showSummaryDialog() {
        String gioiTinhStr = "";
        int gioiTinhId = rgGioiTinh.getCheckedRadioButtonId();
        if (gioiTinhId != -1) {
            RadioButton rb = findViewById(gioiTinhId);
            gioiTinhStr = rb.getText().toString();
        }

        String xacNhanStr = "";
        int xacNhanId = rgGiayXacNhan.getCheckedRadioButtonId();
        if (xacNhanId != -1) {
            RadioButton rb = findViewById(xacNhanId);
            xacNhanStr = rb.getText().toString();
        }

        String summary = "🧾 **TÓM TẮT THÔNG TIN CHUNG**\n\n" +
                "🧍 Họ tên: " + etHoTen.getText().toString() + "\n" +
                "🚻 Giới tính: " + gioiTinhStr + "\n" +
                "🎂 Năm sinh: " + etNamSinh.getText().toString() + "\n" +
                "📞 Điện thoại: " + etDienThoai.getText().toString() + "\n" +
                "💼 Nghề nghiệp: " + etNgheNghiep.getText().toString() + "\n" +
                "💰 Thu nhập: " + etThuNhap.getText().toString() + "\n" +
                "🌾 Thu nhập khác: " + etThuNhapKhac.getText().toString() + "\n" +
                "🏞️ Dân tộc: " + etDanToc.getText().toString() + "\n" +
                "🏠 Thường trú: " + etThuongTru.getText().toString() + "\n" +
                "🏡 Đang sinh sống: " + etDangSong.getText().toString() + "\n" +
                "📄 Giấy xác nhận: " + xacNhanStr + "\n\n";

        summary += "🩺 **TÓM TẮT THÔNG TIN Y TẾ KHẨN CẤP**\n\n"
                + "🏥 Bệnh viện: " + etBenhVien.getText().toString() + "\n"
                + "🩺 Chẩn đoán: " + etChanDoan.getText().toString() + "\n"
                + "⏳ Thời gian điều trị: " + etThoiGian.getText().toString() + "\n"
                + "💳 BHYT: " + etBHYT.getText().toString() + "\n"
                + "💰 Chi phí: " + etChiPhi.getText().toString() + "\n"
                + "💵 Đã đóng: " + etDaDong.getText().toString() + "\n"
                + "🤝 Cần hỗ trợ: " + etHoTro.getText().toString()+ "\n" +
                "💚 Em xin phép lưu lại thông tin này để đội ngũ Trạm Lắng Nghe có thể hiểu và hỗ trợ anh/chị tốt hơn ạ.";

        AlertDialog.Builder builder = new AlertDialog.Builder(YteActivity.this);
        builder.setTitle("Tóm tắt thông tin");
        builder.setMessage(summary);
        builder.setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                sendDataToGoogleSheets();
                dialogInterface.dismiss();
                processSendToGemini(19, "");
            }
        });
        builder.setNegativeButton("Chỉnh lại", null);
        builder.show();
    }

    private void processSendToGemini(int idxMessage, String msgServer){
        String msg = msgServer;
        if(msg.isEmpty()){
            switch (idxMessage){
                case 0: msg = "Tôi có nhu cầu về Y TẾ KHẨN CẤP"; break;
                case 19: msg = "Xác nhận thông tin đã đúng"; break;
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
                            case 0: btnVoiceHoTen.performClick(); break;
                            case 2: btnVoiceNamSinh.performClick(); break;
                            case 3: btnVoiceDienThoai.performClick(); break;
                            case 4: btnVoiceNgheNghiep.performClick(); break;
                            case 5: btnVoiceThuNhap.performClick(); break;
                            case 6: btnVoiceThuNhapKhac.performClick(); break;
                            case 7: btnVoiceDanToc.performClick(); break;
                            case 8: btnVoiceThuongTru.performClick(); break;
                            case 9: btnVoiceDangSong.performClick(); break;
                            case 11: btnVoiceBenhVien.performClick(); break;
                            case 12: btnVoiceChanDoan.performClick(); break;
                            case 13: btnVoiceThoiGian.performClick(); break;
                            case 14: btnVoiceBHYT.performClick(); break;
                            case 15: btnVoiceChiPhi.performClick(); break;
                            case 16: btnVoiceDaDong.performClick(); break;
                            case 17: btnVoiceHoTro.performClick(); break;
                            case 19: {
                                YteActivity.this.finish();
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

    private void sendDataToGoogleSheets() {
        SharedPreferences prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);

        try {
            org.json.JSONObject thongTinChung = new org.json.JSONObject();
            thongTinChung.put("hoten", String.valueOf(prefs.getString("ttcHoTen", "")));
            thongTinChung.put("namsinh", String.valueOf(prefs.getString("ttcNamSinh", "")));
            thongTinChung.put("gioitinh", String.valueOf(prefs.getString("ttcGioiTinh", "")));
            thongTinChung.put("sodienthoai", String.valueOf(prefs.getString("ttcSoDienThoai", "")));
            thongTinChung.put("dantoc", String.valueOf(prefs.getString("ttcDanToc", "")));
            thongTinChung.put("nghenghiep", String.valueOf(prefs.getString("ttcNgheNghiep", "")));
            thongTinChung.put("thunhap", String.valueOf(prefs.getString("ttcThuNhap", "")));
            thongTinChung.put("thunhapkhac", String.valueOf(prefs.getString("ttcThuNhapKhac", "")));
            thongTinChung.put("diachiThuongtru", String.valueOf(prefs.getString("ttcThuongTru", "")));
            thongTinChung.put("diachiHientai", String.valueOf(prefs.getString("ttcHienTai", "")));
            thongTinChung.put("giayxacnhan", String.valueOf(prefs.getString("ttcGiayXacNhan", "")));

            org.json.JSONObject benhNhan = new org.json.JSONObject();
            benhNhan.put("benhvien", String.valueOf(prefs.getString("yteBenhVien", "")));
            benhNhan.put("chandoan", String.valueOf(prefs.getString("yteChanDoan", "")));
            benhNhan.put("thoigian", String.valueOf(prefs.getString("yteThoiGian", "")));
            benhNhan.put("bhyt", String.valueOf(prefs.getString("yteBHYT", "")));
            benhNhan.put("chiphi", String.valueOf(prefs.getString("yteChiPhi", "")));
            benhNhan.put("dadong", String.valueOf(prefs.getString("yteDaDong", "")));
            benhNhan.put("hotro", String.valueOf(prefs.getString("yteHoTro", "")));

            // ----- Gộp tất cả vào JSON chính -----
            org.json.JSONObject mainJson = new org.json.JSONObject();
            mainJson.put("thongTinChung", thongTinChung);
            mainJson.put("benhNhan", benhNhan);

            okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
            okhttp3.MediaType JSON = okhttp3.MediaType.parse("application/json; charset=utf-8");
            okhttp3.RequestBody body = okhttp3.RequestBody.create(JSON, mainJson.toString());

            String scriptUrl = "https://script.google.com/macros/s/AKfycbypQShf5YGXSNeJnYFh29EEvRskzDiA9nLb2QFIa6psKGCQoCNHI7SFW1MNbCkT2XiVXw/exec";

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(scriptUrl)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(okhttp3.Call call, java.io.IOException e) {
                    Log.e("SheetsUpload", "❌ Lỗi gửi dữ liệu: " + e.getMessage(), e);
                    runOnUiThread(() ->
                            Toast.makeText(YteActivity.this, "❌ Không gửi được dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }

                @Override
                public void onResponse(okhttp3.Call call, okhttp3.Response response) throws java.io.IOException {
                    String respBody = response.body() != null ? response.body().string() : "null";
                    Log.i("SheetsUpload", "📩 Phản hồi từ Sheets: " + respBody);
                    runOnUiThread(() ->
                            Toast.makeText(YteActivity.this, "✅ Đã gửi thông tin về Quỹ", Toast.LENGTH_LONG).show()
                    );
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(YteActivity.this, "❌ Lỗi khi tạo JSON", Toast.LENGTH_SHORT).show();
        }
    }


}

