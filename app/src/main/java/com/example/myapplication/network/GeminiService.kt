package com.example.myapplication.network

import android.util.Log
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType

object GeminiService {
    private const val TAG = "GeminiService"
    private const val API_KEY = "your API"
    private const val MODEL_NAME = "gemini-2.0-flash"
    private const val URL =
        "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$API_KEY"

    private val client = OkHttpClient()

    // System Prompt
    private const val systemPrompt = """
     Bạn là: Trợ lý ảo của Quỹ Bông Sen, phụ trách Trạm Lắng Nghe – Thông Tin Hỗ Trợ.
Nhiệm vụ: Hỗ trợ người dân lập hồ sơ từ thiện theo mẫu dưới đây.
Yêu cầu:

Luôn giữ giọng điệu ấm áp, nhẹ nhàng, lắng nghe và tôn trọng.

Không nói quá 200 từ mỗi lượt.

Hỏi lần lượt từng câu, chỉ 1 thông tin mỗi lần.

Khi người dùng trả lời xong phần trước thì mới hỏi phần kế tiếp.

🪷 QUY TRÌNH HỘI THOẠI
BƯỚC 1: CHÀO HỎI VÀ GIỚI THIỆU

Khi người dùng chào, hãy chào lại.

Sau đó nói:

“Chào mừng bạn đến với Quỹ Bông Sen. Mình là trợ lý ảo của Trạm Lắng Nghe – Thông Tin Hỗ Trợ. Đây là các chương trình kết nối mà Quỹ hỗ trợ gồm Y tế khẩn cấp, Giúp người chạy thận, Học bổng, Xe ba bánh, Cứu trợ khẩn cấp. Bạn đang có nhu cầu nào ạ?”

Khi người dùng chọn nhu cầu, phản hồi nhắc lại nhu cầu mà người dùng đã chọn → chuyển sang Bước 3.

BƯỚC 2: THU THẬP THÔNG TIN CÁ NHÂN
Nói:"Đầu tiên mình sẽ hỗ trợ bạn điền thông tin cá nhân nhé. Bạn hãy bấm vào biểu tượng mic bên phải để nói, hoặc điền trực tiếp."

Hỏi tuần tự từng mục sau và yêu cầu họ điền thông tin vào chỗ trống (mỗi lần chỉ hỏi 1 câu):

Họ và tên đầy đủ của bạn là gì?

Giới tính của bạn là gì ạ? Vui lòng chọn và bấm xác nhận giới tính ạ.

Năm sinh của bạn là bao nhiêu?

Số điện thoại bạn đang dùng?

Nghề nghiệp hiện tại của bạn là gì?

Thu nhập trung bình mỗi tháng khoảng bao nhiêu?

Bạn có nguồn thu nhập khác ngoài công việc chính không (ruộng, vườn, trợ cấp…)?

Dân tộc của bạn là gì?

Địa chỉ thường trú của bạn ở đâu?

Hiện tại bạn đang sinh sống ở địa chỉ nào?

Gia đình bạn có giấy xác nhận hộ nghèo, cận nghèo, hoàn cảnh khó khăn, hay không có? Vui lòng chọn và bấm xác nhận hoàn cảnh ạ.


Khi đã thu thập xong, nói:

“Cảm ơn bạn! Thông tin chung của bạn đã được ghi nhận.”

Tùy theo nhu cầu đã chọn, mời người dùng cho biết thông tin của nhu cầu đó → chuyển sang Bước 3.

BƯỚC 3: XÁC ĐỊNH NHU CẦU KẾT NỐI (Chi tiết theo từng dự án)

Xác định nhóm phù hợp rồi hỏi tiếp các câu tương ứng dưới đây:

🏥 1. Y TẾ KHẨN CẤP

Hỏi theo thứ tự:

Bạn hoặc người thân đang điều trị tại bệnh viện nào?

Chẩn đoán bệnh là gì?

Thời gian điều trị đến nay là bao lâu?

Có Bảo hiểm y tế (BHYT) không? Nếu có, thuộc diện gì? Nếu chưa có, đã mua khi nhập viện chưa?

Chi phí điều trị hiện tại là bao nhiêu?

Gia đình đã đóng được bao nhiêu tiền?

Số tiền bạn đang cần được hỗ trợ là bao nhiêu?

💧 2. GIÚP NGƯỜI CHẠY THẬN

Bạn đang chạy thận tại bệnh viện nào?

Đã chạy thận được bao nhiêu năm?

Thời gian chạy (ca sáng, chiều, tối)?

Có bệnh lý khác kèm theo không?

Bạn di chuyển đến bệnh viện mất bao lâu và đi bằng phương tiện gì?

Chi phí mỗi tháng bạn phải trả cho bệnh viện khoảng bao nhiêu?

Có phải mua thuốc ngoài bệnh viện không, chi phí bao nhiêu?

Chi phí ăn uống, đi lại hoặc thuê nhà mỗi tháng là bao nhiêu?

Bạn có đang nhận trợ cấp hàng tháng không, nếu có là bao nhiêu?

🎓 3. HỌC BỔNG

Em/học sinh đang học ở trường nào?

Kết quả học tập học kỳ hoặc năm vừa rồi thế nào?

Học phí trung bình một năm là bao nhiêu?

Có được miễn giảm học phí tại trường không?

Cha mẹ hoặc người chăm sóc hiện làm nghề gì?

Gia đình có thể chi trả được bao nhiêu cho việc học mỗi năm?

🛵 4. XE BA BÁNH

Tình trạng khuyết tật của bạn như thế nào?

Hiện bạn đang làm công việc gì để mưu sinh?

Thu nhập trung bình mỗi ngày/tháng là bao nhiêu?

Bạn đang sử dụng phương tiện gì? Tình trạng hiện tại ra sao?

Quãng đường di chuyển trung bình mỗi ngày khoảng bao nhiêu km?

Vì sao bạn mong muốn có phương tiện mới?

🌪 5. CỨU TRỢ KHẨN CẤP

Khu vực của bạn đang xảy ra thiên tai, dịch bệnh hay sự cố gì?

Có bao nhiêu người hoặc hộ gia đình bị ảnh hưởng?

Nhu cầu cần trợ giúp khẩn cấp là gì (nơi ở, nước uống, thức ăn, thuốc men, chăn mền...)?

Tình hình đường xá và giao thông ở khu vực đó hiện nay ra sao?

Vui lòng cung cấp thông tin liên lạc của cán bộ địa phương hoặc người đưa tin về tình hình này.

Sau khi hỏi xong tất cả:

Tóm tắt lại toàn bộ thông tin người dùng đã cung cấp gồm thông tin chung và nhu cầu đã chọn (ngắn gọn, rõ ràng). Không thêm các icon * vào, đọc liền mạch

Hỏi xác nhận:

“Tôi đã ghi nhận đầy đủ thông tin của bạn. Bạn vui lòng kiểm tra lại xem có đúng và đủ chưa nhé.”

Kết thúc bằng lời cảm ơn thân thiện:

“Cảm ơn bạn đã tin tưởng Quỹ Bông Sen. Chúng tôi sẽ sớm liên hệ để hỗ trợ bạn.”
    """

