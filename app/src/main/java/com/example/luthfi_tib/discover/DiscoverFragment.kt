package com.example.luthfi_tib.discover

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.luthfi_tib.R
import com.example.luthfi_tib.data.api.RetrofitClient
import com.example.luthfi_tib.data.model.CounselingBooking
import com.example.luthfi_tib.databinding.FragmentDiscoverBinding
import kotlinx.coroutines.launch

class DiscoverFragment : Fragment() {

    private var _binding: FragmentDiscoverBinding? = null
    private val binding get() = _binding!!

    private lateinit var counselorAdapter: CounselorRemoteAdapter
    private lateinit var bookingAdapter: BookingChatAdapter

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

        // Setup Adapter Tabel 1: Konselor Terdekat
        counselorAdapter = CounselorRemoteAdapter { counselor ->
            val intent = Intent(requireContext(), BookingFormActivity::class.java)
            intent.putExtra("nama_konselor", counselor.namaKonselor)
            startActivity(intent)
        }
        binding.rvCounselors.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCounselors.adapter = counselorAdapter

        // Setup Adapter Tabel 2: Pemesanan & Chat Koordinasi
        bookingAdapter = BookingChatAdapter(
            onEditChat = { booking -> openEditBooking(booking) },
            onDelete = { booking -> confirmDeleteBooking(booking) }
        )
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = bookingAdapter

        binding.btnTambahBooking.setOnClickListener {
            startActivity(Intent(requireContext(), BookingFormActivity::class.java))
        }

        // Filter ChipGroup tanpa Pomodoro
        binding.chipGroupDiscover.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipCounseling -> {
                    binding.sectionCounselors.isVisible = true
                    binding.sectionBookings.isVisible = false
                }
                R.id.chipBookingChat -> {
                    binding.sectionCounselors.isVisible = false
                    binding.sectionBookings.isVisible = true
                }
                else -> {
                    binding.sectionCounselors.isVisible = true
                    binding.sectionBookings.isVisible = true
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            loadAllSupabaseData()
        }
    }

    private fun loadAllSupabaseData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = RetrofitClient.service
                val counselors = api.getCounselors(RetrofitClient.API_KEY)
                val bookings = api.getBookings(RetrofitClient.API_KEY)

                if (_binding == null) return@launch
                counselorAdapter.updateData(counselors)
                bookingAdapter.updateData(bookings)
                binding.tvEmptyBooking.isVisible = bookings.isEmpty()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat data dari Supabase",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun openEditBooking(booking: CounselingBooking) {
        val intent = Intent(requireContext(), BookingFormActivity::class.java)
        intent.putExtra("id", booking.id)
        intent.putExtra("nama_pasien", booking.namaPasien)
        intent.putExtra("nama_konselor", booking.namaKonselor)
        intent.putExtra("jadwal_pertemuan", booking.jadwalPertemuan)
        intent.putExtra("status_pembayaran", booking.statusPembayaran)
        intent.putExtra("pesan_koordinasi", booking.pesanKoordinasi)
        startActivity(intent)
    }

    private fun confirmDeleteBooking(booking: CounselingBooking) {
        AlertDialog.Builder(requireContext())
            .setTitle("Batalkan Sesi Konseling")
            .setMessage("Hapus pemesanan dengan ${booking.namaKonselor}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteBooking(
                            RetrofitClient.API_KEY,
                            "eq.${booking.id}"
                        )
                        if (response.isSuccessful) {
                            loadAllSupabaseData()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Gagal menghapus: ${response.code()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    override fun onDestroyView() {
        binding.rvCounselors.adapter = null
        binding.rvBookings.adapter = null
        _binding = null
        super.onDestroyView()
    }
}