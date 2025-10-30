package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import androidx.core.app.ActivityCompat;
import android.content.pm.PackageManager;

import com.example.myapplication.network.GeminiService;

import java.util.Locale;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class MainActivity extends BaseActivity {

    private Button btnYte, btnChayThan, btnHocBong, btnXeBaBanh, btnCuuTro;
    private boolean loadFirstTime = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 123);
        }

        if(loadFirstTime){
            SharedPreferences prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();

            // Tạo intent để mở IdleVideoActivity
            Intent intent = new Intent(getApplicationContext(), IdleVideoActivity.class);
            intent.putExtra("VideoStartApp", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            // Hiệu ứng fade mượt khi chuyển
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
        }

        setContentView(R.layout.activity_main);

        btnYte = findViewById(R.id.btnYTe);
        btnChayThan = findViewById(R.id.btnChayThan);
        btnHocBong = findViewById(R.id.btnHocBong);
        btnXeBaBanh = findViewById(R.id.btnXeBaBanh);
        btnCuuTro = findViewById(R.id.btnCuuTro);

        // Gửi lời chào ban đầu đến Gemini
        //processSendToGemini("Xin chào");

        // --- CÁC NÚT CHÍNH ---
        btnYte.setOnClickListener(v -> handleButtonClick("Y tế khẩn cấp", YteActivity.class));
        btnChayThan.setOnClickListener(v -> handleButtonClick("Giúp người chạy thận", ChayThanActivity.class));
        btnHocBong.setOnClickListener(v -> handleButtonClick("Học bổng", HocBongActivity.class));
        btnXeBaBanh.setOnClickListener(v -> handleButtonClick("Xe ba bánh", XeBaBanhActivity.class));
        btnCuuTro.setOnClickListener(v -> handleButtonClick("Cứu trợ khẩn cấp", CuuTroActivity.class));



        /*btnHoSoMoi.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();
            Toast.makeText(MainActivity.this, "🆕 Đã tạo hồ sơ mới, dữ liệu cũ đã được xóa", Toast.LENGTH_LONG).show();
        });*/

        //btnGuiHoSo.setOnClickListener(v -> sendDataToGoogleSheets());
    }

    @Override
    protected void onResume() {
        super.onResume();

        startIdleManager();

        if(IdleVideoActivity.flagStartApp){
            IdleVideoActivity.flagStartApp = false;
            processSendToGemini("Xin chào");
        }

    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    /**
     * Xử lý khi nhấn nút: gửi thông tin đến Gemini + đọc phản hồi + mở activity
     */
    private void handleButtonClick(String category, Class<?> activityClass) {
        String msg = "Tôi đang có nhu cầu về " + category;
        Log.i("MainActivity", "📤 Gửi tới Gemini: " + msg);

        if(true){
            stopIdleManager();
            startActivity(new Intent(MainActivity.this, activityClass));
            return;
        }

        GeminiService.INSTANCE.sendMessage(msg, new Function1<String, Unit>() {
            @Override
            public Unit invoke(final String reply) {
                runOnUiThread(() -> {
                    Log.i("MainActivity", "🤖 Phản hồi Gemini: " + reply);

                    // Đọc phản hồi bằng TTS
                    MyApplication app = MyApplication.getInstance();
                    app.speak(reply, new MyApplication.TtsCallback() {
                        @Override
                        public void onStart() { }

                        @Override
                        public void onDone() {
                            // Sau khi AI đọc xong -> chuyển sang Activity tương ứng
                            startActivity(new Intent(MainActivity.this, activityClass));
                        }

                        @Override
                        public void onError() {
                            // Nếu TTS lỗi thì vẫn mở activity
                            startActivity(new Intent(MainActivity.this, activityClass));
                        }
                    });
                });
                return null;
            }
        });
    }

    /**
     * Gửi tin nhắn tới Gemini (ví dụ: lời chào khi mở app)
     */
    private void processSendToGemini(String msg) {
        GeminiService.INSTANCE.sendMessage(msg, new Function1<String, Unit>() {
            @Override
            public Unit invoke(final String reply) {
                runOnUiThread(() -> {
                    Log.i("MainActivity", "🤖 Gemini phản hồi: " + reply);
                    MyApplication.getInstance().speak(reply, null);
                });
                return null;
            }
        });
    }

    /**
     * Gửi dữ liệu hồ sơ lên Google Sheets
     */
    private void sendDataToGoogleSheets() {
        SharedPreferences prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);

        try {
            org.json.JSONObject json = new org.json.JSONObject();
            json.put("hoten", prefs.getString("ttcHoTen", ""));
            json.put("gioitinh", prefs.getString("ttcGioiTinh", ""));
            json.put("namsinh", prefs.getString("ttcNamSinh", ""));
            json.put("sdt", prefs.getString("ttcSoDienThoai", ""));
            json.put("nghenghiep", prefs.getString("ttcNgheNghiep", ""));
            json.put("thunhap", prefs.getString("ttcThuNhap", ""));
            json.put("thunhapkhac", prefs.getString("ttcThuNhapKhac", ""));
            json.put("dantoc", prefs.getString("ttcDanToc", ""));
            json.put("diachiThuongtru", prefs.getString("ttcThuongTru", ""));
            json.put("diachiHientai", prefs.getString("ttcHienTai", ""));
            json.put("giayxacnhan", prefs.getString("ttcGiayXacNhan", ""));

            okhttp3.OkHttpClient client = new okhttp3.OkHttpClient();
            okhttp3.MediaType JSON = okhttp3.MediaType.parse("application/json; charset=utf-8");
            okhttp3.RequestBody body = okhttp3.RequestBody.create(JSON, json.toString());

            String scriptUrl = "https://script.google.com/macros/s/AKfycbwJwfS5ZTu-lpAyVKLy57hwVtG2IpCoXoSjaGatZ5uE92CWdH78gvw41z7nSwYOmK3zuA/exec";

            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(scriptUrl)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(okhttp3.Call call, java.io.IOException e) {
                    Log.e("SheetsUpload", "❌ Lỗi gửi dữ liệu: " + e.getMessage(), e);
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "❌ Không gửi được dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }

                @Override
                public void onResponse(okhttp3.Call call, okhttp3.Response response) throws java.io.IOException {
                    String respBody = response.body() != null ? response.body().string() : "null";
                    Log.i("SheetsUpload", "📩 Phản hồi từ Sheets: " + respBody);
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "✅ Phản hồi từ server: " + respBody, Toast.LENGTH_LONG).show()
                    );
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(MainActivity.this, "❌ Lỗi khi tạo JSON", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveDataToSheet(){
        SharedPreferences prefs = getSharedPreferences("TramLangNghePrefs", MODE_PRIVATE);

        // Tạo nội dung file
        StringBuilder sb = new StringBuilder();
        sb.append("TRẠM LẮNG NGHE - THÔNG TIN HỖ TRỢ\n\n");

        sb.append("I. THÔNG TIN CHUNG\n");
        sb.append("Họ và tên: ").append(prefs.getString("ttcHoTen", "")).append("\n");
        sb.append("Giới tính: ").append(prefs.getString("ttcGioiTinh", "")).append("\n");
        sb.append("Năm sinh: ").append(prefs.getString("ttcNamSinh", "")).append("\n");
        sb.append("Số điện thoại: ").append(prefs.getString("ttcSoDienThoai", "")).append("\n");
        sb.append("Nghề nghiệp: ").append(prefs.getString("ttcNgheNghiep", "")).append("\n");
        sb.append("Thu nhập: ").append(prefs.getString("ttcThuNhap", "")).append("\n");
        sb.append("Thu nhập khác: ").append(prefs.getString("ttcThuNhapKhac", "")).append("\n");
        sb.append("Dân tộc: ").append(prefs.getString("ttcDanToc", "")).append("\n");
        sb.append("Địa chỉ thường trú: ").append(prefs.getString("ttcThuongTru", "")).append("\n");
        sb.append("Địa chỉ đang sinh sống: ").append(prefs.getString("ttcHienTai", "")).append("\n");
        sb.append("Giấy xác nhận: ").append(prefs.getString("ttcGiayXacNhan", "")).append("\n\n");

        sb.append("II. Y TẾ KHẨN CẤP\n");
        sb.append("- Bệnh viện: ").append(prefs.getString("yteBenhVien", "")).append("\n");
        sb.append("- Chẩn đoán: ").append(prefs.getString("yteChanDoan", "")).append("\n");
        sb.append("- Thời gian điều trị: ").append(prefs.getString("yteThoiGian", "")).append("\n");
        sb.append("- BHYT: ").append(prefs.getString("yteBHYT", "")).append("\n");
        sb.append("- Chi phí điều trị: ").append(prefs.getString("yteChiPhi", "")).append("\n");
        sb.append("- Đã đóng: ").append(prefs.getString("yteDaDong", "")).append("\n");
        sb.append("- Cần hỗ trợ: ").append(prefs.getString("yteHoTro", "")).append("\n\n");

        sb.append("III. GIÚP NGƯỜI CHẠY THẬN\n");
        sb.append("- Bệnh viện: ").append(prefs.getString("chaythanBenhVien", "")).append("\n");
        sb.append("- Số năm: ").append(prefs.getString("chaythanSoNam", "")).append("\n");
        sb.append("- Thời gian chạy thận: ").append(prefs.getString("chaythanThoiGianCa", "")).append("\n");
        sb.append("- Bệnh lý khác: ").append(prefs.getString("chaythanBenhLyKhac", "")).append("\n");
        sb.append("- Di chuyển: ").append(prefs.getString("chaythanDiChuyen", "")).append("\n");
        sb.append("- Chi phí BV: ").append(prefs.getString("chaythanChiPhiBV", "")).append("\n");
        sb.append("- Thuốc ngoài: ").append(prefs.getString("chaythanThuocNgoai", "")).append("\n");
        sb.append("- Ăn ở, đi lại: ").append(prefs.getString("chaythanAnO", "")).append("\n");
        sb.append("- Trợ cấp: ").append(prefs.getString("chaythanTroCap", "")).append("\n\n");

        sb.append("IV. HỌC BỔNG\n");
        sb.append("- Trường học: ").append(prefs.getString("hocbongTruong", "")).append("\n");
        sb.append("- Kết quả học tập: ").append(prefs.getString("hocbongKetQua", "")).append("\n");
        sb.append("- Học phí: ").append(prefs.getString("hocbongHocPhi", "")).append("\n");
        sb.append("- Miễn giảm: ").append(prefs.getString("hocbongMienGiam", "")).append("\n");
        sb.append("- Nghề cha mẹ: ").append(prefs.getString("hocbongNgheChaMe", "")).append("\n");
        sb.append("- Gia đình chi trả: ").append(prefs.getString("hocbongChiTra", "")).append("\n\n");

        sb.append("V. XE BA BÁNH\n");
        sb.append("- Khuyết tật: ").append(prefs.getString("xebabanhKhuyetTat", "")).append("\n");
        sb.append("- Công việc: ").append(prefs.getString("xebabanhCongViec", "")).append("\n");
        sb.append("- Thu nhập: ").append(prefs.getString("xebabanhThuNhap", "")).append("\n");
        sb.append("- Phương tiện: ").append(prefs.getString("xebabanhPhuongTien", "")).append("\n");
        sb.append("- Quãng đường: ").append(prefs.getString("xebabanhQuangDuong", "")).append("\n");
        sb.append("- Lý do: ").append(prefs.getString("xebabanhLyDo", "")).append("\n\n");

        sb.append("VI. CỨU TRỢ KHẨN CẤP\n");
        sb.append("- Khu vực: ").append(prefs.getString("cuutroKhuVuc", "")).append("\n");
        sb.append("- Số người/hộ: ").append(prefs.getString("cuutroSoNguoi", "")).append("\n");
        sb.append("- Nhu cầu: ").append(prefs.getString("cuutroNhuCau", "")).append("\n");
        sb.append("- Đường xá: ").append(prefs.getString("cuutroDuongXa", "")).append("\n");
        sb.append("- Liên lạc: ").append(prefs.getString("cuutroLienLac", "")).append("\n");

        String fileName = "TramLangNghe_HoSo_"+System.currentTimeMillis()+".txt";

        // Ghi ra file
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                // Android 10+ (API 29 trở lên)
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/plain");
                values.put(android.provider.MediaStore.Downloads.RELATIVE_PATH, "Download/Documents");

                android.net.Uri uri = getContentResolver().insert(
                        android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

                if (uri != null) {
                    java.io.OutputStream outputStream = getContentResolver().openOutputStream(uri);
                    outputStream.write(sb.toString().getBytes());
                    outputStream.close();
                    Toast.makeText(MainActivity.this, "📁 Hồ sơ đã lưu vào Download/Documents", Toast.LENGTH_LONG).show();
                }
            } else {
                // Android 9 trở xuống
                java.io.File dir = new java.io.File(android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS), "Documents");
                if (!dir.exists()) dir.mkdirs();
                java.io.File file = new java.io.File(dir, fileName);
                java.io.FileOutputStream fos = new java.io.FileOutputStream(file);
                fos.write(sb.toString().getBytes());
                fos.close();
                Toast.makeText(MainActivity.this, "📁 Hồ sơ đã lưu: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(MainActivity.this, "❌ Lỗi khi lưu hồ sơ", Toast.LENGTH_SHORT).show();
        }

    }

}
