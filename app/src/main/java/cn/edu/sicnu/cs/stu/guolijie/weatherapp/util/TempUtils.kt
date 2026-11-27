package cn.edu.sicnu.cs.stu.guolijie.weatherapp.util

/**
 * 接口里的温度是「高温 9℃」「低温 0℃」这种字符串，显示前统一整理成「0℃ ~ 9℃」。
 */
object TempUtils {

    fun clean(value: String?): String =
        value?.replace("高温", "")?.replace("低温", "")?.trim().orEmpty().ifEmpty { "--" }

    fun range(low: String?, high: String?): String = "${clean(low)} ~ ${clean(high)}"
}
