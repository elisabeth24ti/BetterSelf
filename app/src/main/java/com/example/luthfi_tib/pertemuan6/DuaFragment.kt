package com.example.luthfi_tib.pertemuan6

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.luthfi_tib.databinding.FragmentDuaBinding

class DuaFragment : Fragment() {

    private var _binding: FragmentDuaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDuaBinding.inflate(inflater, container, false)

        val dataMood = arrayOf(
            "Senin, 12 Okt - Fantastic 😁",
            "Minggu, 11 Okt - Great 🙂",
            "Sabtu, 10 Okt - Okay 😐",
            "Jumat, 09 Okt - Sad 😢",
            "Kamis, 08 Okt - Not Good 😟"
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, dataMood)
        binding.lvSimple.adapter = adapter

        binding.lvSimple.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(), "Memilih: ${dataMood[position]}", Toast.LENGTH_SHORT).show()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}