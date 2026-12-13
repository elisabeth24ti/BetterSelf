package com.example.luthfi_tib.data.model

import com.google.gson.annotations.SerializedName

data class CounselingBooking(
    val id: Long,
    @SerializedName("nama_pasien")
    val namaPasien: String,
    @SerializedName("nama_konselor")
    val namaKonselor: String,
    @SerializedName("jadwal_pertemuan")
    val jadwalPertemuan: String,
    @SerializedName("status_pembayaran")
    val statusPembayaran: String,
    @SerializedName("pesan_koordinasi")
    val pesanKoordinasi: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)