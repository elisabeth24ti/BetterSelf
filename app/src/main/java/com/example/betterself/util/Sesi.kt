package com.example.betterself.util

import android.content.Context

// Username yang sedang login (disimpan LoginActivity di SharedPreferences "user_pref", P6)
fun Context.usernameLogin(): String =
    getSharedPreferences("user_pref", Context.MODE_PRIVATE).getString("username", "") ?: ""
