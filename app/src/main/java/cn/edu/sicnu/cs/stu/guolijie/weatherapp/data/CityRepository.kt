package cn.edu.sicnu.cs.stu.guolijie.weatherapp.data

import android.content.Context
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.R
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.CityCode
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.CityEntry
import com.google.gson.Gson

/**
 * 城市列表数据源：读取 res/raw/citycode.json，用 Gson 解析，
 * 再按 pid 关系整理成「省 -> 市 -> 区县」的层级列表，供列表显示。
 */
object CityRepository {

    /** 读取 raw 里的 json 文本（要求：用多线程调用它，见 MainActivity） */
    fun readRaw(context: Context, rawId: Int = R.raw.citycode): String =
        context.resources.openRawResource(rawId).bufferedReader().use { it.readText() }

    /** 读文件 + Gson 解析 + 整理层级，整体放在子线程里执行 */
    fun load(context: Context): List<CityEntry> {
        val json = readRaw(context)
        val codes = Gson().fromJson(json, Array<CityCode>::class.java)?.toList().orEmpty()
        return buildEntries(codes)
    }

    /**
     * 把扁平的城市表整理成有层级、且「子条目紧跟父条目」的列表：
     * pid = 0 是省（层级 0），省下面的市是层级 1，市下面的区县是层级 2。
     * 没有 city_code 的条目查不了天气，直接丢弃（省级除外，省要留着当分组标题）。
     */
    fun buildEntries(codes: List<CityCode>): List<CityEntry> {
        val byParent = codes.groupBy { it.pid }
        val entries = mutableListOf<CityEntry>()

        fun visit(parentId: Int, level: Int) {
            byParent[parentId]?.forEach { code ->
                val name = code.cityName?.trim().orEmpty()
                val cityCode = code.cityCode?.trim().orEmpty()
                if (name.isNotEmpty() && (level == 0 || cityCode.isNotEmpty())) {
                    entries.add(CityEntry(name, cityCode, level))
                }
                visit(code.id, level + 1)
            }
        }

        visit(0, 0)
        return entries
    }
}
