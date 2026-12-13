package com.example.luthfi_tib

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.luthfi_tib.databinding.ActivityMainBinding
import com.example.luthfi_tib.home.DetailActivity
import com.example.luthfi_tib.reflection.ReflectionFragment
import com.example.luthfi_tib.profile.ProfileFragment
import com.example.luthfi_tib.home.HomeFragment
import com.example.luthfi_tib.discover.DiscoverFragment
import com.example.luthfi_tib.onboarding.LoginActivity
import com.example.luthfi_tib.reflection.AddReflectionActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Ubah systemBars.bottom menjadi 0 agar tidak double padding dengan BottomNavigationView
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        replaceFragment(HomeFragment())

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.nav_riwayat -> {
                    replaceFragment(ReflectionFragment())
                    true
                }
                R.id.nav_discover -> {
                    replaceFragment(DiscoverFragment())
                    true
                }
                R.id.nav_akun -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        binding.AddReflection.setOnClickListener {
            val intent = Intent(this, AddReflectionActivity::class.java)
            startActivity(intent)
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun showLogoutDialog() {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun?")
            .setPositiveButton("Ya") { _, _ ->
                sharedPref.edit().clear().apply()

                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}