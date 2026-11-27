package cn.edu.sicnu.cs.stu.guolijie.weatherapp.model

import com.google.gson.annotations.SerializedName

/**
 * 天气接口 http://t.weather.itboy.net/api/weather/city/{cityCode} 的返回结构。
 * 只声明用得到的字段，其余字段 Gson 会自动忽略。
 */
data class WeatherResponse(
    val message: String? = null,
    val status: Int = 0,
    val date: String? = null,
    val time: String? = null,
    val cityInfo: CityInfo? = null,
    val data: WeatherData? = null
)

data class CityInfo(
    val city: String? = null,
    val citykey: String? = null,
    val parent: String? = null,
    @SerializedName("updateTime") val updateTime: String? = null
)

data class WeatherData(
    val shidu: String? = null,
    val pm25: Double? = null,
    val pm10: Double? = null,
    val quality: String? = null,
    val wendu: String? = null,
    val ganmao: String? = null,
    val forecast: List<Forecast>? = null,
    val yesterday: Forecast? = null
)

/** 一天（或昨天）的天气，forecast 数组里每一项都是它 */
data class Forecast(
    val date: String? = null,
    val high: String? = null,
    val low: String? = null,
    val ymd: String? = null,
    val week: String? = null,
    val sunrise: String? = null,
    val sunset: String? = null,
    val aqi: Int? = null,
    val fx: String? = null,
    val fl: String? = null,
    val type: String? = null,
    val notice: String? = null
)
