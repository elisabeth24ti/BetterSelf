package com.example.betterself.profile

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.R
import com.example.betterself.databinding.ItemMoodDayBinding

// day = null artinya kotak kosong (sebelum tanggal 1)
data class DayCell(
    val day: Int?,
    val mood: String?,
    val isToday: Boolean
)

class MoodCalendarAdapter(
    private var items: List<DayCell>
) : RecyclerView.Adapter<MoodCalendarAdapter.DayViewHolder>() {

    inner class DayViewHolder(val binding: ItemMoodDayBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemMoodDayBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.binding.apply {
            tvDay.text = item.day?.toString() ?: ""

            // Hari ini: angka biru & tebal
            if (item.isToday) {
                tvDay.setTextColor(ContextCompat.getColor(context, R.color.btn_blue))
                tvDay.setTypeface(null, Typeface.BOLD)
            } else {
                tvDay.setTextColor(ContextCompat.getColor(context, R.color.text_gray))
                tvDay.setTypeface(null, Typeface.NORMAL)
            }

            // Pilih ikon sesuai mood jurnal di tanggal itu
            val icon = when (item.mood) {
                "Fantastic" -> R.drawable.ic_mood_fantastic
                "Great" -> R.drawable.ic_mood_great
                "Okay" -> R.drawable.ic_mood_okay
                "Not Good" -> R.drawable.ic_mood_not_good
                "Sad" -> R.drawable.ic_mood_sad
                else -> null
            }
            if (icon != null) {
                ivMoodDay.setImageResource(icon)
                ivMoodDay.visibility = View.VISIBLE
            } else {
                ivMoodDay.visibility = View.INVISIBLE
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<DayCell>) {
        items = newItems
        notifyDataSetChanged()
    }
}