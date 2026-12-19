package com.example.betterself.discover

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.data.model.CounselingBooking
import com.example.betterself.databinding.ItemBookingChatBinding

class BookingChatAdapter(
    private val onEditChat: (CounselingBooking) -> Unit,
    private val onDelete: (CounselingBooking) -> Unit
) : RecyclerView.Adapter<BookingChatAdapter.BookingViewHolder>() {

    private val items = mutableListOf<CounselingBooking>()

    inner class BookingViewHolder(val binding: ItemBookingChatBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemBookingChatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvBookingKonselor.text = item.namaKonselor
        holder.binding.tvBookingPasien.text = "Pasien: ${item.namaPasien}"
        holder.binding.tvStatusPembayaran.text = "Status: ${item.statusPembayaran}"
        holder.binding.tvJadwalPertemuan.text = "Jadwal: ${item.jadwalPertemuan}"
        holder.binding.tvPesanKoordinasi.text = "Chat: ${item.pesanKoordinasi}"

        holder.binding.btnEditChat.setOnClickListener { onEditChat(item) }
        holder.binding.btnDeleteBooking.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newList: List<CounselingBooking>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}