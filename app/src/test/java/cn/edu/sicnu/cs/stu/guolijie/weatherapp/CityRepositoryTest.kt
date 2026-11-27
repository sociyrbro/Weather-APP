package cn.edu.sicnu.cs.stu.guolijie.weatherapp

import cn.edu.sicnu.cs.stu.guolijie.weatherapp.data.CityRepository
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.CityCode
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 城市列表层级计算的单元测试：省(0) -> 市(1) -> 区县(2)，没有代码的非省级条目要被丢弃。
 */
class CityRepositoryTest {

    private fun city(id: Int, pid: Int, code: String?, name: String) =
        CityCode(id = id, pid = pid, cityCode = code, cityName = name)

    @Test
    fun buildEntries_computesThreeLevels() {
        val codes = listOf(
            city(1, 0, "", "广东"),
            city(5, 1, "101280101", "广州"),
            city(100, 5, "101280103", "从化")
        )
        val entries = CityRepository.buildEntries(codes)

        assertEquals(3, entries.size)
        assertEquals(0, entries[0].level)
        assertEquals(1, entries[1].level)
        assertEquals(2, entries[2].level)
        assertEquals("101280103", entries[2].code)
    }

    @Test
    fun buildEntries_dropsCityWithoutCode() {
        val codes = listOf(
            city(1, 0, "", "广东"),
            city(2, 1, "", "没有代码的市"),
            city(3, 1, "101280601", "深圳")
        )
        val entries = CityRepository.buildEntries(codes)

        assertEquals(2, entries.size)
        assertEquals("广东", entries[0].name)
        assertEquals("深圳", entries[1].name)
    }

    @Test
    fun buildEntries_ignoresBlankName() {
        val codes = listOf(
            city(1, 0, "", "广东"),
            city(2, 1, "101280101", "   ")
        )
        assertEquals(1, CityRepository.buildEntries(codes).size)
    }
}
