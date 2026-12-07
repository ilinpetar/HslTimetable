package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.data.ChoiceList
import java.util.Locale

/** Checkbox list with type-to-filter, editing the [working] selection in place. */
internal class SearchableChoiceAdapter(
    private val context: Context,
    private val choices: ChoiceList,
    private val working: MutableSet<String>,
    private val countView: TextView,
) : RecyclerView.Adapter<SearchableChoiceAdapter.Holder>() {

    private val lowerLabels = List(choices.size) { choices.label(it).lowercase(Locale.ROOT) }
    private var visible = IntArray(0)

    fun filter(query: String) {
        val q = query.trim().lowercase(Locale.ROOT)
        // selected items first so they are easy to find and untick
        val (selected, others) = lowerLabels.indices
            .filter { q.isEmpty() || q in lowerLabels[it] }
            .partition { choices.value(it) in working }
        visible = (selected + others).toIntArray()
        notifyDataSetChanged()
        updateCount()
    }

    fun clearAll() {
        working.clear()
        notifyDataSetChanged()
        updateCount()
    }

    private fun updateCount() {
        countView.text = if (working.isEmpty()) {
            context.getString(R.string.none_selected)
        } else {
            context.getString(R.string.selected_count, working.size)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_searchable_choice, parent, false) as CheckBox)

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val index = visible[position]
        val value = choices.value(index)
        holder.box.setOnCheckedChangeListener(null)
        holder.box.text = choices.label(index)
        holder.box.isChecked = value in working
        holder.box.setOnCheckedChangeListener { _, checked ->
            if (checked) working += value else working -= value
            updateCount()
        }
    }

    override fun getItemCount() = visible.size

    class Holder(val box: CheckBox) : RecyclerView.ViewHolder(box)
}
