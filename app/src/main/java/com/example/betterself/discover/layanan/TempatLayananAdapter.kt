package com.example.betterself.discover.layanan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.betterself.data.model.TempatLayanan
import com.example.betterself.databinding.ItemTempatLayananBinding

class TempatLayananAdapter(
    private val onClick: (TempatLayanan) -> Unit
) : RecyclerView.Adapter<TempatLayananAdapter.TempatViewHolder>() {

    private val items = mutableListOf<TempatLayanan>()

    inner class TempatViewHolder(val binding: ItemTempatLayananBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TempatViewHolder {
        val binding = ItemTempatLayananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TempatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TempatViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            tvJenisTempat.text = item.jenis
            tvNamaTempat.text = item.nama
            tvAlamatTempat.text = item.alamat
            tvJamTempat.text = item.jamOperasional ?: ""
            tvJamTempat.isVisible = !item.jamOperasional.isNullOrBlank()
            root.setOnClickListener { onClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(dataBaru: List<TempatLayanan>) {
        items.clear()
        items.addAll(dataBaru)
        notifyDataSetChanged()
    }
}
