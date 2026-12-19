package com.example.betterself.jurnal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.betterself.data.AppDatabase
import com.example.betterself.data.entity.JurnalEntity
import com.google.android.material.tabs.TabLayout
import com.example.betterself.databinding.FragmentJurnalBinding
import kotlinx.coroutines.launch

class JurnalFragment : Fragment() {

    private var _binding: FragmentJurnalBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var jurnalAdapter: JurnalAdapter
    private var semuaJurnal: List<JurnalEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJurnalBinding.inflate(inflater, container, false)
        db = AppDatabase.getInstance(requireContext())

        jurnalAdapter = JurnalAdapter(emptyList()) { item ->
            hapusJurnal(item)
        }

        binding.rvJurnal.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = jurnalAdapter
        }

        binding.tabLayoutJurnal.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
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
        if (_binding != null) muatJurnal()
    }

    private fun muatJurnal() {
        viewLifecycleOwner.lifecycleScope.launch {
            semuaJurnal = db.jurnalDao().getAll()
            filterByTab(binding.tabLayoutJurnal.selectedTabPosition)
        }
    }

    private fun filterByTab(position: Int) {
        val filtered = when (position) {
            1 -> semuaJurnal.filter { it.mood == "Fantastic" || it.mood == "Great" }
            else -> semuaJurnal
        }
        jurnalAdapter.updateData(filtered)
    }

    private fun hapusJurnal(jurnal: JurnalEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.jurnalDao().delete(jurnal)
            muatJurnal()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}