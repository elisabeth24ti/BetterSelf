package com.example.betterself.util

import com.example.betterself.R
import com.example.betterself.data.model.BookingStatus
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Fungsi bantu format teks yang dipakai di beberapa halaman Discover & Booking
object Format {

    private val localeId = Locale("id", "ID")

    // 150000 -> "Rp 150.000"
    fun rupiah(nilai: Int): String =
        "Rp " + NumberFormat.getNumberInstance(localeId).format(nilai)

    // "2026-12-21" -> "Senin, 21 Des 2026"
    fun tanggalPanjang(tanggal: String): String =
        LocalDate.parse(tanggal).format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", localeId))

    // LocalDate -> "Sen\n21 Des" untuk chip pilihan tanggal
    fun tanggalChip(tanggal: LocalDate): String =
        tanggal.format(DateTimeFormatter.ofPattern("EEE, d MMM", localeId))

    // "09:00:00" -> "09.00"
    fun jam(jam: String): String = jam.take(5).replace(':', '.')

    // "09:00:00", "10:00:00" -> "09.00 - 10.00"
    fun rentangJam(mulai: String, selesai: String): String = "${jam(mulai)} - ${jam(selesai)}"

    // Warna badge sesuai status booking
    fun warnaStatus(status: String): Int = when (status) {
        BookingStatus.LUNAS -> R.color.status_lunas
        BookingStatus.DIBATALKAN -> R.color.status_batal
        BookingStatus.SELESAI -> R.color.text_gray
        else -> R.color.btn_blue
    }
}
