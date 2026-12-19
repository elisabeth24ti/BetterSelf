package com.example.betterself

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.betterself.databinding.ActivityMainBinding
import com.example.betterself.discover.DiscoverFragment
import com.example.betterself.home.HomeFragment
import com.example.betterself.jurnal.JurnalFormActivity
import com.example.betterself.jurnal.JurnalFragment
import com.example.betterself.profile.ProfileFragment

// Host navigasi utama: BottomNavigationView + FAB tambah jurnal di tengah navbar
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Bawah dibuat 0 agar tidak double padding dengan BottomNavigationView
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        replaceFragment(HomeFragment())

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.nav_jurnal -> {
                    replaceFragment(JurnalFragment())
                    true
                }
                R.id.nav_discover -> {
                    replaceFragment(DiscoverFragment())
                    true
                }
                R.id.nav_profil -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        // FAB tengah: satu-satunya tombol untuk menambah jurnal
        binding.fabTambahJurnal.setOnClickListener {
            startActivity(Intent(this, JurnalFormActivity::class.java))
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