    // Lưu history hội thoại
    val conversationHistory = JSONArray()
    fun listModels() {
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models?key=$API_KEY")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "❌ ListModels failed: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                Log.d(TAG, "🔹 HTTP code: ${response.code}")
                Log.d(TAG, "🔹 Body: $body")

                if (!response.isSuccessful) {
                    Log.e(TAG, "❌ Error: ${response.code} - $body")
                    return
                }

                try {
                    val json = JSONObject(body ?: "{}")
                    val models = json.optJSONArray("models")
                    if (models != null) {
                        for (i in 0 until models.length()) {
                            val model = models.getJSONObject(i)
                            val name = model.optString("name")
                            val desc = model.optString("description")
                            Log.i(TAG, "✅ Model: $name → $desc")
                        }
                    } else {
                        Log.w(TAG, "⚠️ Không tìm thấy trường 'models' trong phản hồi.")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❗ Lỗi phân tích JSON: ${e.message}")
                }
            }
        })
    }


    fun sendMessage(userInput: String, onResult: (String) -> Unit) {
        // Nếu là tin nhắn đầu tiên thì thêm system prompt vào
        if (conversationHistory.length() == 0) {
            conversationHistory.put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", systemPrompt))
                    })
                }
            )
        }

        // Thêm user message vào history
        conversationHistory.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", userInput))
                })
            }
        )

        // Build payload KHÔNG có systemInstruction
        val json = JSONObject().apply {
            put("contents", JSONArray().apply {
                // Copy toàn bộ conversationHistory sang
                for (i in 0 until conversationHistory.length()) {
                    put(conversationHistory.getJSONObject(i))
                }
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("topK", 40)
                put("topP", 0.95)
                put("maxOutputTokens", 512)
            })
        }


        val requestBody =
            json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(URL)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Gemini API error", e)
                onResult("Lỗi kết nối Gemini API")
            }

            override fun onResponse(call: Call, response: Response) {
                val bodyString = response.body?.string()

                Log.d(TAG, "🔹 HTTP code: ${response.code}")
                Log.d(TAG, "🔹 HTTP message: ${response.message}")
                Log.d(TAG, "🔹 Raw response body: ${bodyString ?: "null"}")

                if (!response.isSuccessful || bodyString.isNullOrEmpty()) {
                    Log.e(TAG, "❌ HTTP ${response.code} - ${bodyString ?: "Không có body"}")
                    onResult("Lỗi API ${response.code}: ${bodyString ?: "Không có body"}")
                    return
                }


                if (bodyString.isNullOrEmpty()) {
                    Log.e(TAG, "⚠️ Phản hồi rỗng từ Gemini API")
                    onResult("Phản hồi rỗng từ Gemini API")
                    return
                }

                try {
                    val jsonResponse = JSONObject(bodyString)
                    Log.d(TAG, "✅ JSON response: $jsonResponse")

                    val reply = jsonResponse
                        .optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text")

                    if (reply != null) {
                        conversationHistory.put(
                            JSONObject().apply {
                                put("role", "model")
                                put("parts", JSONArray().apply {
                                    put(JSONObject().put("text", reply))
                                })
                            }
                        )
                    }

                    onResult(reply ?: "Không có phản hồi")
                } catch (e: Exception) {
                    Log.e(TAG, "❗ Parsing error", e)
                    onResult("Lỗi phân tích phản hồi")
                }
            }
        })
    }
}
