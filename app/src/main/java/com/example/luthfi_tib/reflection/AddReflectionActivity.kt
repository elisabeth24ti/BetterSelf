package com.example.luthfi_tib.reflection

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.luthfi_tib.data.AppDatabase
import com.example.luthfi_tib.data.entity.ReflectionEntity
import com.example.luthfi_tib.databinding.ActivityAddReflectionBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class AddReflectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddReflectionBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddReflectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(this)

        binding.btnSaveReflection.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()
            val selectedChipId = binding.chipGroupMood.checkedChipId
            val mood = findViewById<Chip>(selectedChipId)?.text?.toString() ?: "Fantastic"

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(this, "Judul dan isi catatan wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSaveReflection.isEnabled = false
            lifecycleScope.launch {
                try {
                    db.reflectionDao().insert(
                        ReflectionEntity(
                            mood = mood,
                            title = title,
                            content = content
                        )
                    )
                    Toast.makeText(this@AddReflectionActivity, "Refleksi tersimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    binding.btnSaveReflection.isEnabled = true
                    Toast.makeText(this@AddReflectionActivity, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}