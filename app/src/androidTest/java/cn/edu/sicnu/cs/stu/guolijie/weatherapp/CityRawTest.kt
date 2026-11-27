package cn.edu.sicnu.cs.stu.guolijie.weatherapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.data.CityRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 真机测试：citycode.json 能被读出来并用 Gson 解析成城市列表。
 */
@RunWith(AndroidJUnit4::class)
class CityRawTest {

    @Test
    fun packageName_isCorrect() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("cn.edu.sicnu.cs.stu.guolijie.weatherapp", context.packageName)
    }

    @Test
    fun citycodeJson_canBeParsed() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entries = CityRepository.load(context)
        assertTrue("城市数量应大于 2000，实际 ${entries.size}", entries.size > 2000)
        assertTrue(entries.any { it.name == "北京" })
    }
}
