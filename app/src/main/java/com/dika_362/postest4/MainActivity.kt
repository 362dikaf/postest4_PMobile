package com.dika_362.postest4

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.dika_362.postest4.data.Warga
import com.dika_362.postest4.data.WargaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var dao: com.dika_362.postest4.data.WargaDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val db = WargaDatabase.getDatabase(this)
        dao = db.wargaDao()

        val etNama = findViewById<EditText>(R.id.etNama)
        val etNik = findViewById<EditText>(R.id.etNik)
        val etKabupaten = findViewById<EditText>(R.id.etKabupaten)
        val etKecamatan = findViewById<EditText>(R.id.etKecamatan)
        val etDesa = findViewById<EditText>(R.id.etDesa)
        val etRt = findViewById<EditText>(R.id.etRt)
        val etRw = findViewById<EditText>(R.id.etRw)
        val rgJenisKelamin = findViewById<RadioGroup>(R.id.rgJenisKelamin)
        val rbLaki = findViewById<RadioButton>(R.id.rbLaki)
        val rbPerempuan = findViewById<RadioButton>(R.id.rbPerempuan)
        val spStatus = findViewById<Spinner>(R.id.spStatus)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val tvDaftarWarga = findViewById<TextView>(R.id.tvDaftarWarga)

        // Tombol Simpan
        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val nik = etNik.text.toString().trim()
            val kabupaten = etKabupaten.text.toString().trim()
            val kecamatan = etKecamatan.text.toString().trim()
            val desa = etDesa.text.toString().trim()
            val rtStr = etRt.text.toString().trim()
            val rwStr = etRw.text.toString().trim()

            val jk = if (rbLaki.isChecked) "Laki-Laki" else "Perempuan"
            val status = spStatus.selectedItem.toString()

            // Validasi
            if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() ||
                kecamatan.isEmpty() || desa.isEmpty() || rtStr.isEmpty() || rwStr.isEmpty()) {
                Toast.makeText(this@MainActivity, "Isi semua field!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (nik.length != 16 || !nik.all { it.isDigit() }) {
                Toast.makeText(this@MainActivity, "NIK harus 16 digit angka!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val rt = rtStr.toIntOrNull()
            if (rt == null || rtStr.length > 3) {
                Toast.makeText(this@MainActivity, "RT harus angka dan maksimal 3 digit!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val rw = rwStr.toIntOrNull()
            if (rw == null || rwStr.length > 3) {
                Toast.makeText(this@MainActivity, "RW harus angka dan maksimal 3 digit!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                dao.insertWarga(Warga(
                    nama = nama,
                    nik = nik,
                    kabupaten = kabupaten,
                    kecamatan = kecamatan,
                    desa = desa,
                    rt = rt,
                    rw = rw,
                    jenisKelamin = jk,
                    statusPernikahan = status
                ))
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    clearInputs()
                    tampilkanDaftarWarga()
                }
            }
        }

        // Tombol Reset
        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Konfirmasi")
                .setMessage("Yakin hapus semua data warga?")
                .setPositiveButton("Ya") { _, _ ->
                    lifecycleScope.launch(Dispatchers.IO) {
                        dao.deleteAll()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, "Semua data dihapus!", Toast.LENGTH_SHORT).show()
                            tampilkanDaftarWarga()
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Tampilkan data awal
        tampilkanDaftarWarga()
    }

    private fun clearInputs() {
        findViewById<EditText>(R.id.etNama).text.clear()
        findViewById<EditText>(R.id.etNik).text.clear()
        findViewById<EditText>(R.id.etKabupaten).text.clear()
        findViewById<EditText>(R.id.etKecamatan).text.clear()
        findViewById<EditText>(R.id.etDesa).text.clear()
        findViewById<EditText>(R.id.etRt).text.clear()
        findViewById<EditText>(R.id.etRw).text.clear()
        findViewById<RadioGroup>(R.id.rgJenisKelamin).clearCheck()
        findViewById<Spinner>(R.id.spStatus).setSelection(0)
    }

    private fun tampilkanDaftarWarga() {
        lifecycleScope.launch(Dispatchers.IO) {
            val list = dao.getAllWarga()
            withContext(Dispatchers.Main) {
                val tv = findViewById<TextView>(R.id.tvDaftarWarga)
                if (list.isEmpty()) {
                    tv.text = "Daftar Warga Negara:\nBelum ada data warga yang tersimpan."
                } else {
                    val sb = StringBuilder("Daftar Warga Negara:\n")
                    list.forEachIndexed { i, w ->
                        sb.append("${i + 1}. ${w.nama} (${w.jenisKelamin}) - ${w.statusPernikahan}\n")
                        sb.append("   NIK: ${w.nik}\n")
                        sb.append("   Alamat: RT ${w.rt}/RW ${w.rw}, ${w.desa}, ${w.kecamatan}, ${w.kabupaten}\n\n")
                    }
                    tv.text = sb.toString()
                }
            }
        }
    }
}