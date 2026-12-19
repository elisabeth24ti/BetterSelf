package com.example.betterself.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.betterself.databinding.ActivityOnboardingBinding

// Onboarding 3 halaman (ViewPager2 + DotsIndicator). Hanya tampil sampai pengguna menekan Mulai/Lewati.
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val halaman = listOf(
            OnboardingMoodFragment(),
            OnboardingJurnalFragment(),
            OnboardingKonselingFragment()
        )
        binding.viewPagerOnboarding.adapter = OnboardingPagerAdapter(this, halaman)
        // DotsIndicator dipasang SETELAH adapter
        binding.dotsIndicator.attachTo(binding.viewPagerOnboarding)

        // Halaman terakhir: tombol jadi "Mulai" dan "Lewati" disembunyikan
        binding.viewPagerOnboarding.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val terakhir = position == halaman.size - 1
                binding.btnLanjut.text = if (terakhir) "Mulai" else "Lanjut"
                binding.btnLewati.visibility = if (terakhir) View.INVISIBLE else View.VISIBLE
            }
        })

        binding.btnLanjut.setOnClickListener {
            val posisi = binding.viewPagerOnboarding.currentItem
            if (posisi < halaman.size - 1) {
                binding.viewPagerOnboarding.currentItem = posisi + 1
            } else {
                selesai()
            }
        }
        binding.btnLewati.setOnClickListener { selesai() }
    }

    private fun selesai() {
        // Disimpan di "app_pref" (bukan "user_pref") agar tidak ikut terhapus saat logout
        getSharedPreferences(PREF_APP, MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDING_SEEN, true)
            .apply()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    companion object {
        const val PREF_APP = "app_pref"
        const val KEY_ONBOARDING_SEEN = "onboarding_seen"
    }
}
