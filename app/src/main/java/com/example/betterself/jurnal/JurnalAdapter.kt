package com.example.betterself.jurnal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.R
import com.example.betterself.data.entity.JurnalEntity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.betterself.databinding.ItemJurnalBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JurnalAdapter(
    private var listData: List<JurnalEntity>,
    private val onClick: (JurnalEntity) -> Unit,
    private val onDelete: (JurnalEntity) -> Unit
) : RecyclerView.Adapter<JurnalAdapter.JurnalViewHolder>() {

    inner class JurnalViewHolder(val binding: ItemJurnalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JurnalViewHolder {
        val binding = ItemJurnalBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return JurnalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JurnalViewHolder, position: Int) {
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

            // Klik kartu -> buka form dalam mode edit
            root.setOnClickListener { onClick(item) }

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

    fun updateData(dataBaru: List<JurnalEntity>) {
        listData = dataBaru
        notifyDataSetChanged()
    }
}