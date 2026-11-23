package com.example.luthfi_tib.reflection

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.luthfi_tib.R
import com.example.luthfi_tib.data.entity.ReflectionEntity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.luthfi_tib.databinding.ItemReflectionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReflectionAdapter(
    private var listData: List<ReflectionEntity>,
    private val onDelete: (ReflectionEntity) -> Unit
) : RecyclerView.Adapter<ReflectionAdapter.RiwayatViewHolder>() {

    inner class RiwayatViewHolder(val binding: ItemReflectionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val binding = ItemReflectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RiwayatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val item = listData[position]
        val formatter = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())
        val formattedTime = formatter.format(Date(item.createdAt))

        val colorRes = when (item.mood) {
            "Fantastic", "Great" -> R.color.card_cyan
            "Okay" -> R.color.btn_blue
            else -> R.color.card_yellow_dark
        }

        holder.binding.apply {
            tvMoodBadge.text = "Mood: ${item.mood}"
            tvJudulRiwayat.text = item.title
            tvWaktuRiwayat.text = formattedTime
            tvCatatanRiwayat.text = item.content
            viewIndikator.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, colorRes)
            )

            btnDelete.setOnClickListener {
                MaterialAlertDialogBuilder(holder.itemView.context)
                    .setTitle("Hapus Refleksi")
                    .setMessage("Yakin ingin menghapus catatan \"${item.title}\"?")
                    .setPositiveButton("Ya") { _, _ -> onDelete(item) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    override fun getItemCount(): Int = listData.size

    fun updateData(dataBaru: List<ReflectionEntity>) {
        listData = dataBaru
        notifyDataSetChanged()
    }
}