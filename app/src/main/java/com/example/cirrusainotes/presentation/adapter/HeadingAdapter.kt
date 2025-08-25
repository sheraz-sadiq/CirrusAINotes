package com.example.cirrusainotes.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cirrusainotes.R
import com.example.cirrusainotes.model.Heading
import com.example.cirrusainotes.model.SubItem

// Sealed class for different types of items displayed
sealed class DisplayItem {
    data class HeadingDisplay(val heading: Heading) : DisplayItem()
    data class SubItemDisplay(val subItem: SubItem, val level: Int) : DisplayItem()
    object DividerDisplay : DisplayItem()
}

class HeadingAdapter(private val headings: List<Heading>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_HEADING = 0
        private const val VIEW_TYPE_SUBITEM = 1
        private const val VIEW_TYPE_DIVIDER = 2

        // Base left padding for subitems (in dp)
        private const val BASE_INDENT_DP = 16
    }

    private val displayList = mutableListOf<DisplayItem>()

    init {
        for (heading in headings) {
            displayList.add(DisplayItem.HeadingDisplay(heading))
            addSubItemsToDisplayList(heading.items, level = 1)
        }
    }

    // Recursively flatten subitems and add dividers after each group
    private fun addSubItemsToDisplayList(subItems: List<SubItem>, level: Int) {
        for (item in subItems) {
            displayList.add(DisplayItem.SubItemDisplay(item, level))
            if (item.children.isNotEmpty()) {
                addSubItemsToDisplayList(item.children, level + 1)
            }
        }
        // Add divider after all subitems of this group
        if (subItems.isNotEmpty()) {
            displayList.add(DisplayItem.DividerDisplay)
        }
    }

    override fun getItemViewType(position: Int): Int = when (displayList[position]) {
        is DisplayItem.HeadingDisplay -> VIEW_TYPE_HEADING
        is DisplayItem.SubItemDisplay -> VIEW_TYPE_SUBITEM
        is DisplayItem.DividerDisplay -> VIEW_TYPE_DIVIDER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADING -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_heading, parent, false)
                HeadingViewHolder(view)
            }
            VIEW_TYPE_SUBITEM -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_subitem, parent, false)
                SubItemViewHolder(view)
            }
            VIEW_TYPE_DIVIDER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_divider, parent, false)
                DividerViewHolder(view)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = displayList[position]) {
            is DisplayItem.HeadingDisplay -> if (holder is HeadingViewHolder) holder.bind(item.heading)
            is DisplayItem.SubItemDisplay -> if (holder is SubItemViewHolder) holder.bind(item.subItem, item.level)
            is DisplayItem.DividerDisplay -> {
                // nothing to bind for divider
            }
        }
    }

    override fun getItemCount(): Int = displayList.size

    // ViewHolder for headings
    class HeadingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val headingTextView: TextView = itemView.findViewById(R.id.headingTitle)
        fun bind(heading: Heading) {
            headingTextView.text = heading.title
        }
    }

    // ViewHolder for subitems
    class SubItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val keyTextView: TextView = itemView.findViewById(R.id.subItemKey)
        private val colonTextView: TextView = itemView.findViewById(R.id.colonTextView)
        private val valueTextView: TextView = itemView.findViewById(R.id.subItemValue)

        fun bind(subItem: SubItem, level: Int) {
            keyTextView.text = subItem.key
            valueTextView.text = subItem.value

            // Show/hide key and colon accordingly
            val showKey = subItem.key.isNotBlank()
            keyTextView.visibility = if (showKey) View.VISIBLE else View.GONE
            colonTextView.visibility = if (showKey) View.VISIBLE else View.GONE

            // Indent based on level (convert dp to px)
            val paddingLeftDp = BASE_INDENT_DP * level
            val scale = itemView.context.resources.displayMetrics.density
            val paddingLeftPx = (paddingLeftDp * scale).toInt()

            itemView.setPadding(paddingLeftPx, itemView.paddingTop, itemView.paddingRight, itemView.paddingBottom)
        }
    }

    // ViewHolder for divider (just a view)
    class DividerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}
