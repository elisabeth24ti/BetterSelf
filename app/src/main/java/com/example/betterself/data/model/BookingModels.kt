package com.example.betterself.data.model

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

// Body untuk POST booking baru
data class BookingRequest(
    @SerializedName("slot_id") val slotId: Long,
    val username: String,
    @SerializedName("nama_pasien") val namaPasien: String,
    @SerializedName("no_hp") val noHp: String,
    val keluhan: String?,
    @SerializedName("metode_bayar") val metodeBayar: String,
    val status: String
)

// Baris tabel booking yang dikembalikan Supabase setelah POST (Prefer: return=representation)
data class Booking(
    val id: Long,
    @SerializedName("slot_id") val slotId: Long,
    val status: String
)

// View v_booking_detail: booking + slot + psikolog + tempat + kota
data class BookingDetail(
    val id: Long,
    val username: String,
    @SerializedName("nama_pasien") val namaPasien: String,
    @SerializedName("no_hp") val noHp: String,
    val keluhan: String?,
    @SerializedName("metode_bayar") val metodeBayar: String,
    val status: String,
    val tanggal: String,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    @SerializedName("nama_psikolog") val namaPsikolog: String,
    val gelar: String,
    val spesialisasi: String,
    val biaya: Int,
    @SerializedName("nama_tempat") val namaTempat: String,
    @SerializedName("jenis_tempat") val jenisTempat: String,
    val alamat: String,
    @SerializedName("no_whatsapp") val noWhatsapp: String,
    @SerializedName("nama_kota") val namaKota: String
) {
    // Kode booking yang ditampilkan ke pengguna, contoh: BS-00012
    fun kodeBooking(): String = "BS-%05d".format(id)

    // Booking dianggap selesai jika tanggal sesinya sudah lewat dan tidak dibatalkan.
    // Status "Selesai" tidak disimpan di database karena tidak ada pihak klinik yang menandainya.
    fun isSelesai(): Boolean =
        status != BookingStatus.DIBATALKAN && LocalDate.parse(tanggal).isBefore(LocalDate.now())

    fun statusTampil(): String = if (isSelesai()) BookingStatus.SELESAI else status
}

// Nilai status & metode bayar, sama persis dengan CHECK di database
object BookingStatus {
    const val TERKONFIRMASI = "Terkonfirmasi"
    const val LUNAS = "Lunas"
    const val DIBATALKAN = "Dibatalkan"
    const val SELESAI = "Selesai"            // hanya tampilan, tidak disimpan

    const val BAYAR_DI_TEMPAT = "Bayar di tempat"
    const val BAYAR_SEKARANG = "Bayar sekarang"
}
