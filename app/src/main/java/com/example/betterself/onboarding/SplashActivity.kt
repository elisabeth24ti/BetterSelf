package com.example.betterself.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.betterself.MainActivity
import com.example.betterself.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        val isLogin = sharedPref.getBoolean("isLogin", false)
        if (isLogin) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Onboarding hanya muncul sekali. Flag disimpan di "app_pref" agar tidak terhapus saat logout
        val sudahOnboarding = getSharedPreferences(OnboardingActivity.PREF_APP, MODE_PRIVATE)
            .getBoolean(OnboardingActivity.KEY_ONBOARDING_SEEN, false)

        lifecycleScope.launch {
            delay(2000)
            val tujuan = if (sudahOnboarding) LoginActivity::class.java else OnboardingActivity::class.java
            startActivity(Intent(this@SplashActivity, tujuan))
            finish()
        }
    }
}
