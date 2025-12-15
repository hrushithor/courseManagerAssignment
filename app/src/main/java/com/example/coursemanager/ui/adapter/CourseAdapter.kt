package com.example.coursemanager.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.coursemanager.data.local.entities.CourseEntity
import com.example.coursemanager.databinding.ItemCourseBinding

class CourseAdapter(val onClick: (CourseEntity) -> Unit) :
    ListAdapter<CourseEntity, CourseAdapter.VH>(Diff()) {

    class Diff : DiffUtil.ItemCallback<CourseEntity>() {
        override fun areItemsTheSame(oldItem: CourseEntity, newItem: CourseEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CourseEntity, newItem: CourseEntity) = oldItem == newItem
    }

    inner class VH(private val b: ItemCourseBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: CourseEntity) {
            b.tvTitle.text = item.title
            b.tvDescription.text = item.description
            b.tvCategory.text = item.categoryName
            b.tvScore.text = "Score: ${item.score}"
            b.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}