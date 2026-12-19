package com.example.betterself.onboarding

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.PenggunaRequest
import com.example.betterself.databinding.ActivityRegisterBinding
import com.example.betterself.util.terapkanInsetSistem
import kotlinx.coroutines.launch

// Daftar akun baru: validasi form (TextInputLayout, P9) lalu POST ke tabel pengguna (Retrofit, P13)
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.terapkanInsetSistem()

        binding.btnBack.setOnClickListener { finish() }
        binding.tvKeLogin.setOnClickListener { finish() }
        binding.btnDaftar.setOnClickListener { prosesDaftar() }
    }

    private fun prosesDaftar() {
        val nama = binding.etNama.text.toString().trim()
        val username = binding.etUsernameDaftar.text.toString().trim().lowercase()
        val password = binding.etPasswordDaftar.text.toString()
        val konfirmasi = binding.etKonfirmasiPassword.text.toString()

        // Aturan sama dengan CHECK di tabel pengguna
        val usernameValid = Regex("^[a-z0-9_]{3,20}$").matches(username)

        binding.tilNama.error = if (nama.isEmpty()) "Nama wajib diisi" else null
        binding.tilUsernameDaftar.error =
            if (!usernameValid) "3-20 karakter: huruf, angka, atau _ (tanpa spasi)" else null
        binding.tilPasswordDaftar.error =
            if (password.length < 6) "Password minimal 6 karakter" else null
        binding.tilKonfirmasiPassword.error =
            if (konfirmasi != password) "Konfirmasi password tidak sama" else null

        if (nama.isEmpty() || !usernameValid || password.length < 6 || konfirmasi != password) return

        aturLoading(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.daftar(
                    RetrofitClient.API_KEY,
                    PenggunaRequest(username = username, password = password, nama = nama)
                )
                when {
                    response.isSuccessful -> {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Akun berhasil dibuat, silakan masuk",
                            Toast.LENGTH_SHORT
                        ).show()
                        // Kembali ke Login dengan username sudah terisi
                        val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                        intent.putExtra(LoginActivity.EXTRA_USERNAME, username)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        finish()
                        return@launch
                    }
                    // 409 = username sudah ada (kolom username unique)
                    response.code() == 409 ->
                        binding.tilUsernameDaftar.error = "Username sudah dipakai, coba yang lain"
                    else -> Toast.makeText(
                        this@RegisterActivity,
                        "Gagal mendaftar (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Koneksi ke server gagal. Coba lagi.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            aturLoading(false)
        }
    }

    private fun aturLoading(loading: Boolean) {
        binding.btnDaftar.isEnabled = !loading
        binding.btnDaftar.text = if (loading) "Menyimpan..." else "Daftar"
    }
}
