package com.example.betterself.jurnal

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.betterself.R
import com.example.betterself.data.AppDatabase
import com.example.betterself.data.entity.JurnalEntity
import com.example.betterself.databinding.ActivityJurnalFormBinding
import com.example.betterself.util.terapkanInsetSistem
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import com.example.betterself.util.usernameLogin

// Satu form untuk TAMBAH dan EDIT jurnal (pola hasExtra("id") seperti form di modul P13)
class JurnalFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJurnalFormBinding
    private lateinit var db: AppDatabase

    private var isEdit = false
    private var jurnalId = 0
    private var createdAtLama = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityJurnalFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.terapkanInsetSistem()

        db = AppDatabase.getInstance(this)

        binding.btnBack.setOnClickListener { finish() }

        isEdit = intent.hasExtra(EXTRA_ID)
        if (isEdit) {
            // Mode edit: isi form dengan data jurnal lama
            jurnalId = intent.getIntExtra(EXTRA_ID, 0)
            createdAtLama = intent.getLongExtra(EXTRA_CREATED_AT, System.currentTimeMillis())
            binding.tvJudulHalaman.text = "Edit Jurnal Refleksi"
            binding.etTitle.setText(intent.getStringExtra(EXTRA_TITLE))
            binding.etContent.setText(intent.getStringExtra(EXTRA_CONTENT))
            binding.btnSimpanJurnal.text = "Simpan Perubahan"
        }
        // Mood bisa datang dari jurnal yang diedit atau dari emoji di Beranda
        intent.getStringExtra(EXTRA_MOOD)?.let { pilihChipMood(it) }

        binding.btnSimpanJurnal.setOnClickListener { simpan() }
    }

    private fun pilihChipMood(mood: String) {
        val idChip = when (mood) {
            "Fantastic" -> R.id.chipFantastic
            "Great" -> R.id.chipGreat
            "Okay" -> R.id.chipOkay
            "Not Good" -> R.id.chipNotGood
            "Sad" -> R.id.chipSad
            else -> return
        }
        binding.chipGroupMood.check(idChip)
    }

    private fun simpan() {
        val title = binding.etTitle.text.toString().trim()
        val content = binding.etContent.text.toString().trim()
        val mood = findViewById<Chip>(binding.chipGroupMood.checkedChipId)?.text?.toString() ?: "Fantastic"

        if (title.isBlank() || content.isBlank()) {
            Toast.makeText(this, "Judul dan isi catatan wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSimpanJurnal.isEnabled = false
        lifecycleScope.launch {
            try {
                if (isEdit) {
                    // Tanggal dibuat tetap memakai tanggal lama agar kalender mood tidak bergeser
                    db.jurnalDao().update(
                        JurnalEntity(
                            id = jurnalId,
                            mood = mood,
                            title = title,
                            content = content,
                            createdAt = createdAtLama,
                            username = usernameLogin()
                        )
                    )
                    Toast.makeText(this@JurnalFormActivity, "Perubahan tersimpan!", Toast.LENGTH_SHORT).show()
                } else {
                    db.jurnalDao().insert(
                        JurnalEntity(
                            mood = mood,
                            title = title,
                            content = content,
                            username = usernameLogin()
                        )
                    )
                    Toast.makeText(this@JurnalFormActivity, "Refleksi tersimpan!", Toast.LENGTH_SHORT).show()
                }
                finish()
            } catch (e: Exception) {
                binding.btnSimpanJurnal.isEnabled = true
                Toast.makeText(this@JurnalFormActivity, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "jurnal_id"
        const val EXTRA_MOOD = "jurnal_mood"
        const val EXTRA_TITLE = "jurnal_title"
        const val EXTRA_CONTENT = "jurnal_content"
        const val EXTRA_CREATED_AT = "jurnal_created_at"
    }
}
