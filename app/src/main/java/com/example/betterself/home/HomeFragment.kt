package com.example.betterself.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.betterself.R
import com.example.betterself.jurnal.JurnalFormActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Sapaan dengan nama dari SharedPreferences (disimpan saat login, P6)
        val pref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val nama = pref.getString("nama", null) ?: pref.getString("username", "") ?: ""
        if (nama.isNotBlank()) {
            view.findViewById<TextView>(R.id.tvSapaan).text =
                "Halo, $nama!\nBagaimana mood-mu hari ini?"
        }

        // Ketuk emoji mood -> langsung buka form jurnal dengan mood terpilih
        val tombolMood = mapOf(
            R.id.btnMoodFantastic to "Fantastic",
            R.id.btnMoodGreat to "Great",
            R.id.btnMoodOkay to "Okay",
            R.id.btnMoodNotGood to "Not Good",
            R.id.btnMoodSad to "Sad"
        )
        for ((idTombol, mood) in tombolMood) {
            view.findViewById<View>(idTombol).setOnClickListener {
                val intent = Intent(requireContext(), JurnalFormActivity::class.java)
                intent.putExtra(JurnalFormActivity.EXTRA_MOOD, mood)
                startActivity(intent)
            }
        }

        // Klik kartu Halodoc, lalu buka halaman website
        view.findViewById<View>(R.id.cardHalodoc).setOnClickListener {
            startActivity(Intent(requireContext(), HalodocActivity::class.java))
        }

        // Buat Sesi & Konseling Terdekat -> tab Discover (cari psikolog lalu booking)
        view.findViewById<View>(R.id.cardBuatSesi).setOnClickListener {
            pindahTab(R.id.nav_discover)
        }
        view.findViewById<View>(R.id.cardKonselingTerdekat).setOnClickListener {
            pindahTab(R.id.nav_discover)
        }

        // Riwayat Jurnal -> tab Riwayat
        view.findViewById<View>(R.id.cardRiwayatJurnal).setOnClickListener {
            pindahTab(R.id.nav_jurnal)
        }

        return view
    }

    private fun pindahTab(menuId: Int) {
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottomNavigationView)
            .selectedItemId = menuId
    }
}
