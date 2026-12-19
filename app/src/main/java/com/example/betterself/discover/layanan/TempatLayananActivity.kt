package com.example.betterself.discover.layanan

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.betterself.data.api.RetrofitClient
import com.example.betterself.data.model.Psikolog
import com.example.betterself.databinding.ActivityTempatLayananBinding
import com.example.betterself.util.terapkanInsetSistem
import kotlinx.coroutines.launch

// Detail tempat layanan + daftar psikolog yang praktik di sana
class TempatLayananActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTempatLayananBinding
    private lateinit var psikologAdapter: PsikologAdapter

    private var tempatId = 0L
    private var namaTempat = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTempatLayananBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.terapkanInsetSistem()

        binding.toolbar.setNavigationOnClickListener { finish() }

        tempatId = intent.getLongExtra(EXTRA_ID, 0L)
        namaTempat = intent.getStringExtra(EXTRA_NAMA) ?: ""
        binding.toolbar.title = intent.getStringExtra(EXTRA_JENIS) ?: "Tempat Layanan"
        binding.tvJenisTempat.text = intent.getStringExtra(EXTRA_JENIS) ?: ""
        binding.tvNamaTempat.text = namaTempat
        binding.tvAlamatTempat.text = intent.getStringExtra(EXTRA_ALAMAT) ?: ""
        val jam = intent.getStringExtra(EXTRA_JAM)
        binding.tvJamTempat.text = jam ?: ""
        binding.tvJamTempat.isVisible = !jam.isNullOrBlank()

        psikologAdapter = PsikologAdapter { psikolog -> bukaJadwalPsikolog(psikolog) }
        binding.rvPsikolog.layoutManager = LinearLayoutManager(this)
        binding.rvPsikolog.adapter = psikologAdapter

        muatPsikolog()
    }

    private fun muatPsikolog() {
        binding.progressPsikolog.isVisible = true
        binding.tvKosongPsikolog.isVisible = false
        lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.service.getPsikolog(RetrofitClient.API_KEY, "eq.$tempatId")
                psikologAdapter.updateData(daftar)
                binding.tvKosongPsikolog.text = "Belum ada psikolog di tempat ini."
                binding.tvKosongPsikolog.isVisible = daftar.isEmpty()
            } catch (e: Exception) {
                binding.tvKosongPsikolog.text = "Gagal memuat psikolog. Periksa koneksi internet."
                binding.tvKosongPsikolog.isVisible = true
            }
            binding.progressPsikolog.isVisible = false
        }
    }

    private fun bukaJadwalPsikolog(psikolog: Psikolog) {
        val intent = Intent(this, PsikologActivity::class.java).apply {
            putExtra(PsikologActivity.EXTRA_ID, psikolog.id)
            putExtra(PsikologActivity.EXTRA_NAMA, "${psikolog.nama}, ${psikolog.gelar}")
            putExtra(PsikologActivity.EXTRA_SPESIALISASI, psikolog.spesialisasi)
            putExtra(PsikologActivity.EXTRA_PROFIL, psikolog.profil)
            putExtra(PsikologActivity.EXTRA_PENGALAMAN, psikolog.pengalamanTahun)
            putExtra(PsikologActivity.EXTRA_BIAYA, psikolog.biaya)
            putExtra(PsikologActivity.EXTRA_TEMPAT, namaTempat)
        }
        startActivity(intent)
    }

    companion object {
        const val EXTRA_ID = "tempat_id"
        const val EXTRA_NAMA = "tempat_nama"
        const val EXTRA_JENIS = "tempat_jenis"
        const val EXTRA_ALAMAT = "tempat_alamat"
        const val EXTRA_JAM = "tempat_jam"
    }
}
