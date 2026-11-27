package cn.edu.sicnu.cs.stu.guolijie.weatherapp.adapter

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.R
import cn.edu.sicnu.cs.stu.guolijie.weatherapp.model.CityEntry

/**
 * 城市列表适配器：省级条目当分组标题（加底色、不可点击），
 * 市和区县按层级缩进，点击后进入天气详情页。
 */
class CityAdapter(
    private val items: List<CityEntry>,
    private val onCityClick: (CityEntry) -> Unit
) : RecyclerView.Adapter<CityAdapter.CityHolder>() {

    class CityHolder(view: View) : RecyclerView.ViewHolder(view) {
        val spacer: View = view.findViewById(R.id.spacer)
        val tvName: TextView = view.findViewById(R.id.tvCityName)
        val tvCode: TextView = view.findViewById(R.id.tvCode)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityHolder =
        CityHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_city, parent, false))

    override fun onBindViewHolder(holder: CityHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val density = context.resources.displayMetrics.density

        // 按层级缩进：省 0dp，市 18dp，区县 36dp
        holder.spacer.layoutParams = holder.spacer.layoutParams.also {
            it.width = ((item.level * 18) * density).toInt()
        }
        holder.tvName.text = item.name

        val isHeader = item.code.isEmpty()
        if (item.level == 0) {
            holder.tvName.setTypeface(null, Typeface.BOLD)
        } else {
            holder.tvName.setTypeface(null, Typeface.NORMAL)
        }
        if (isHeader) {
            holder.tvCode.text = ""
            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.level1_bg))
            holder.itemView.isClickable = false
            holder.itemView.setOnClickListener(null)
        } else {
            holder.tvCode.text = item.code
            holder.itemView.setBackgroundColor(
                ContextCompat.getColor(context, android.R.color.transparent)
            )
            holder.itemView.isClickable = true
            holder.itemView.setOnClickListener { onCityClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}
