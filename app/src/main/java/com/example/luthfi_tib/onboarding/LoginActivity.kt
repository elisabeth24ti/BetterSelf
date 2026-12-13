package com.example.luthfi_tib.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.luthfi_tib.MainActivity
import com.example.luthfi_tib.R
import com.example.luthfi_tib.databinding.ActivityLoginBinding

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

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)



        binding.btnLogin.setOnClickListener {
            val user = binding.editTextText.text.toString()
            val pass = binding.editTextTextPassword2.text.toString()

            if (user.isNotEmpty() && user == pass) {
                val editor = sharedPref.edit()
                editor.putBoolean("isLogin", true)
                editor.putString("username", user)
                editor.apply()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Login Gagal")
                    .setMessage("Silahkan coba lagi")
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
            }
        }
        binding.btnBack.setOnClickListener {
            val intent = Intent(this, TutorialActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}