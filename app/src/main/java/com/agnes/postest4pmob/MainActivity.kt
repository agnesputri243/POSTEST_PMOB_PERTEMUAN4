package com.agnes.postest4pmob

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.agnes.postest4pmob.data.AppDatabase
import com.agnes.postest4pmob.data.Warga
import com.agnes.postest4pmob.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        val statuses = listOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatus.adapter = adapter

        binding.btnSave.setOnClickListener {
            binding.btnSave.isEnabled = false
            saveData()
        }

        binding.btnReset.setOnClickListener {
            resetForm()
            lifecycleScope.launch(Dispatchers.IO) {
                db.wargaDao().deleteAll()
                withContext(Dispatchers.Main) {
                    displayList()
                    showMessage("Semua data dihapus!")
                }
            }
        }

        lifecycleScope.launch { displayList() }
    }

    private fun resetForm() {
        binding.etName.setText("")
        binding.etNIK.setText("")
        binding.etKabupaten.setText("")
        binding.etKecamatan.setText("")
        binding.etDesa.setText("")
        binding.etRT.setText("")
        binding.etRW.setText("")
        binding.rgGender.clearCheck()
        binding.spStatus.setSelection(0)
    }

    private fun saveData() {
        val name = binding.etName.text.toString().trim()
        val nik = binding.etNIK.text.toString().trim()
        val kab = binding.etKabupaten.text.toString().trim()
        val kec = binding.etKecamatan.text.toString().trim()
        val desa = binding.etDesa.text.toString().trim()
        val rt = binding.etRT.text.toString().trim()
        val rw = binding.etRW.text.toString().trim()

        val gender = when (binding.rgGender.checkedRadioButtonId) {
            binding.rbMale.id -> "Laki-Laki"
            binding.rbFemale.id -> "Perempuan"
            else -> ""
        }

        val status = binding.spStatus.selectedItem?.toString() ?: ""

        if (name.isEmpty() || nik.isEmpty() || kab.isEmpty() || kec.isEmpty() ||
            desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || gender.isEmpty()
        ) {
            showMessage("Semua data harus diisi!")
            binding.btnSave.isEnabled = true
            return
        }

        val warga = Warga(
            name = name,
            nik = nik,
            kabupaten = kab,
            kecamatan = kec,
            desa = desa,
            rt = rt,
            rw = rw,
            gender = gender,
            status = status
        )

        lifecycleScope.launch(Dispatchers.IO) {
            db.wargaDao().insert(warga)
            withContext(Dispatchers.Main) {
                displayList()
                resetForm()
                showMessage("Data disimpan!")
                binding.btnSave.isEnabled = true
            }
        }
    }

    private fun displayList() {
        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.wargaDao().getAll()
            val sb = StringBuilder("Daftar Warga Negara:\n\n")

            if (list.isEmpty()) {
                sb.append("(belum ada data)\n")
            } else {
                list.forEachIndexed { index, w ->
                    sb.append("${index + 1}. ${w.name} (${w.gender}) - ${w.status}\n")
                    sb.append("NIK: ${w.nik}\n")
                    sb.append("Alamat: RT ${w.rt}/RW ${w.rw}, ${w.desa}, ${w.kecamatan}, ${w.kabupaten}\n\n")
                }
            }

            withContext(Dispatchers.Main) {
                binding.tvList.text = sb.toString()
            }
        }
    }

    private fun showMessage(msg: String) {
        Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
    }
}
