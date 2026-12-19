package com.example.betterself.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.betterself.databinding.FragmentOnboardingJurnalBinding

// Halaman onboarding: Tulis Jurnal Refleksi
class OnboardingJurnalFragment : Fragment() {

    private var _binding: FragmentOnboardingJurnalBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingJurnalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
