package com.example.betterself.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Menambahkan jarak status bar & navigation bar ke padding awal view
// (pola yang sama dengan LoginActivity, dipakai halaman-halaman baru)
fun View.terapkanInsetSistem() {
    val padKiri = paddingLeft
    val padAtas = paddingTop
    val padKanan = paddingRight
    val padBawah = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(
            padKiri + bars.left,
            padAtas + bars.top,
            padKanan + bars.right,
            padBawah + bars.bottom
        )
        insets
    }
}
