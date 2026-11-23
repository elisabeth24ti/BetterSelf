package com.example.luthfi_tib.discover

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.luthfi_tib.home.DetailActivity
import com.example.luthfi_tib.data.model.Counseling
import com.example.luthfi_tib.databinding.FragmentDiscoverBinding

class DiscoverFragment : Fragment() {

    private var _binding: FragmentDiscoverBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDiscoverBinding.inflate(inflater, container, false)

        val counselingList = listOf(
            Counseling("Dr. Budi Santoso", "Daily - 12:45", "#22C5F4"),
            Counseling("Dr. Amelia", "Daily - 15:45", "#2884F8")
        )

        val adapter = CounselingAdapter(requireContext(), counselingList)
        binding.lvCustom.adapter = adapter

        binding.lvCustom.setOnItemClickListener { _, _, _, _ ->
            startActivity(Intent(requireContext(), DetailActivity::class.java))
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}