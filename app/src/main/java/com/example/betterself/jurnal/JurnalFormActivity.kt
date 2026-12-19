package com.example.betterself.jurnal

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.betterself.R
import com.example.betterself.data.AppDatabase
import com.example.betterself.data.entity.JurnalEntity
import com.example.betterself.databinding.ActivityJurnalFormBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class JurnalFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJurnalFormBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityJurnalFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // PERBAIKAN 1: atur jarak atas/bawah/kiri/kanan
        val root = findViewById<View>(R.id.main)
        val padKiri = root.paddingLeft
        val padAtas = root.paddingTop
        val padKanan = root.paddingRight
        val padBawah = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                padKiri + bars.left,
                padAtas + bars.top,
                padKanan + bars.right,
                padBawah + bars.bottom
            )
            insets
        }

        db = AppDatabase.getInstance(this)

        // PERBAIKAN 2: fungsi tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSimpanJurnal.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()
            val selectedChipId = binding.chipGroupMood.checkedChipId
            val mood = findViewById<Chip>(selectedChipId)?.text?.toString() ?: "Fantastic"

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(this, "Judul dan isi catatan wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSimpanJurnal.isEnabled = false
            lifecycleScope.launch {
                try {
                    db.jurnalDao().insert(
                        JurnalEntity(
                            mood = mood,
                            title = title,
                            content = content
                        )
                    )
                    Toast.makeText(this@JurnalFormActivity, "Refleksi tersimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    binding.btnSimpanJurnal.isEnabled = true
                    Toast.makeText(this@JurnalFormActivity, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}