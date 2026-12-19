package com.example.betterself.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Ganti dengan API URL dan Publishable Key dari dashboard Supabase kamu
    const val BASE_URL = "https://jjikeezogkbvzqqcummc.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_XEsMVWJ1UBh2qsFzi-wAkw_GuxFwJSX"

    val service: BetterSelfApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BetterSelfApiService::class.java)
    }
}