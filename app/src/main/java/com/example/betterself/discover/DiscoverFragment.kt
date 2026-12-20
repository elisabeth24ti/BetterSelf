package com.example.betterself.discover

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.betterself.databinding.FragmentDiscoverBinding
import com.google.android.material.tabs.TabLayoutMediator

// Tab Discover: TabLayout + ViewPager2 + TabLayoutMediator (P10)
class DiscoverFragment : Fragment() {

    private var _binding: FragmentDiscoverBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiscoverBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPagerDiscover.adapter = DiscoverPagerAdapter(this)

        val judulTab = listOf("Cari Layanan", "Riwayat Booking")
        TabLayoutMediator(binding.tabLayoutDiscover, binding.viewPagerDiscover) { tab, position ->
            tab.text = judulTab[position]
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
