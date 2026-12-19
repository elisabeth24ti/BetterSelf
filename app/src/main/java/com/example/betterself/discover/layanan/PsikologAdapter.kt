package com.example.betterself.discover.layanan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.data.model.Psikolog
import com.example.betterself.databinding.ItemPsikologBinding
import com.example.betterself.util.Format

class PsikologAdapter(
    private val onLihatJadwal: (Psikolog) -> Unit
) : RecyclerView.Adapter<PsikologAdapter.PsikologViewHolder>() {

    private val items = mutableListOf<Psikolog>()

    inner class PsikologViewHolder(val binding: ItemPsikologBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PsikologViewHolder {
        val binding = ItemPsikologBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PsikologViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PsikologViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            tvNamaPsikolog.text = "${item.nama}, ${item.gelar}"
            tvSpesialisasi.text = item.spesialisasi
            tvPengalaman.text = "${item.pengalamanTahun} tahun pengalaman"
            tvBiaya.text = "${Format.rupiah(item.biaya)} / sesi"
            btnLihatJadwal.setOnClickListener { onLihatJadwal(item) }
            root.setOnClickListener { onLihatJadwal(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(dataBaru: List<Psikolog>) {
        items.clear()
        items.addAll(dataBaru)
        notifyDataSetChanged()
    }
}
