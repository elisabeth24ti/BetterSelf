package com.example.betterself.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.betterself.data.AppDatabase
import com.example.betterself.data.entity.JurnalEntity
import com.example.betterself.databinding.FragmentProfileBinding
import com.example.betterself.onboarding.LoginActivity
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.example.betterself.util.usernameLogin

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var calendarAdapter: MoodCalendarAdapter
    private var semuaJurnal: List<JurnalEntity> = emptyList()

    // Bulan yang sedang ditampilkan (selalu tanggal 1)
    private val shownMonth: Calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        val sharedPref = requireActivity().getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        // ===== Tab Description =====
        // Nama & username disimpan di SharedPreferences saat login (data dari tabel pengguna)
        val username = sharedPref.getString("username", "-") ?: "-"
        val nama = sharedPref.getString("nama", null) ?: username
        binding.tvName.text = nama
        binding.tvDescNama.text = nama
        binding.tvDescUsername.text = username

        // ===== Tombol logout =====
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                .setPositiveButton("Ya") { _, _ ->
                    sharedPref.edit().clear().apply()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // ===== Tab Stats: kalender mood =====
        calendarAdapter = MoodCalendarAdapter(emptyList())
        binding.rvMoodCalendar.layoutManager = GridLayoutManager(requireContext(), 7)
        binding.rvMoodCalendar.adapter = calendarAdapter

        binding.btnPrevMonth.setOnClickListener {
            shownMonth.add(Calendar.MONTH, -1)
            renderCalendar()
        }
        binding.btnNextMonth.setOnClickListener {
            if (!isCurrentMonth()) {          // tidak boleh lewat bulan ini
                shownMonth.add(Calendar.MONTH, 1)
                renderCalendar()
            }
        }

        // ===== Pindah tab =====
        binding.tabLayoutProfile.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val isStats = tab?.position == 1
                binding.layoutDescription.visibility = if (isStats) View.GONE else View.VISIBLE
                binding.layoutStats.visibility = if (isStats) View.VISIBLE else View.GONE
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatJurnal()
    }

    private fun muatJurnal() {
        viewLifecycleOwner.lifecycleScope.launch {
            semuaJurnal = AppDatabase.getInstance(requireContext()).jurnalDao().getByUsername(requireContext().usernameLogin())
            if (_binding == null) return@launch
            binding.tvDescJumlahJurnal.text = "${semuaJurnal.size} jurnal"
            renderStats()
            renderCalendar()
        }
    }

    private fun renderStats() {
        val keyFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val totalDays = semuaJurnal.map { keyFormat.format(it.createdAt) }.distinct().size
        binding.tvTotalDays.text = "$totalDays days"

        val topMood = semuaJurnal
            .groupingBy { it.mood }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
        binding.tvTopMood.text = topMood ?: "-"
    }

    private fun renderCalendar() {
        val year = shownMonth.get(Calendar.YEAR)
        val month = shownMonth.get(Calendar.MONTH)

        // Jurnal bulan ini -> mood per tanggal
        val moodByDay: Map<Int, String> = semuaJurnal
            .filter {
                val c = Calendar.getInstance().apply { timeInMillis = it.createdAt }
                c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month
            }
            .groupBy {
                Calendar.getInstance().apply { timeInMillis = it.createdAt }
                    .get(Calendar.DAY_OF_MONTH)
            }
            .mapValues { it.value.first().mood }

        // Kotak kosong sebelum tanggal 1 (minggu mulai Senin)
        val firstDow = shownMonth.get(Calendar.DAY_OF_WEEK) // Minggu=1 ... Sabtu=7
        val offset = (firstDow + 5) % 7
        val daysInMonth = shownMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

        val isThisMonth = isCurrentMonth()
        val todayDate = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<DayCell>()
        repeat(offset) { cells.add(DayCell(null, null, false)) }
        for (d in 1..daysInMonth) {
            cells.add(DayCell(d, moodByDay[d], isThisMonth && d == todayDate))
        }
        calendarAdapter.updateData(cells)

        binding.tvMonthYear.text =
            SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(shownMonth.time)
        binding.btnNextMonth.alpha = if (isThisMonth) 0.3f else 1f
    }

    private fun isCurrentMonth(): Boolean {
        val now = Calendar.getInstance()
        return now.get(Calendar.YEAR) == shownMonth.get(Calendar.YEAR) &&
                now.get(Calendar.MONTH) == shownMonth.get(Calendar.MONTH)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}