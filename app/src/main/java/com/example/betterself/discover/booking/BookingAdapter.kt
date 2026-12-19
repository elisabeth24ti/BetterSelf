package com.example.betterself.discover.booking

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.data.model.BookingDetail
import com.example.betterself.databinding.ItemBookingBinding
import com.example.betterself.util.Format

class BookingAdapter(
    private val onClick: (BookingDetail) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    private val items = mutableListOf<BookingDetail>()

    inner class BookingViewHolder(val binding: ItemBookingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemBookingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val status = item.statusTampil()

        holder.binding.apply {
            tvKodeBooking.text = item.kodeBooking()
            tvStatusBooking.text = status
            tvStatusBooking.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, Format.warnaStatus(status)))
            tvPsikologBooking.text = "${item.namaPsikolog}, ${item.gelar}"
            tvTempatBooking.text = item.namaTempat
            tvJadwalBooking.text = "${Format.tanggalPanjang(item.tanggal)} · " +
                    Format.rentangJam(item.jamMulai, item.jamSelesai)
            root.setOnClickListener { onClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(dataBaru: List<BookingDetail>) {
        items.clear()
        items.addAll(dataBaru)
        notifyDataSetChanged()
    }
}
