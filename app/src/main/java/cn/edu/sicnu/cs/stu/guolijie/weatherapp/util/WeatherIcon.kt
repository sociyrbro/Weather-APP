package cn.edu.sicnu.cs.stu.guolijie.weatherapp.util

import cn.edu.sicnu.cs.stu.guolijie.weatherapp.R

/**
 * 把接口返回的天气现象（晴、多云、阴、小雨、雪、雷阵雨…）映射到帮助文件夹里的 6 张图标。
 */
object WeatherIcon {

    fun iconOf(type: String?): Int {
        val text = type ?: return R.drawable.weather_cloud
        return when {
            text.contains("雷") -> R.drawable.weather_thunder
            text.contains("雪") || text.contains("冰雹") -> R.drawable.weather_snow
            text.contains("雨") -> R.drawable.weather_rain
            text.contains("多云") -> R.drawable.weather_mcloud
            text.contains("晴") -> R.drawable.weather_sun
            text.contains("阴") || text.contains("云") || text.contains("霾") -> R.drawable.weather_cloud
            else -> R.drawable.weather_cloud
        }
    }
}
