package com.example.betterself.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.betterself.MainActivity
import com.example.betterself.R
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import com.example.betterself.data.AppDatabase

// Login: cek username & password ke tabel betterself.pengguna di Supabase (Retrofit, P13),
// lalu simpan status login di SharedPreferences (P6)
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val root = findViewById<View>(R.id.main)
        val padKiri = root.paddingLeft
        val padAtas = root.paddingTop
        val padKanan = root.paddingRight
        val padBawah = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                padKiri + systemBars.left,
                padAtas + systemBars.top,
                padKanan + systemBars.right,
                padBawah + systemBars.bottom
            )
            insets
        }

        // Username yang baru didaftarkan langsung terisi
        intent.getStringExtra(EXTRA_USERNAME)?.let { binding.etUsername.setText(it) }

        binding.btnLogin.setOnClickListener { prosesLogin() }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnBack.setOnClickListener {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
        }
    }

    private fun prosesLogin() {
        val username = binding.etUsername.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()

        // Validasi sederhana di TextInputLayout (P9)
        binding.tilUsername.error = if (username.isEmpty()) "Username wajib diisi" else null
        binding.tilPassword.error = if (password.isEmpty()) "Password wajib diisi" else null
        if (username.isEmpty() || password.isEmpty()) return

        aturLoading(true)
        lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.login(
                    RetrofitClient.API_KEY,
                    "eq.$username",
                    "eq.$password"
                )
                val pengguna = hasil.firstOrNull()
                if (pengguna != null) {
                    getSharedPreferences("user_pref", MODE_PRIVATE).edit()
                        .putBoolean("isLogin", true)
                        .putString("username", pengguna.username)
                        .putString("nama", pengguna.nama)
                        .apply()
                    // Jurnal lama yang belum punya pemilik (dari sebelum update) jadi milik akun ini
                    AppDatabase.getInstance(this@LoginActivity).jurnalDao()
                        .klaimJurnalTanpaPemilik(pengguna.username)
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                    return@launch
                }
                tampilkanPesan("Login Gagal", "Username atau password salah.")
            } catch (e: Exception) {
                tampilkanPesan("Koneksi Gagal", "Tidak bisa terhubung ke server. Periksa koneksi internet.")
            }
            aturLoading(false)
        }
    }

    private fun aturLoading(loading: Boolean) {
        binding.btnLogin.isEnabled = !loading
        binding.btnLogin.text = if (loading) "Memeriksa..." else "Masuk"
    }

    private fun tampilkanPesan(judul: String, pesan: String) {
        AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    companion object {
        const val EXTRA_USERNAME = "username_baru"
    }
}
