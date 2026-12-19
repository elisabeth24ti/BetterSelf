package com.example.betterself.data.model

import com.google.gson.annotations.SerializedName

data class CounselorItem(
    val id: Long,
    @SerializedName("nama_konselor")
    val namaKonselor: String,
    val spesialisasi: String,
    @SerializedName("lokasi_praktik")
    val lokasiPraktik: String,
    @SerializedName("jarak_lokasi")
    val jarakLokasi: String,
    @SerializedName("biaya_sesi")
    val biayaSesi: Int,
    @SerializedName("created_at")
    val createdAt: String? = null
)