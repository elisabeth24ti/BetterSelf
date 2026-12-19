package com.example.betterself.discover.booking

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.BookingRequest
import com.example.betterself.data.model.BookingStatus
import com.example.betterself.databinding.ActivityBookingFormBinding
import com.example.betterself.util.Format
import com.example.betterself.util.terapkanInsetSistem
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

// Form booking: isi data pasien -> pilih metode bayar (simulasi) -> POST ke Supabase
class BookingFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingFormBinding

    private var slotId = 0L
    private var biaya = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBookingFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.terapkanInsetSistem()

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Ringkasan sesi dari PsikologActivity
        slotId = intent.getLongExtra(EXTRA_SLOT_ID, 0L)
        biaya = intent.getIntExtra(EXTRA_BIAYA, 0)
        val tanggal = intent.getStringExtra(EXTRA_TANGGAL) ?: ""
        val jamMulai = intent.getStringExtra(EXTRA_JAM_MULAI) ?: ""
        val jamSelesai = intent.getStringExtra(EXTRA_JAM_SELESAI) ?: ""

        binding.tvRingkasanPsikolog.text = intent.getStringExtra(EXTRA_PSIKOLOG) ?: ""
        binding.tvRingkasanTempat.text = intent.getStringExtra(EXTRA_TEMPAT) ?: ""
        if (tanggal.isNotEmpty()) {
            binding.tvRingkasanJadwal.text =
                "${Format.tanggalPanjang(tanggal)} · ${Format.rentangJam(jamMulai, jamSelesai)}"
        }
        binding.tvRingkasanBiaya.text = "${Format.rupiah(biaya)} / sesi"

        // Nama pasien otomatis terisi dari username yang login
        binding.etNamaPasien.setText(username())

        binding.btnKonfirmasiBooking.setOnClickListener {
            if (formValid()) pilihMetodePembayaran()
        }
    }

    private fun formValid(): Boolean {
        val nama = binding.etNamaPasien.text.toString().trim()
        val noHp = binding.etNoHp.text.toString().trim()

        binding.tilNamaPasien.error = if (nama.isBlank()) "Nama pasien wajib diisi" else null
        val hpValid = noHp.replace("+", "").all { it.isDigit() } && noHp.length in 10..15
        binding.tilNoHp.error = if (!hpValid) "Masukkan nomor HP 10-15 digit" else null

        return nama.isNotBlank() && hpValid
    }

    // Langkah pembayaran (simulasi): booking baru disimpan SETELAH metode dipilih,
    // jadi slot tidak terkunci jika pengguna batal di tengah jalan
    private fun pilihMetodePembayaran() {
        val pilihan = arrayOf("Bayar di tempat saat sesi", "Bayar sekarang (simulasi)")
        var dipilih = 0
        MaterialAlertDialogBuilder(this)
            .setTitle("Pembayaran ${Format.rupiah(biaya)}")
            .setSingleChoiceItems(pilihan, dipilih) { _, which -> dipilih = which }
            .setNegativeButton("Batal", null)
            .setPositiveButton("Konfirmasi") { _, _ ->
                if (dipilih == 0) {
                    kirimBooking(BookingStatus.BAYAR_DI_TEMPAT, BookingStatus.TERKONFIRMASI)
                } else {
                    kirimBooking(BookingStatus.BAYAR_SEKARANG, BookingStatus.LUNAS)
                }
            }
            .show()
    }

    private fun kirimBooking(metodeBayar: String, status: String) {
        val body = BookingRequest(
            slotId = slotId,
            username = username(),
            namaPasien = binding.etNamaPasien.text.toString().trim(),
            noHp = binding.etNoHp.text.toString().trim(),
            keluhan = binding.etKeluhan.text.toString().trim().ifBlank { null },
            metodeBayar = metodeBayar,
            status = status
        )

        binding.btnKonfirmasiBooking.isEnabled = false
        binding.btnKonfirmasiBooking.text = "Menyimpan..."
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.createBooking(RetrofitClient.API_KEY, body)
                when {
                    response.isSuccessful -> {
                        val bookingBaru = response.body()?.firstOrNull()
                        Toast.makeText(
                            this@BookingFormActivity,
                            if (status == BookingStatus.LUNAS) "Pembayaran (simulasi) berhasil, booking terkonfirmasi"
                            else "Booking terkonfirmasi",
                            Toast.LENGTH_SHORT
                        ).show()
                        if (bookingBaru != null) {
                            val intent = Intent(this@BookingFormActivity, BookingDetailActivity::class.java)
                            intent.putExtra(BookingDetailActivity.EXTRA_ID, bookingBaru.id)
                            startActivity(intent)
                        }
                        finish()
                        return@launch
                    }
                    // 409 = unique index booking_slot_aktif menolak: slot sudah dipesan orang lain
                    response.code() == 409 -> tampilkanSlotTerisi()
                    else -> Toast.makeText(
                        this@BookingFormActivity,
                        "Gagal menyimpan booking (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@BookingFormActivity,
                    "Koneksi ke server gagal. Coba lagi.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            binding.btnKonfirmasiBooking.isEnabled = true
            binding.btnKonfirmasiBooking.text = "Konfirmasi Booking"
        }
    }

    private fun tampilkanSlotTerisi() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Jadwal sudah terisi")
            .setMessage("Maaf, jam ini baru saja dipesan pengguna lain. Silakan pilih jam lain.")
            .setCancelable(false)
            .setPositiveButton("Pilih jam lain") { _, _ -> finish() }
            .show()
    }

    private fun username(): String =
        getSharedPreferences("user_pref", MODE_PRIVATE).getString("username", "") ?: ""

    companion object {
        const val EXTRA_SLOT_ID = "slot_id"
        const val EXTRA_TANGGAL = "slot_tanggal"
        const val EXTRA_JAM_MULAI = "slot_jam_mulai"
        const val EXTRA_JAM_SELESAI = "slot_jam_selesai"
        const val EXTRA_PSIKOLOG = "slot_psikolog"
        const val EXTRA_TEMPAT = "slot_tempat"
        const val EXTRA_BIAYA = "slot_biaya"
    }
}
