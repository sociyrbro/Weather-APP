package cn.edu.sicnu.cs.stu.guolijie.weatherapp.net

import com.android.volley.DefaultRetryPolicy
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.HttpHeaderParser
import com.android.volley.toolbox.StringRequest
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.WeatherResponse
import com.google.gson.Gson

/**
 * 用 Volley 访问天气接口，用 Gson 解析 JSON。
 */
object WeatherApi {

    private const val BASE_URL = "http://t.weather.itboy.net/api/weather/city/"

    fun request(
        queue: RequestQueue,
        cityCode: String,
        onSuccess: (WeatherResponse) -> Unit,
        onError: (String) -> Unit
    ) {
        val request = object : StringRequest(
            Request.Method.GET,
            BASE_URL + cityCode,
            { body ->
                try {
                    val response = Gson().fromJson(body, WeatherResponse::class.java)
                    if (response != null && response.status == 200) {
                        onSuccess(response)
                    } else {
                        onError(response?.message ?: "接口返回异常")
                    }
                } catch (e: Exception) {
                    onError("JSON 解析失败：${e.message}")
                }
            },
            { error -> onError(describe(error)) }
        ) {
            /**
             * 这个接口的响应头没有声明 charset，Volley 默认按 ISO-8859-1 解码，
             * 中文会变成乱码，所以这里强制用 UTF-8 解析。
             */
            override fun parseNetworkResponse(response: NetworkResponse?): Response<String> {
                val text = String(response?.data ?: ByteArray(0), Charsets.UTF_8)
                return Response.success(text, HttpHeaderParser.parseCacheHeaders(response))
            }
        }
        request.retryPolicy = DefaultRetryPolicy(8000, 1, 1.0f)
        queue.add(request)
    }

    private fun describe(error: VolleyError): String = when (error) {
        is com.android.volley.TimeoutError -> "请求超时，请检查网络"
        is com.android.volley.NoConnectionError -> "没有网络连接"
        is com.android.volley.ServerError -> "服务器错误（${error.networkResponse?.statusCode}）"
        else -> error.message ?: "网络请求失败"
    }
}
