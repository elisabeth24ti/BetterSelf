package com.example.betterself.discover

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.betterself.discover.booking.BookingSayaFragment
import com.example.betterself.discover.layanan.CariLayananFragment

// Adapter halaman ViewPager2 di Discover.
// getItemCount() harus sama dengan jumlah cabang di createFragment() (P10)
class DiscoverPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> CariLayananFragment()
        else -> BookingSayaFragment()
    }
}
