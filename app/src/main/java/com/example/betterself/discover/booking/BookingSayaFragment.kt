package com.example.betterself.discover.booking

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.betterself.R
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.BookingDetail
import com.example.betterself.data.model.BookingStatus
import com.example.betterself.databinding.FragmentBookingSayaBinding
import kotlinx.coroutines.launch

// Tab "Booking Saya": riwayat & status booking milik username yang sedang login
class BookingSayaFragment : Fragment() {

    private var _binding: FragmentBookingSayaBinding? = null
    private val binding get() = _binding!!

    private lateinit var bookingAdapter: BookingAdapter
    private var semuaBooking: List<BookingDetail> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingSayaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bookingAdapter = BookingAdapter { booking ->
            val intent = Intent(requireContext(), BookingDetailActivity::class.java)
            intent.putExtra(BookingDetailActivity.EXTRA_ID, booking.id)
            startActivity(intent)
        }
        binding.rvBooking.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBooking.adapter = bookingAdapter

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, _ -> tampilkanBooking() }
    }

    // Dimuat ulang setiap tab ini tampil (tanpa Realtime)
    override fun onResume() {
        super.onResume()
        if (_binding != null) muatBooking()
    }

    private fun muatBooking() {
        binding.progressBooking.isVisible = true
        binding.tvKosongBooking.isVisible = false
        val username = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            .getString("username", "") ?: ""

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                semuaBooking = RetrofitClient.service.getRiwayatBooking(
                    RetrofitClient.API_KEY,
                    "eq.$username"
                )
                if (_binding == null) return@launch
                tampilkanBooking()
            } catch (e: Exception) {
                if (_binding == null) return@launch
                bookingAdapter.updateData(emptyList())
                binding.tvKosongBooking.text = "Gagal memuat booking. Periksa koneksi internet."
                binding.tvKosongBooking.isVisible = true
            }
            binding.progressBooking.isVisible = false
        }
    }

    private fun tampilkanBooking() {
        val hasil = when (binding.chipGroupStatus.checkedChipId) {
            R.id.chipStatusAktif -> semuaBooking.filter {
                it.statusTampil() == BookingStatus.TERKONFIRMASI || it.statusTampil() == BookingStatus.LUNAS
            }
            R.id.chipStatusSelesai -> semuaBooking.filter { it.statusTampil() == BookingStatus.SELESAI }
            R.id.chipStatusBatal -> semuaBooking.filter { it.status == BookingStatus.DIBATALKAN }
            else -> semuaBooking
        }
        bookingAdapter.updateData(hasil)
        binding.tvKosongBooking.text =
            if (semuaBooking.isEmpty()) "Belum ada booking. Cari psikolog di tab Cari Layanan."
            else "Tidak ada booking dengan status ini."
        binding.tvKosongBooking.isVisible = hasil.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
