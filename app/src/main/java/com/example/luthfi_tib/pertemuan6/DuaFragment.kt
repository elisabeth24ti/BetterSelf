package com.example.luthfi_tib.pertemuan6

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.luthfi_tib.AddReflectionActivity
import com.example.luthfi_tib.data.AppDatabase
import com.example.luthfi_tib.data.entity.ReflectionEntity
import com.example.luthfi_tib.databinding.FragmentDuaBinding
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class DuaFragment : Fragment() {

    private var _binding: FragmentDuaBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var riwayatAdapter: RiwayatAdapter
    private var allReflections: List<ReflectionEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDuaBinding.inflate(inflater, container, false)
        db = AppDatabase.getInstance(requireContext())

        riwayatAdapter = RiwayatAdapter(emptyList()) { item ->
            deleteReflection(item)
        }

        binding.rvRiwayat.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = riwayatAdapter
        }

        binding.fabAddReflection.setOnClickListener {
            startActivity(Intent(requireContext(), AddReflectionActivity::class.java))
        }

        binding.tabLayoutRiwayat.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                filterByTab(tab?.position ?: 0)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) fetchReflections()
    }

    private fun fetchReflections() {
        viewLifecycleOwner.lifecycleScope.launch {
            allReflections = db.reflectionDao().getAll()
            filterByTab(binding.tabLayoutRiwayat.selectedTabPosition)
        }
    }

    private fun filterByTab(position: Int) {
        val filtered = when (position) {
            1 -> allReflections.filter { it.mood == "Fantastic" || it.mood == "Great" }
            else -> allReflections
        }
        riwayatAdapter.updateData(filtered)
    }

    private fun deleteReflection(reflection: ReflectionEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.reflectionDao().delete(reflection)
            fetchReflections()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}