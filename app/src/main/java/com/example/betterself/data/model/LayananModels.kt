package com.example.betterself.data.model

import com.google.gson.annotations.SerializedName

// ==================== Model data Supabase (schema betterself) ====================
// Nama properti Kotlin memakai camelCase, nama kolom database ditulis di @SerializedName.

// Tabel kota
data class Kota(
    val id: Long,
    val nama: String
)

// Tabel tempat_layanan
data class TempatLayanan(
    val id: Long,
    @SerializedName("kota_id") val kotaId: Long,
    val nama: String,
    val jenis: String,                       // Klinik / Rumah Sakit / Praktik Mandiri
    val alamat: String,
    @SerializedName("no_whatsapp") val noWhatsapp: String,
    @SerializedName("jam_operasional") val jamOperasional: String?
)

// Tabel psikolog
data class Psikolog(
    val id: Long,
    @SerializedName("tempat_id") val tempatId: Long,
    val nama: String,
    val gelar: String,
    val spesialisasi: String,
    val profil: String?,
    @SerializedName("pengalaman_tahun") val pengalamanTahun: Int,
    val biaya: Int
)

// View v_slot_status (slot_jadwal + status terisi)
data class SlotJadwal(
    val id: Long,
    @SerializedName("psikolog_id") val psikologId: Long,
    val tanggal: String,                     // "2026-12-21"
    @SerializedName("jam_mulai") val jamMulai: String,     // "09:00:00"
    @SerializedName("jam_selesai") val jamSelesai: String,
    val terisi: Boolean
)
