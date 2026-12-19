package com.example.betterself.discover

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.databinding.ActivityBookingFormBinding
import kotlinx.coroutines.launch

class BookingFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityBookingFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isEdit = intent.hasExtra("id")
        val bookingId = intent.getLongExtra("id", 0L)

        binding.toolbar.title = if (isEdit) "Update Pembayaran & Chat" else "Booking Konseling Offline"
        binding.toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Pre-fill jika memilih konselor dari daftar atau sedang mengedit booking/chat
        binding.etNamaKonselor.setText(intent.getStringExtra("nama_konselor") ?: "")
        if (isEdit) {
            binding.etNamaPasien.setText(intent.getStringExtra("nama_pasien"))
            binding.etJadwalPertemuan.setText(intent.getStringExtra("jadwal_pertemuan"))
            binding.etPesanKoordinasi.setText(intent.getStringExtra("pesan_koordinasi"))
            val statusLama = intent.getStringExtra("status_pembayaran") ?: ""
            binding.cbSudahBayar.isChecked = statusLama.contains("Lunas", ignoreCase = true)
            binding.btnSimpanBooking.text = "Update Jadwal & Kirim Chat"
        }

        // Fitur Chat hanya aktif jika pembayaran sudah dicentang
        binding.etPesanKoordinasi.isEnabled = binding.cbSudahBayar.isChecked
        binding.cbSudahBayar.setOnCheckedChangeListener { _, isChecked ->
            binding.etPesanKoordinasi.isEnabled = isChecked
            if (!isChecked) {
                Toast.makeText(
                    this,
                    "Selesaikan pembayaran sesi terlebih dahulu untuk mengaktifkan chat",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.btnSimpanBooking.setOnClickListener {
            val pasien = binding.etNamaPasien.text.toString().trim()
            val konselor = binding.etNamaKonselor.text.toString().trim()
            val jadwal = binding.etJadwalPertemuan.text.toString().trim()
            val sudahBayar = binding.cbSudahBayar.isChecked
            val statusBayar = if (sudahBayar) "Lunas - Chat Aktif" else "Menunggu Pembayaran"
            val pesan = if (sudahBayar) {
                binding.etPesanKoordinasi.text.toString().trim().ifBlank {
                    "Halo Dok, saya sudah melakukan pembayaran sesi."
                }
            } else {
                "(Chat terkunci — selesaikan pembayaran sesi terlebih dahulu)"
            }

            if (pasien.isBlank() || konselor.isBlank() || jadwal.isBlank()) {
                Toast.makeText(this, "Lengkapi nama pasien, konselor, dan jadwal", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val payload = mapOf(
                "nama_pasien" to pasien,
                "nama_konselor" to konselor,
                "jadwal_pertemuan" to jadwal,
                "status_pembayaran" to statusBayar,
                "pesan_koordinasi" to pesan
            )

            binding.btnSimpanBooking.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.updateBooking(RetrofitClient.API_KEY, "eq.$bookingId", payload)
                    } else {
                        api.createBooking(RetrofitClient.API_KEY, payload)
                    }

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@BookingFormActivity,
                            if (isEdit) "Jadwal & chat diperbarui" else "Pemesanan berhasil disimpan",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@BookingFormActivity,
                            "Gagal menyimpan: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@BookingFormActivity,
                        "Koneksi ke Supabase gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                binding.btnSimpanBooking.isEnabled = true
            }
        }
    }
}