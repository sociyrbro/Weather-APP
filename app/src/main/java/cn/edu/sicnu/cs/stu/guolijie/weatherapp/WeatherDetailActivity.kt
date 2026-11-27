package cn.edu.sicnu.cs.stu.guolijie.weatherapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.Forecast
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.WeatherResponse
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.net.WeatherApi
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.util.TempUtils
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.util.WeatherIcon
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

/**
 * 第二个界面：某个城市的天气详情。
 * 用 Volley 请求天气接口，Gson 解析后把当前天气、未来天气、昨天天气显示出来。
 */
class WeatherDetailActivity : AppCompatActivity() {

    private lateinit var queue: RequestQueue
    private lateinit var tvCity: TextView
    private lateinit var tvUpdate: TextView
    private lateinit var tvWendu: TextView
    private lateinit var tvType: TextView
    private lateinit var ivMainIcon: ImageView
    private lateinit var tvShidu: TextView
    private lateinit var tvQuality: TextView
    private lateinit var tvPm25: TextView
    private lateinit var tvWind: TextView
    private lateinit var tvGanmao: TextView
    private lateinit var forecastContainer: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var btnRetry: MaterialButton

    private var cityCode: String = ""
    private var cityName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather_detail)
        applyWindowInsets(findViewById(R.id.detailRoot))

        cityCode = intent.getStringExtra(EXTRA_CITY_CODE).orEmpty()
        cityName = intent.getStringExtra(EXTRA_CITY_NAME).orEmpty()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = cityName.ifEmpty { getString(R.string.title_detail) }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        tvCity = findViewById(R.id.tvCity)
        tvUpdate = findViewById(R.id.tvUpdate)
        tvWendu = findViewById(R.id.tvWendu)
        tvType = findViewById(R.id.tvType)
        ivMainIcon = findViewById(R.id.ivMainIcon)
        tvShidu = findViewById(R.id.tvShidu)
        tvQuality = findViewById(R.id.tvQuality)
        tvPm25 = findViewById(R.id.tvPm25)
        tvWind = findViewById(R.id.tvWind)
        tvGanmao = findViewById(R.id.tvGanmao)
        forecastContainer = findViewById(R.id.forecastContainer)
        tvError = findViewById(R.id.tvError)
        btnRetry = findViewById(R.id.btnRetry)

        queue = Volley.newRequestQueue(this)
        btnRetry.setOnClickListener { loadWeather() }
        tvCity.text = cityName
        loadWeather()
    }

    /** 用 Volley 请求 + Gson 解析天气数据 */
    private fun loadWeather() {
        if (cityCode.isEmpty()) {
            showError("缺少城市代码")
            return
        }
        tvError.visibility = View.GONE
        btnRetry.visibility = View.GONE
        tvUpdate.text = getString(R.string.loading_weather)
        WeatherApi.request(
            queue,
            cityCode,
            onSuccess = { response -> bindWeather(response) },
            onError = { message -> showError(message) }
        )
    }

    private fun bindWeather(response: WeatherResponse) {
        val data = response.data ?: run { showError("没有天气数据"); return }
        val info = response.cityInfo

        tvCity.text = info?.city ?: cityName
        tvUpdate.text = getString(R.string.update_time) + "：" + (info?.updateTime ?: "--")
        tvWendu.text = (data.wendu ?: "--") + "℃"
        val today = data.forecast?.firstOrNull()
        tvType.text = today?.type ?: data.quality ?: ""
        ivMainIcon.setImageResource(WeatherIcon.iconOf(today?.type))

        tvShidu.text = getString(R.string.humidity) + "：" + (data.shidu ?: "--")
        tvQuality.text = getString(R.string.quality) + "：" + (data.quality ?: "--")
        tvPm25.text = getString(R.string.pm25) + "：" + (data.pm25?.toInt()?.toString() ?: "--")
        tvWind.text = getString(R.string.wind) + "：" +
            ((today?.fx ?: "") + " " + (today?.fl ?: "")).trim()
        tvGanmao.text = data.ganmao ?: ""

        forecastContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        data.forecast?.forEach { forecast ->
            forecastContainer.addView(buildForecastRow(inflater, forecast))
        }

        data.yesterday?.let { yesterday ->
            val row = buildForecastRow(inflater, yesterday, prefix = getString(R.string.yesterday_title))
            forecastContainer.addView(row)
        }
    }

    private fun buildForecastRow(
        inflater: LayoutInflater,
        forecast: Forecast,
        prefix: String? = null
    ): View {
        val row = inflater.inflate(R.layout.item_forecast, forecastContainer, false)
        row.findViewById<TextView>(R.id.tvWeek).text =
            prefix ?: (forecast.week ?: forecast.date ?: "")
        row.findViewById<TextView>(R.id.tvType).text = forecast.type ?: ""
        row.findViewById<TextView>(R.id.tvTemp).text =
            TempUtils.range(forecast.low, forecast.high)
        row.findViewById<TextView>(R.id.tvWind).text =
            ((forecast.fx ?: "") + " " + (forecast.fl ?: "")).trim()
        row.findViewById<ImageView>(R.id.ivIcon)
            .setImageResource(WeatherIcon.iconOf(forecast.type))
        return row
    }

    private fun showError(message: String) {
        tvError.text = getString(R.string.load_failed, message)
        tvError.visibility = View.VISIBLE
        btnRetry.visibility = View.VISIBLE
        tvUpdate.text = ""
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

    override fun onDestroy() {
        queue.cancelAll { true }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_CITY_CODE = "extra_city_code"
        const val EXTRA_CITY_NAME = "extra_city_name"
    }
}
