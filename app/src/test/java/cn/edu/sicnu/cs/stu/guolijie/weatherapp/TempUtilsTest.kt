package cn.edu.sicnu.cs.stu.guolijie.weatherapp

import cn.edu.sicnu.cs.stu.guolijie.weatherapp.util.TempUtils
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 温度字符串整理的单元测试。
 */
class TempUtilsTest {

    @Test
    fun clean_removesHighLowPrefix() {
        assertEquals("9℃", TempUtils.clean("高温 9℃"))
        assertEquals("0℃", TempUtils.clean("低温 0℃"))
    }

    @Test
    fun clean_nullBecomesPlaceholder() {
        assertEquals("--", TempUtils.clean(null))
    }

    @Test
    fun range_combinesLowAndHigh() {
        assertEquals("0℃ ~ 9℃", TempUtils.range("低温 0℃", "高温 9℃"))
    }
}
