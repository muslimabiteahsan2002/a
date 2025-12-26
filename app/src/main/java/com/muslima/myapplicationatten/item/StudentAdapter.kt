package com.muslima.myapplicationatten.item

import android.annotation.SuppressLint
import android.content.Context
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.muslima.myapplicationatten.R
import com.muslima.myapplicationatten.databinding.StudentItemBinding

@Suppress("DEPRECATION")
class StudentAdapter(private val context: Context, private val listener: StudentClickListener) :
    ListAdapter<StudentItem, StudentAdapter.StudentViewHolder>(comparator),
    View.OnCreateContextMenuListener {
    private var long = -1
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StudentViewHolder {
        return StudentViewHolder(
            StudentItemBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: StudentViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {
        getItem(position).let { item ->
            holder.binding.rollTv.text = "${item.getRoll()}"
            holder.binding.nameTv.text = item.getName()
            holder.binding.statusTv.text = item.getStatus()
            holder.binding.studentCardView.setBackgroundColor(getColor(item.getStatus()))
            holder.itemView.setOnClickListener {
                holder.binding.statusTv.text = item.getStatus()
                holder.binding.studentCardView.setBackgroundColor(getColor(item.getStatus()))
                listener.showAllStatus(holder.adapterPosition)
            }
            holder.itemView.setOnLongClickListener {
                long = position
                false
            }

            holder.itemView.setOnCreateContextMenuListener(this)
        }
    }

    private fun getColor(status: String): Int {
        return when (status) {
            "P" -> ContextCompat.getColor(context, R.color.present)
            "A" -> ContextCompat.getColor(context, R.color.absent)
            else -> ContextCompat.getColor(context, R.color.white)
        }
    }

    override fun onCreateContextMenu(
        p0: ContextMenu?,
        p1: View?,
        p2: ContextMenu.ContextMenuInfo?
    ) {
        p0?.add(long, 0, 0, "Edit")
        p0?.add(long, 1, 0, "Delete")
    }

    class StudentViewHolder(val binding: StudentItemBinding) : RecyclerView.ViewHolder(binding.root)
    companion object {
        val comparator = object : DiffUtil.ItemCallback<StudentItem>() {
            override fun areItemsTheSame(
                oldItem: StudentItem,
                newItem: StudentItem
            ): Boolean {
                return oldItem == newItem
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(
                oldItem: StudentItem,
                newItem: StudentItem
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}