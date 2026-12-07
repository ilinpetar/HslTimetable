package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.model.Mode
import com.google.android.material.color.MaterialColors

/** One card per stop; the departures inside a card are plain rows (at most ~10 per stop). */
class DepartureAdapter : ListAdapter<StopCard, DepartureAdapter.Holder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_stop_card, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val card = getItem(position)
        val view = holder.itemView
        view.findViewById<TextView>(R.id.stopName).text = card.name
        view.findViewById<TextView>(R.id.stopCode).apply {
            text = card.code
            isVisible = card.code.isNotEmpty()
        }

        val lines = holder.lines
        val count = card.lines.size
        while (lines.childCount > count) {
            lines.removeViewAt(lines.childCount - 1)
        }
        while (lines.childCount < count) {
            LayoutInflater.from(lines.context).inflate(R.layout.item_departure, lines, true)
        }
        card.lines.forEachIndexed { i, line -> bindLine(lines.getChildAt(i), line) }
        holder.noDepartures.isVisible = count == 0
    }

    private fun bindLine(view: View, line: DepartureLine) {
        val context = view.context
        val route = view.findViewById<TextView>(R.id.route)
        route.text = line.route
        ViewCompat.setBackgroundTintList(route, ColorStateList.valueOf(context.getColor(colorFor(line.mode))))

        view.findViewById<TextView>(R.id.headsign).text = line.headsign

        view.findViewById<TextView>(R.id.time).apply {
            text = if (line.minutes == 0L) context.getString(R.string.time_now) else context.getString(R.string.time_minutes, line.minutes)
            setTextColor(
                if (line.urgent) context.getColor(R.color.departure_soon)
                else MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurface)
            )
        }

        view.findViewById<TextView>(R.id.clock).text = line.clock
        view.findViewById<View>(R.id.liveDot).isVisible = line.live
    }

    @ColorRes
    private fun colorFor(mode: Mode) = when (mode) {
        Mode.BUS -> R.color.mode_bus
        Mode.TRAM -> R.color.mode_tram
        Mode.METRO -> R.color.mode_metro
        Mode.TRAIN -> R.color.mode_train
        Mode.FERRY -> R.color.mode_ferry
        Mode.OTHER -> R.color.mode_other
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val lines: ViewGroup = view.findViewById(R.id.lines)
        val noDepartures: View = view.findViewById(R.id.noDepartures)
    }

    private object Diff : DiffUtil.ItemCallback<StopCard>() {
        override fun areItemsTheSame(a: StopCard, b: StopCard) = a.stopId == b.stopId
        override fun areContentsTheSame(a: StopCard, b: StopCard) = a == b
    }
}
