package com.example.betterself.onboarding

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

// Adapter ViewPager2 onboarding. Daftar fragment dikirim dari luar (pola P9)
class OnboardingPagerAdapter(
    activity: FragmentActivity,
    private val halaman: List<Fragment>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = halaman.size

    override fun createFragment(position: Int): Fragment = halaman[position]
}
