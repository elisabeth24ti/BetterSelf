package com.example.betterself.discover.layanan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.betterself.R
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.Kota
import com.example.betterself.data.model.TempatLayanan
import com.example.betterself.databinding.FragmentCariLayananBinding
import kotlinx.coroutines.launch

// Tab "Cari Layanan": pilih kota -> daftar tempat layanan (klinik, RS, praktik mandiri)
class CariLayananFragment : Fragment() {

    private var _binding: FragmentCariLayananBinding? = null
    private val binding get() = _binding!!

    private lateinit var tempatAdapter: TempatLayananAdapter
    private var daftarKota: List<Kota> = emptyList()
    private var semuaTempat: List<TempatLayanan> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCariLayananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tempatAdapter = TempatLayananAdapter { tempat -> bukaTempatLayanan(tempat) }
        binding.rvTempatLayanan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTempatLayanan.adapter = tempatAdapter

        // Pilih kota dari dropdown -> simpan pilihan, lalu muat tempat layanan
        binding.actKota.setOnItemClickListener { _, _, position, _ ->
            val kota = daftarKota[position]
            simpanKotaTerakhir(kota.id)
            muatTempatLayanan(kota)
        }

        // Filter jenis tempat (tanpa memanggil API lagi)
        binding.chipGroupJenis.setOnCheckedStateChangeListener { _, _ ->
            tampilkanTempat()
        }

        muatKota()
    }

    private fun muatKota() {
        tampilkanLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                daftarKota = RetrofitClient.service.getKota(RetrofitClient.API_KEY)
                if (_binding == null) return@launch

                val namaKota = daftarKota.map { it.nama }
                binding.actKota.setAdapter(
                    ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, namaKota)
                )

                // Pakai kota terakhir yang dipilih, jika belum ada pakai kota pertama
                val idTersimpan = prefs().getLong(KEY_KOTA_TERAKHIR, -1L)
                val kotaAwal = daftarKota.find { it.id == idTersimpan } ?: daftarKota.firstOrNull()
                if (kotaAwal == null) {
                    tampilkanPesan("Data kota belum tersedia.")
                    return@launch
                }
                binding.actKota.setText(kotaAwal.nama, false)
                muatTempatLayanan(kotaAwal)
            } catch (e: Exception) {
                if (_binding != null) tampilkanPesan("Gagal memuat data. Periksa koneksi internet.")
            }
        }
    }

    private fun muatTempatLayanan(kota: Kota) {
        tampilkanLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                semuaTempat = RetrofitClient.service.getTempatLayanan(
                    RetrofitClient.API_KEY,
                    "eq.${kota.id}"
                )
                if (_binding == null) return@launch
                tampilkanTempat()
            } catch (e: Exception) {
                if (_binding != null) tampilkanPesan("Gagal memuat tempat layanan.")
            }
        }
    }

    // Terapkan filter chip jenis lalu tampilkan ke RecyclerView
    private fun tampilkanTempat() {
        val jenis = when (binding.chipGroupJenis.checkedChipId) {
            R.id.chipJenisKlinik -> "Klinik"
            R.id.chipJenisRumahSakit -> "Rumah Sakit"
            R.id.chipJenisPraktik -> "Praktik Mandiri"
            else -> null
        }
        val hasil = if (jenis == null) semuaTempat else semuaTempat.filter { it.jenis == jenis }

        tampilkanLoading(false)
        tempatAdapter.updateData(hasil)
        binding.tvKosongLayanan.text = "Belum ada tempat layanan untuk pilihan ini."
        binding.tvKosongLayanan.isVisible = hasil.isEmpty()
    }

    private fun bukaTempatLayanan(tempat: TempatLayanan) {
        val intent = Intent(requireContext(), TempatLayananActivity::class.java).apply {
            putExtra(TempatLayananActivity.EXTRA_ID, tempat.id)
            putExtra(TempatLayananActivity.EXTRA_NAMA, tempat.nama)
            putExtra(TempatLayananActivity.EXTRA_JENIS, tempat.jenis)
            putExtra(TempatLayananActivity.EXTRA_ALAMAT, tempat.alamat)
            putExtra(TempatLayananActivity.EXTRA_JAM, tempat.jamOperasional)
        }
        startActivity(intent)
    }

    private fun tampilkanLoading(loading: Boolean) {
        binding.progressLayanan.isVisible = loading
        binding.rvTempatLayanan.isVisible = !loading
        if (loading) binding.tvKosongLayanan.isVisible = false
    }

    private fun tampilkanPesan(pesan: String) {
        tampilkanLoading(false)
        tempatAdapter.updateData(emptyList())
        binding.tvKosongLayanan.text = pesan
        binding.tvKosongLayanan.isVisible = true
    }

    private fun prefs() =
        requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)

    private fun simpanKotaTerakhir(idKota: Long) {
        prefs().edit().putLong(KEY_KOTA_TERAKHIR, idKota).apply()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_KOTA_TERAKHIR = "kota_terakhir"
    }
}
