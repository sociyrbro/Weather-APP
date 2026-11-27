package cn.edu.sicnu.cs.stu.guolijie.weatherapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.adapter.CityAdapter
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.data.CityRepository
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.CityEntry
import com.google.android.material.appbar.MaterialToolbar

/**
 * 第一个界面：城市列表。
 * 用一条后台线程读取 res/raw/citycode.json，再用 Gson 解析，解析完回到主线程显示。
 */
class MainActivity : AppCompatActivity() {

    private lateinit var rvCities: RecyclerView
    private lateinit var tvTip: TextView
    private val uiHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applyWindowInsets(findViewById(R.id.root))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        rvCities = findViewById(R.id.rvCities)
        tvTip = findViewById(R.id.tvTip)
        rvCities.layoutManager = LinearLayoutManager(this)
        tvTip.text = getString(R.string.loading_cities)

        loadCitiesInBackground()
    }

    /** 多线程读取本地城市列表 JSON，并用 Gson 解析 */
    private fun loadCitiesInBackground() {
        Thread {
            val entries: List<CityEntry> = try {
                CityRepository.load(this)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
            uiHandler.post { showCities(entries) }
        }.apply { isDaemon = true }.start()
    }

    private fun showCities(entries: List<CityEntry>) {
        val adapter = CityAdapter(entries) { entry -> openDetail(entry) }
        rvCities.adapter = adapter
        tvTip.text = getString(R.string.city_count, entries.size)
    }

    /** 点击城市 -> 进入第二个界面显示天气详情 */
    private fun openDetail(entry: CityEntry) {
        if (entry.code.isEmpty()) return
        startActivity(
            Intent(this, WeatherDetailActivity::class.java)
                .putExtra(WeatherDetailActivity.EXTRA_CITY_CODE, entry.code)
                .putExtra(WeatherDetailActivity.EXTRA_CITY_NAME, entry.name)
        )
    }

    private fun applyWindowInsets(root: View) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
    }
}
