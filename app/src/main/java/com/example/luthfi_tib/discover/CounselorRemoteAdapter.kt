package com.example.luthfi_tib.discover

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.luthfi_tib.data.model.CounselorItem
import com.example.luthfi_tib.databinding.ItemCounselorBinding

class CounselorRemoteAdapter(
    private val onBookClick: (CounselorItem) -> Unit
) : RecyclerView.Adapter<CounselorRemoteAdapter.CounselorViewHolder>() {

    private val items = mutableListOf<CounselorItem>()

    inner class CounselorViewHolder(val binding: ItemCounselorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CounselorViewHolder {
        val binding = ItemCounselorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CounselorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CounselorViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvNamaKonselor.text = item.namaKonselor
        holder.binding.tvJarakLokasi.text = item.jarakLokasi
        holder.binding.tvSpesialisasi.text = item.spesialisasi
        holder.binding.tvLokasiPraktik.text = item.lokasiPraktik
        holder.binding.tvBiayaSesi.text = "Rp ${item.biayaSesi} / sesi"
        holder.binding.btnPesanSesi.setOnClickListener { onBookClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newList: List<CounselorItem>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}