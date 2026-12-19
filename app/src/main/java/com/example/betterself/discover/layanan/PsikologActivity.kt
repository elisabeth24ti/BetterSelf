package com.example.betterself.discover.layanan

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.betterself.R
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.SlotJadwal
import com.example.betterself.databinding.ActivityPsikologBinding
import com.example.betterself.discover.booking.BookingFormActivity
import com.example.betterself.util.Format
import com.example.betterself.util.terapkanInsetSistem
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import java.time.LocalDate

// Profil psikolog + pilih tanggal (7 hari ke depan) + pilih jam yang masih kosong
class PsikologActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPsikologBinding
    private lateinit var slotAdapter: SlotJadwalAdapter

    private var psikologId = 0L
    private var namaPsikolog = ""
    private var namaTempat = ""
    private var biaya = 0

    private var tanggalDipilih: LocalDate = LocalDate.now()
    private var slotDipilih: SlotJadwal? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPsikologBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.terapkanInsetSistem()

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Data psikolog dari TempatLayananActivity
        psikologId = intent.getLongExtra(EXTRA_ID, 0L)
        namaPsikolog = intent.getStringExtra(EXTRA_NAMA) ?: ""
        namaTempat = intent.getStringExtra(EXTRA_TEMPAT) ?: ""
        biaya = intent.getIntExtra(EXTRA_BIAYA, 0)

        binding.tvNamaPsikolog.text = namaPsikolog
        binding.tvSpesialisasi.text = intent.getStringExtra(EXTRA_SPESIALISASI) ?: ""
        binding.tvTempatPsikolog.text = namaTempat
        binding.tvPengalaman.text = "${intent.getIntExtra(EXTRA_PENGALAMAN, 0)} tahun pengalaman"
        binding.tvBiaya.text = "${Format.rupiah(biaya)} / sesi"
        val profil = intent.getStringExtra(EXTRA_PROFIL)
        binding.tvProfil.text = profil ?: ""
        binding.tvProfil.isVisible = !profil.isNullOrBlank()

        // Grid jam 3 kolom (RecyclerView + GridLayoutManager, P10)
        slotAdapter = SlotJadwalAdapter { slot -> pilihSlot(slot) }
        binding.rvSlot.layoutManager = GridLayoutManager(this, 3)
        binding.rvSlot.adapter = slotAdapter

        buatChipTanggal()

        binding.btnLanjutBooking.setOnClickListener { lanjutKeForm() }
    }

    // Data slot dimuat ulang setiap halaman tampil, termasuk setelah kembali dari form
    // (misalnya karena jam yang dipilih ternyata sudah diambil orang lain)
    override fun onResume() {
        super.onResume()
        muatSlot()
    }

    private fun buatChipTanggal() {
        val hariIni = LocalDate.now()
        for (i in 0 until 7) {
            val tanggal = hariIni.plusDays(i.toLong())
            val chip = layoutInflater.inflate(
                R.layout.item_chip_tanggal, binding.chipGroupTanggal, false
            ) as Chip
            chip.id = android.view.View.generateViewId()
            chip.text = if (i == 0) "Hari ini" else Format.tanggalChip(tanggal)
            chip.tag = tanggal
            binding.chipGroupTanggal.addView(chip)
            if (i == 0) chip.isChecked = true
        }

        binding.chipGroupTanggal.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = group.findViewById<Chip>(checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener)
            tanggalDipilih = chip.tag as LocalDate
            aturSlotDipilih(null)
            muatSlot()
        }
    }

    private fun muatSlot() {
        binding.progressSlot.isVisible = true
        binding.tvKosongSlot.isVisible = false
        binding.rvSlot.isVisible = false
        lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.service.getSlotJadwal(
                    RetrofitClient.API_KEY,
                    "eq.$psikologId",
                    "eq.$tanggalDipilih"
                )
                slotAdapter.updateData(daftar)
                binding.rvSlot.isVisible = daftar.isNotEmpty()
                binding.tvKosongSlot.text = "Tidak ada jadwal praktik di tanggal ini."
                binding.tvKosongSlot.isVisible = daftar.isEmpty()

                // Jika jam yang tadi dipilih sekarang sudah terisi, batalkan pilihannya
                val masihAda = daftar.find { it.id == slotDipilih?.id }
                if (masihAda == null || !slotAdapter.bisaDipilih(masihAda)) aturSlotDipilih(null)
            } catch (e: Exception) {
                binding.tvKosongSlot.text = "Gagal memuat jadwal. Periksa koneksi internet."
                binding.tvKosongSlot.isVisible = true
            }
            binding.progressSlot.isVisible = false
        }
    }

    private fun pilihSlot(slot: SlotJadwal) {
        aturSlotDipilih(slot)
    }

    private fun aturSlotDipilih(slot: SlotJadwal?) {
        slotDipilih = slot
        slotAdapter.setDipilih(slot?.id)
        binding.btnLanjutBooking.isEnabled = slot != null
        if (slot == null) {
            binding.tvSlotDipilih.text = "Belum ada jam yang dipilih"
            binding.tvSlotDipilih.setTextColor(ContextCompat.getColor(this, R.color.text_gray))
        } else {
            binding.tvSlotDipilih.text = "${Format.tanggalPanjang(slot.tanggal)} · " +
                    Format.rentangJam(slot.jamMulai, slot.jamSelesai)
            binding.tvSlotDipilih.setTextColor(ContextCompat.getColor(this, R.color.white))
        }
    }

    private fun lanjutKeForm() {
        val slot = slotDipilih ?: return
        val intent = Intent(this, BookingFormActivity::class.java).apply {
            putExtra(BookingFormActivity.EXTRA_SLOT_ID, slot.id)
            putExtra(BookingFormActivity.EXTRA_TANGGAL, slot.tanggal)
            putExtra(BookingFormActivity.EXTRA_JAM_MULAI, slot.jamMulai)
            putExtra(BookingFormActivity.EXTRA_JAM_SELESAI, slot.jamSelesai)
            putExtra(BookingFormActivity.EXTRA_PSIKOLOG, namaPsikolog)
            putExtra(BookingFormActivity.EXTRA_TEMPAT, namaTempat)
            putExtra(BookingFormActivity.EXTRA_BIAYA, biaya)
        }
        startActivity(intent)
    }

    companion object {
        const val EXTRA_ID = "psikolog_id"
        const val EXTRA_NAMA = "psikolog_nama"
        const val EXTRA_SPESIALISASI = "psikolog_spesialisasi"
        const val EXTRA_PROFIL = "psikolog_profil"
        const val EXTRA_PENGALAMAN = "psikolog_pengalaman"
        const val EXTRA_BIAYA = "psikolog_biaya"
        const val EXTRA_TEMPAT = "psikolog_tempat"
    }
}
