package com.example.medicgo

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medicgo.databinding.ActivityDiscoveryBinding
import com.google.android.material.tabs.TabLayout
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class Doctor(
    val id: Int,
    val name: String,
    val specialty: String,
    val experience: String,
    val location: String,
    val price: Double
)

class DiscoveryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDiscoveryBinding
    private val allDoctors = mutableListOf<Doctor>()
    private val filteredDoctors = mutableListOf<Doctor>()
    private lateinit var adapter: DoctorAdapter
    private var selectedCategory = "ALL"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiscoveryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("USER", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""

        if (token.isEmpty()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Setup RecyclerView
        adapter = DoctorAdapter(
            doctors = filteredDoctors,
            onBookClick = { doctor ->
                Toast.makeText(this, "Detail / Book: ${doctor.name}", Toast.LENGTH_SHORT).show()
            },
            onSaveClick = { doctor ->
                saveDoctor(token, doctor.id)
            }
        )
        binding.rvDoctors.layoutManager = LinearLayoutManager(this)
        binding.rvDoctors.adapter = adapter

        // Ambil data dokter dari API
        fetchDoctors()

        // Filter Pencarian
        binding.etSearchDoctor.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilter()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter Kategori ChipGroup
        binding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when (checkedIds.firstOrNull()) {
                R.id.chipGeneral -> "GENERAL"
                R.id.chipSpecialist -> "SPECIALIST"
                else -> "ALL"
            }
            applyFilter()
        }

        
        binding.bottomNav.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {

                    }
                    1 -> {
                        Toast.makeText(this@DiscoveryActivity, "Layout My Appointments belum dibuat", Toast.LENGTH_SHORT).show()
                        binding.bottomNav.getTabAt(0)?.select()
                    }
                    2 -> {
                        Toast.makeText(this@DiscoveryActivity, "Layout Profile belum dibuat", Toast.LENGTH_SHORT).show()
                        binding.bottomNav.getTabAt(0)?.select()
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun fetchDoctors() {
        thread {
            try {
                val connection = URL("http://10.0.2.2:5000/medicgo-api/v1/doctors?page=1&size=50")
                    .openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().readText()
                    val jsonObj = JSONObject(responseText)
                    val dataArray = jsonObj.getJSONArray("data")

                    val tempList = mutableListOf<Doctor>()
                    for (i in 0 until dataArray.length()) {
                        val item = dataArray.getJSONObject(i)
                        tempList.add(
                            Doctor(
                                id = item.getInt("id"),
                                name = item.getString("name"),
                                specialty = item.getString("specialty"),
                                experience = item.getString("experience"),
                                location = item.getString("location"),
                                price = item.getDouble("price")
                            )
                        )
                    }

                    runOnUiThread {
                        allDoctors.clear()
                        allDoctors.addAll(tempList)
                        applyFilter()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Gagal memuat dokter: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun applyFilter() {
        val keyword = binding.etSearchDoctor.text.toString().trim().lowercase()

        val result = allDoctors.filter { doctor ->
            val matchKeyword = doctor.name.lowercase().contains(keyword) ||
                    doctor.specialty.lowercase().contains(keyword) ||
                    doctor.location.lowercase().contains(keyword)

            val matchCategory = when (selectedCategory) {
                "GENERAL" -> doctor.specialty.lowercase().contains("general")
                "SPECIALIST" -> !doctor.specialty.lowercase().contains("general")
                else -> true
            }

            matchKeyword && matchCategory
        }

        filteredDoctors.clear()
        filteredDoctors.addAll(result)
        adapter.notifyDataSetChanged()
    }

    private fun saveDoctor(token: String, doctorId: Int) {
        thread {
            try {
                val connection = URL("http://10.0.2.2:5000/medicgo-api/v1/saved-doctors")
                    .openConnection() as HttpURLConnection
                connection.doOutput = true
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")

                val body = JSONObject().apply {
                    put("doctorId", doctorId)
                }

                connection.outputStream.use { os ->
                    os.write(body.toString().toByteArray())
                }

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    runOnUiThread {
                        Toast.makeText(this, "Doctor saved successfully.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}