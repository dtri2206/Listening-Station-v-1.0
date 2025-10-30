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
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.network.GeminiService;
import java.util.ArrayList;
import java.util.Locale;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class ThongTinChungActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH = 1002;

    private EditText etHoTen, etNamSinh, etDienThoai, etNgheNghiep,
            etThuNhap, etThuNhapKhac, etDanToc, etThuongTru, etDangSong;
    private RadioGroup rgGioiTinh, rgGiayXacNhan;
    private RadioButton rbNam, rbNu, rbKhac, rbNgheo, rbCanNgheo, rbKhoKhan, rbKhongCo;
    private Button btnHoanTatThongTin, btnGioiTinh, btnGiayXacNhan;
    private ImageButton btnVoiceHoTen, btnVoiceNamSinh, btnVoiceDienThoai, btnVoiceNgheNghiep,
            btnVoiceThuNhap, btnVoiceThuNhapKhac, btnVoiceDanToc, btnVoiceThuongTru, btnVoiceDangSong;
    private EditText currentField;
    private boolean isListening = false;

    private LinearLayout chatPopup;
    private TextView tvChatLog;
    private ScrollView chatScrollView;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_tin_chung);

        prefs = getSharedPreferences("TramLangNghe", MODE_PRIVATE);
        initViews();
        createChatPopup();
        setVoiceListeners();

        btnHoanTatThongTin.setOnClickListener(new View.OnClickListener() {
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

        simulateCodingData();

        loadData();
    }

    // TODO TEST DATA
    private void simulateCodingData(){
        setClickListenerSimulate(etHoTen, 1, "Trương Hoàng Minh");
        setClickListenerSimulate(etNamSinh, 3, "1989");
        setClickListenerSimulate(etDienThoai, 4, "0386557355");
        setClickListenerSimulate(etNgheNghiep, 5, "Kỹ Sư");
        setClickListenerSimulate(etThuNhap, 6, "5 triệu");
        setClickListenerSimulate(etThuNhapKhac, 7, "Không có");
        setClickListenerSimulate(etDanToc, 8, "Kinh");
        setClickListenerSimulate(etThuongTru, 9, "Abcd phường Gia Định thành phố Hồ Chí Minh");
        setClickListenerSimulate(etDangSong, 10, "1234 phường Gia Định thành phố Hồ Chí Minh");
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
    }

    private void setVoiceListener(final ImageButton button, final EditText field) {
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isListening) {
                    Toast.makeText(ThongTinChungActivity.this, "🌿 Đang lắng nghe, vui lòng chờ...", Toast.LENGTH_SHORT).show();
                    return;
                }
                currentField = field;
                startMicBlink(button);
                startSpeechToText(button);
            }
        });
    }

    private void startSpeechToText(final ImageButton micButton) {
        isListening = true;
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Mời bạn nói...");

        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Thiết bị không hỗ trợ nhận giọng nói", Toast.LENGTH_SHORT).show();
            stopMicBlink(micButton);
            isListening = false;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        stopAllMicBlink();
        isListening = false;

        if (requestCode == REQUEST_CODE_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty() && currentField != null) {
                String spokenText = result.get(0);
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
                processSendToGemini(idxAction, spokenText);
            }
        }
    }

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

    private void appendChat(final String text) {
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

    private void startMicBlink(ImageButton mic) {
        mic.startAnimation(createBlinkAnimation());
        mic.setColorFilter(Color.RED);
    }

    private void stopMicBlink(ImageButton mic) {
        mic.clearAnimation();
        mic.clearColorFilter();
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
                "📄 Giấy xác nhận: " + xacNhanStr + "\n" +
                "💚 Em xin phép lưu lại thông tin này để đội ngũ Trạm Lắng Nghe có thể hiểu và hỗ trợ anh/chị tốt hơn ạ.";

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Tóm tắt thông tin")
                .setMessage(summary)
                .setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                dialogInterface.dismiss();
                sendDataToGoogleSheets(); // ✅ Gửi dữ liệu
                processSendToGemini(12, ""); // Tiếp tục chat Gemini
            }
        })

                .setNegativeButton("Chỉnh lại", null)
                .show();

    }

    private void processSendToGemini(int idxMessage, String msgServer){
        String msg = msgServer;
        if(msg.isEmpty()){
            switch (idxMessage){
                case 0: msg = "Tôi muốn điền thông tin cá nhân"; break;
                case 12: msg = "Xác nhận thông tin đã đúng"; break;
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
                            case 12: {
                                ThongTinChungActivity.this.finish();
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
        try {
            String url = "https://script.google.com/macros/s/AKfycbyLWn-tQMnGd48PQGCQUGDLpnfIZWGWpL4Qqc0tf1TvBn3zZPeZ1jzOixyi7XgZ5StpmA/exec"; // 🔗 thay bằng URL thật của bạn

            JSONObject data = new JSONObject();
            data.put("hoTen", etHoTen.getText().toString());
            data.put("namSinh", etNamSinh.getText().toString());
            data.put("dienThoai", etDienThoai.getText().toString());
            data.put("ngheNghiep", etNgheNghiep.getText().toString());
            data.put("thuNhap", etThuNhap.getText().toString());
            data.put("thuNhapKhac", etThuNhapKhac.getText().toString());
            data.put("danToc", etDanToc.getText().toString());
            data.put("thuongTru", etThuongTru.getText().toString());
            data.put("hienTai", etDangSong.getText().toString());

            int gioiTinhId = rgGioiTinh.getCheckedRadioButtonId();
            if (gioiTinhId != -1) {
                RadioButton rb = findViewById(gioiTinhId);
                data.put("gioiTinh", rb.getText().toString());
            }

            int xacNhanId = rgGiayXacNhan.getCheckedRadioButtonId();
            if (xacNhanId != -1) {
                RadioButton rb = findViewById(xacNhanId);
                data.put("giayXacNhan", rb.getText().toString());
            }

            OkHttpClient client = new OkHttpClient();
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(data.toString(), JSON);
            Request request = new Request.Builder().url(url).post(body).build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(ThongTinChungActivity.this, "❌ Gửi thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    runOnUiThread(() ->
                            Toast.makeText(ThongTinChungActivity.this, "✅ Đã gửi lên Google Sheets!", Toast.LENGTH_SHORT).show()
                    );
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi tạo JSON: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

}

