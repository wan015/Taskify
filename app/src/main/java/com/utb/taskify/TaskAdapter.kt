package com.utb.taskify

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskLongClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private var taskList = emptyList<Task>()

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvCourse: TextView = itemView.findViewById(R.id.tvCourse)
        val tvDeadline: TextView = itemView.findViewById(R.id.tvDeadline)
        val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)
        val viewPriorityIndicator: View = itemView.findViewById(R.id.viewPriorityIndicator)
        val tvHintStatus: TextView = itemView.findViewById(R.id.tvHintStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val currentTask = taskList[position]
        holder.tvTitle.text = currentTask.title
        holder.tvCourse.text = "Mata Kuliah: ${currentTask.course}"
        holder.tvDeadline.text = "🗓️ Batas: ${currentTask.deadline}"
        holder.tvPriority.text = currentTask.priority

        // Pewarnaan Dinamis Modern Berdasarkan Tingkat Prioritas
        when (currentTask.priority) {
            "Tinggi" -> {
                holder.viewPriorityIndicator.setBackgroundColor(Color.parseColor("#EF4444")) // Merah pastel
                holder.tvPriority.setBackgroundColor(Color.parseColor("#EF4444"))
            }
            "Sedang" -> {
                holder.viewPriorityIndicator.setBackgroundColor(Color.parseColor("#F59E0B")) // Oranye pastel
                holder.tvPriority.setBackgroundColor(Color.parseColor("#F59E0B"))
            }
            "Rendah" -> {
                holder.viewPriorityIndicator.setBackgroundColor(Color.parseColor("#10B981")) // Hijau pastel
                holder.tvPriority.setBackgroundColor(Color.parseColor("#10B981"))
            }
        }

        // LOGIKA UPDATE STATUS: Efek Visual Coretan Jika Tugas Selesai (isCompleted == true)
        if (currentTask.isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvTitle.setTextColor(Color.parseColor("#9CA3AF")) // Abu-abu pudar
            holder.tvHintStatus.text = "✅ Tugas Selesai! (Ketuk lagi untuk batalkan)"
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvTitle.setTextColor(Color.parseColor("#212121"))
            holder.tvHintStatus.text = "💡 Ketuk untuk Selesai • Tahan untuk Hapus"
        }

        // Sekali Ketuk -> Jalankan Aksi Update Status (Selesai / Belum Selesai)
        holder.itemView.setOnClickListener {
            onTaskClick(currentTask)
        }

        // Tahan Lama -> Jalankan Aksi Delete Data
        holder.itemView.setOnLongClickListener {
            onTaskLongClick(currentTask)
            true
        }
    }

    override fun getItemCount(): Int = taskList.size

    fun setData(tasks: List<Task>) {
        this.taskList = tasks
        notifyDataSetChanged()
    }
}