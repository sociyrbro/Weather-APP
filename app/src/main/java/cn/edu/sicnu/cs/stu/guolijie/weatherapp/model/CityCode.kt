package cn.edu.sicnu.cs.stu.guolijie.weatherapp.model

import com.google.gson.annotations.SerializedName

/**
 * citycode.json 里的一条记录。字段名用 @SerializedName 映射成驼峰，交给 Gson 自动填充。
 */
data class CityCode(
    val id: Int = 0,
    val pid: Int = 0,
    @SerializedName("city_code") val cityCode: String? = null,
    @SerializedName("city_name") val cityName: String? = null,
    @SerializedName("post_code") val postCode: String? = null,
    @SerializedName("area_code") val areaCode: String? = null,
    val ctime: String? = null
)

/**
 * 界面上真正显示的一行：名称 + 城市代码 + 层级（0=省，1=市，2=区县）。
 * 省级只作为分组标题，没有城市代码。
 */
data class CityEntry(
    val name: String,
    val code: String,
    val level: Int
)
