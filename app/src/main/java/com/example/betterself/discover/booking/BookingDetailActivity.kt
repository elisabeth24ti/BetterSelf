package com.example.betterself.discover.booking

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.BookingDetail
import com.example.betterself.data.model.BookingStatus
import com.example.betterself.databinding.ActivityBookingDetailBinding
import com.example.betterself.util.Format
import com.example.betterself.util.terapkanInsetSistem
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

// Konfirmasi & status booking: bayar (simulasi), batalkan, hubungi tempat layanan via WhatsApp
class BookingDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingDetailBinding
    private var bookingId = 0L
    private var booking: BookingDetail? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBookingDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.terapkanInsetSistem()

        binding.toolbar.setNavigationOnClickListener { finish() }
        bookingId = intent.getLongExtra(EXTRA_ID, 0L)

        binding.btnBayarSekarang.setOnClickListener { konfirmasiBayar() }
        binding.btnBatalkan.setOnClickListener { konfirmasiBatal() }
        binding.btnWhatsapp.setOnClickListener { bukaWhatsapp() }
    }

    override fun onResume() {
        super.onResume()
        muatDetail()
    }

    private fun muatDetail() {
        binding.progressDetail.isVisible = booking == null
        lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.getBookingDetail(
                    RetrofitClient.API_KEY,
                    "eq.$bookingId"
                ).firstOrNull()
                if (hasil == null) {
                    Toast.makeText(this@BookingDetailActivity, "Booking tidak ditemukan", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                booking = hasil
                tampilkan(hasil)
            } catch (e: Exception) {
                Toast.makeText(
                    this@BookingDetailActivity,
                    "Gagal memuat detail. Periksa koneksi internet.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            binding.progressDetail.isVisible = false
        }
    }

    private fun tampilkan(b: BookingDetail) {
        val status = b.statusTampil()

        binding.scrollDetail.isVisible = true
        binding.tvDetailKode.text = b.kodeBooking()
        binding.tvDetailStatus.text = status
        binding.tvDetailStatus.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, Format.warnaStatus(status)))
        binding.tvDetailInfoStatus.text = when (status) {
            BookingStatus.TERKONFIRMASI ->
                "Jadwal sudah dikunci untukmu. Bayar ${Format.rupiah(b.biaya)} di tempat layanan saat sesi, atau bayar sekarang (simulasi)."
            BookingStatus.LUNAS ->
                "Pembayaran lunas (simulasi). Datang 10 menit sebelum jadwal dan tunjukkan kode booking."
            BookingStatus.DIBATALKAN ->
                "Booking dibatalkan. Jadwal ini sudah bisa dipesan pengguna lain."
            else ->
                "Sesi sudah lewat. Semoga sesi konselingnya membantu."
        }

        binding.tvDetailPsikolog.text = "${b.namaPsikolog}, ${b.gelar}"
        binding.tvDetailSpesialisasi.text = b.spesialisasi
        binding.tvDetailTempat.text = "${b.namaTempat} (${b.jenisTempat})"
        binding.tvDetailAlamat.text = "${b.alamat}, ${b.namaKota}"
        binding.tvDetailTanggal.text = Format.tanggalPanjang(b.tanggal)
        binding.tvDetailJam.text = Format.rentangJam(b.jamMulai, b.jamSelesai)
        binding.tvDetailBiaya.text = Format.rupiah(b.biaya)
        binding.tvDetailMetode.text = b.metodeBayar
        binding.tvDetailNamaPasien.text = b.namaPasien
        binding.tvDetailNoHp.text = b.noHp
        binding.tvDetailKeluhan.text = b.keluhan ?: "-"

        // Tombol hanya muncul jika aksinya masuk akal untuk status saat ini
        val aktif = status == BookingStatus.TERKONFIRMASI || status == BookingStatus.LUNAS
        binding.btnBayarSekarang.isVisible = status == BookingStatus.TERKONFIRMASI
        binding.btnBatalkan.isVisible = aktif
        binding.btnWhatsapp.isVisible = status != BookingStatus.DIBATALKAN
    }

    private fun konfirmasiBayar() {
        val b = booking ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Bayar Sekarang (Simulasi)")
            .setMessage("Bayar ${Format.rupiah(b.biaya)} untuk sesi dengan ${b.namaPsikolog}?\n\nIni hanya simulasi, tidak ada uang yang ditarik.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Bayar") { _, _ ->
                ubahBooking(
                    mapOf("status" to BookingStatus.LUNAS, "metode_bayar" to BookingStatus.BAYAR_SEKARANG),
                    "Pembayaran (simulasi) berhasil"
                )
            }
            .show()
    }

    private fun konfirmasiBatal() {
        val b = booking ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Batalkan Booking")
            .setMessage("Batalkan sesi ${b.kodeBooking()} pada ${Format.tanggalPanjang(b.tanggal)} pukul ${Format.jam(b.jamMulai)}?")
            .setNegativeButton("Tidak", null)
            .setPositiveButton("Ya, batalkan") { _, _ ->
                ubahBooking(mapOf("status" to BookingStatus.DIBATALKAN), "Booking dibatalkan")
            }
            .show()
    }

    // PATCH booking?id=eq.<id>
    private fun ubahBooking(body: Map<String, String>, pesanBerhasil: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.updateBooking(
                    RetrofitClient.API_KEY,
                    "eq.$bookingId",
                    body
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@BookingDetailActivity, pesanBerhasil, Toast.LENGTH_SHORT).show()
                    muatDetail()
                } else {
                    Toast.makeText(
                        this@BookingDetailActivity,
                        "Gagal memperbarui (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@BookingDetailActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Intent implisit ke WhatsApp (wa.me) dengan pesan berisi kode booking
    private fun bukaWhatsapp() {
        val b = booking ?: return
        val pesan = "Halo ${b.namaTempat}, saya ${b.namaPasien} ingin konfirmasi booking " +
                "${b.kodeBooking()} dengan ${b.namaPsikolog} pada ${Format.tanggalPanjang(b.tanggal)} " +
                "pukul ${Format.rentangJam(b.jamMulai, b.jamSelesai)}. Terima kasih."
        val uri = Uri.parse("https://wa.me/${b.noWhatsapp}?text=${Uri.encode(pesan)}")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_ID = "booking_id"
    }
}
