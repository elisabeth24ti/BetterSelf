package com.example.betterself.discover.layanan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.R
import com.example.betterself.data.model.SlotJadwal
import com.example.betterself.databinding.ItemSlotJadwalBinding
import com.example.betterself.util.Format
import java.time.LocalDate
import java.time.LocalTime

// Grid jam praktik. Tiga keadaan: tersedia, terisi (dipesan orang lain), lewat (jam hari ini yang sudah lewat)
class SlotJadwalAdapter(
    private val onPilih: (SlotJadwal) -> Unit
) : RecyclerView.Adapter<SlotJadwalAdapter.SlotViewHolder>() {

    private val items = mutableListOf<SlotJadwal>()
    private var idDipilih: Long? = null

    inner class SlotViewHolder(val binding: ItemSlotJadwalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val binding = ItemSlotJadwalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SlotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val lewat = sudahLewat(item)
        val dipilih = item.id == idDipilih

        holder.binding.apply {
            tvJamSlot.text = Format.jam(item.jamMulai)

            // Selalu isi semua kondisi (termasuk else) karena view di-daur ulang RecyclerView
            when {
                item.terisi -> {
                    tvStatusSlot.text = "Terisi"
                    cardSlot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.slot_terisi))
                    cardSlot.strokeColor = ContextCompat.getColor(context, R.color.slot_terisi)
                    tvJamSlot.setTextColor(ContextCompat.getColor(context, R.color.text_gray))
                }
                lewat -> {
                    tvStatusSlot.text = "Lewat"
                    cardSlot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.slot_terisi))
                    cardSlot.strokeColor = ContextCompat.getColor(context, R.color.slot_terisi)
                    tvJamSlot.setTextColor(ContextCompat.getColor(context, R.color.text_gray))
                }
                dipilih -> {
                    tvStatusSlot.text = "Dipilih"
                    cardSlot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.btn_blue))
                    cardSlot.strokeColor = ContextCompat.getColor(context, R.color.btn_blue)
                    tvJamSlot.setTextColor(ContextCompat.getColor(context, R.color.white))
                }
                else -> {
                    tvStatusSlot.text = "Tersedia"
                    cardSlot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.card_dark))
                    cardSlot.strokeColor = ContextCompat.getColor(context, R.color.text_gray)
                    tvJamSlot.setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }

            val bisa = bisaDipilih(item)
            cardSlot.isEnabled = bisa
            cardSlot.setOnClickListener { if (bisa) onPilih(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(dataBaru: List<SlotJadwal>) {
        items.clear()
        items.addAll(dataBaru)
        notifyDataSetChanged()
    }

    fun setDipilih(idSlot: Long?) {
        idDipilih = idSlot
        notifyDataSetChanged()
    }

    fun bisaDipilih(slot: SlotJadwal): Boolean = !slot.terisi && !sudahLewat(slot)

    // Jam hari ini yang sudah lewat tidak bisa dipesan
    private fun sudahLewat(slot: SlotJadwal): Boolean {
        val tanggal = LocalDate.parse(slot.tanggal)
        val hariIni = LocalDate.now()
        return tanggal.isBefore(hariIni) ||
                (tanggal == hariIni && !LocalTime.parse(slot.jamMulai).isAfter(LocalTime.now()))
    }
}
