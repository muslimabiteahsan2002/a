package com.muslima.myapplicationatten.item

import android.annotation.SuppressLint
import android.content.Context
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.muslima.myapplicationatten.databinding.ClassItemBinding

class ClassAdapter(private val context: Context, private val listener: MyClassListener) :
    ListAdapter<ClassItem, ClassAdapter.ClassViewHolder>(comparator),
    View.OnCreateContextMenuListener {
    private var long = 0

    class ClassViewHolder(val binding: ClassItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ClassViewHolder {
        return ClassViewHolder(
            ClassItemBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: ClassViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {
        getItem(position).let { item ->
            holder.binding.classNameItemTv.text = item.getClassName()
            holder.binding.subNameItemTv.text = item.getSubjectName()
            holder.itemView.setOnClickListener { listener.showALLStudent(position) }
            holder.itemView.setOnLongClickListener {
                long = position
                false
            }

            holder.itemView.setOnCreateContextMenuListener(this)
        }
    }

    override fun onCreateContextMenu(
        p0: ContextMenu?,
        p1: View?,
        p2: ContextMenu.ContextMenuInfo?
    ) {
        p0!!.add(long, 0, 0, "edit")
        p0.add(long, 1, 0, "delete")
    }

    companion object {
        val comparator = object : DiffUtil.ItemCallback<ClassItem>() {
            override fun areItemsTheSame(oldItem: ClassItem, newItem: ClassItem): Boolean {
                // Compare unique ID
                return oldItem == newItem
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: ClassItem, newItem: ClassItem): Boolean {
                // Compare contents
                return oldItem == newItem
            }
        }
    }
}