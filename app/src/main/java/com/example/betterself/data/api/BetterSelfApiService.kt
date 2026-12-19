package com.example.betterself.data.api

import com.example.betterself.data.model.Booking
import com.example.betterself.data.model.BookingDetail
import com.example.betterself.data.model.BookingRequest
import com.example.betterself.data.model.Kota
import com.example.betterself.data.model.Pengguna
import com.example.betterself.data.model.PenggunaRequest
import com.example.betterself.data.model.Psikolog
import com.example.betterself.data.model.SlotJadwal
import com.example.betterself.data.model.TempatLayanan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Endpoint Supabase (PostgREST) untuk Login/Daftar, Discover & Booking.
// Filter memakai format PostgREST, contoh: kota_id = "eq.1"
interface BetterSelfApiService {

    // ==================== PENGGUNA (Login & Daftar) ====================
    // Login: cari baris dengan username DAN password yang cocok.
    // Hasil kosong = username/password salah. Kolom password tidak ikut diambil.
    @Headers("Accept-Profile: betterself")
    @GET("pengguna")
    suspend fun login(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,     // "eq.<username>"
        @Query("password") passwordFilter: String,     // "eq.<password>"
        @Query("select") columns: String = "id,username,nama"
    ): List<Pengguna>

    // Daftar: 201 = berhasil, 409 = username sudah dipakai (kolom unique)
    @Headers("Content-Profile: betterself", "Prefer: return=minimal")
    @POST("pengguna")
    suspend fun daftar(
        @Header("apikey") apiKey: String,
        @Body body: PenggunaRequest
    ): Response<Unit>

    // ==================== KOTA ====================
    @Headers("Accept-Profile: betterself")
    @GET("kota")
    suspend fun getKota(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "nama.asc"
    ): List<Kota>

    // ==================== TEMPAT LAYANAN ====================
    @Headers("Accept-Profile: betterself")
    @GET("tempat_layanan")
    suspend fun getTempatLayanan(
        @Header("apikey") apiKey: String,
        @Query("kota_id") kotaFilter: String,          // "eq.<id kota>"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "nama.asc"
    ): List<TempatLayanan>

    // ==================== PSIKOLOG ====================
    @Headers("Accept-Profile: betterself")
    @GET("psikolog")
    suspend fun getPsikolog(
        @Header("apikey") apiKey: String,
        @Query("tempat_id") tempatFilter: String,      // "eq.<id tempat>"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "nama.asc"
    ): List<Psikolog>

    // ==================== SLOT JADWAL (view v_slot_status) ====================
    @Headers("Accept-Profile: betterself")
    @GET("v_slot_status")
    suspend fun getSlotJadwal(
        @Header("apikey") apiKey: String,
        @Query("psikolog_id") psikologFilter: String,  // "eq.<id psikolog>"
        @Query("tanggal") tanggalFilter: String,       // "eq.2026-12-21"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "jam_mulai.asc"
    ): List<SlotJadwal>

    // ==================== BOOKING ====================
    // Prefer: return=representation -> Supabase mengembalikan baris baru (beserta id)
    // Jika slot sudah dipesan orang lain, Supabase membalas 409 (unique index booking_slot_aktif)
    @Headers("Content-Profile: betterself", "Prefer: return=representation")
    @POST("booking")
    suspend fun createBooking(
        @Header("apikey") apiKey: String,
        @Body body: BookingRequest
    ): Response<List<Booking>>

    // Dipakai untuk bayar (status -> Lunas) dan batal (status -> Dibatalkan)
    @Headers("Content-Profile: betterself")
    @PATCH("booking")
    suspend fun updateBooking(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,                 // "eq.<id booking>"
        @Body body: Map<String, String>
    ): Response<Unit>

    // ==================== RIWAYAT & DETAIL (view v_booking_detail) ====================
    @Headers("Accept-Profile: betterself")
    @GET("v_booking_detail")
    suspend fun getRiwayatBooking(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,     // "eq.<username>"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "tanggal.desc,jam_mulai.desc"
    ): List<BookingDetail>

    @Headers("Accept-Profile: betterself")
    @GET("v_booking_detail")
    suspend fun getBookingDetail(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,                 // "eq.<id booking>"
        @Query("select") columns: String = "*"
    ): List<BookingDetail>
}
