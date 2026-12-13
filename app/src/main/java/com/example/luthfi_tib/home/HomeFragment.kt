package com.example.luthfi_tib.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.luthfi_tib.R
import com.example.luthfi_tib.discover.BookingFormActivity
import com.example.luthfi_tib.discover.WebViewActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Klik kartu Halodoc, lalu buka halaman website
        view.findViewById<View>(R.id.cardHalodoc).setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }
        // Buat Sesi -> BookingFormActivity
        view.findViewById<View>(R.id.cardBuatSesi).setOnClickListener {
            startActivity(Intent(requireContext(), BookingFormActivity::class.java))
        }

        // Konseling Terdekat -> tab Discover
        view.findViewById<View>(R.id.cardKonselingTerdekat).setOnClickListener {
            pindahTab(R.id.nav_discover)
        }


        // Riwayat Jurnal -> tab Riwayat
        view.findViewById<View>(R.id.cardRiwayatJurnal).setOnClickListener {
            pindahTab(R.id.nav_riwayat)
        }


        return view
    }
    private fun pindahTab(menuId: Int) {
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottomNavigationView)
            .selectedItemId = menuId
    }
}