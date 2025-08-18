package com.example.team_project.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.team_project.databinding.ItemSearchBinding
import com.example.team_project.domain.SearchItem

class SearchAdapter(
    private val onClick: (SearchItem) -> Unit
) : ListAdapter<SearchItem, SearchAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<SearchItem>() {
        override fun areItemsTheSame(oldItem: SearchItem, newItem: SearchItem) = oldItem.targetCode == newItem.targetCode
        override fun areContentsTheSame(oldItem: SearchItem, newItem: SearchItem) = oldItem == newItem
    }

    inner class VH(private val b: ItemSearchBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: SearchItem) {
            b.tvWord.text = item.word
            b.tvPos.text = item.pos ?: ""
            b.tvDef.text = item.definition ?: ""
            b.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchAdapter.VH {
        val binding = ItemSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

}
