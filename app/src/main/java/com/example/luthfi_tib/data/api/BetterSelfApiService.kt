package com.example.luthfi_tib.data.api

import com.example.luthfi_tib.data.model.CounselingBooking
import com.example.luthfi_tib.data.model.CounselorItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface BetterSelfApiService {

    // ==================== TABEL 1: COUNSELORS ====================
    @Headers("Accept-Profile: betterself")
    @GET("counselors")
    suspend fun getCounselors(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<CounselorItem>

    // ==================== TABEL 2: COUNSELING_BOOKINGS ====================
    @Headers("Accept-Profile: betterself")
    @GET("counseling_bookings")
    suspend fun getBookings(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<CounselingBooking>

    @Headers("Content-Profile: betterself")
    @POST("counseling_bookings")
    suspend fun createBooking(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: betterself")
    @PATCH("counseling_bookings")
    suspend fun updateBooking(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: betterself")
    @DELETE("counseling_bookings")
    suspend fun deleteBooking(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}