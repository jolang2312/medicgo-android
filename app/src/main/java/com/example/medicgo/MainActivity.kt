package com.example.medicgo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.medicgo.databinding.ActivityMainBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val prefs = getSharedPreferences("USER", MODE_PRIVATE)
        val savedToken = prefs.getString("token", "")

        if (!savedToken.isNullOrEmpty()) {
            startActivity(Intent(this, DiscoveryActivity::class.java))
            finish()
            return
        }


        binding.tvRegisterNow.setOnClickListener {
            startActivity(Intent(this, register::class.java))
        }


        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            thread {
                try {
                    val connection = URL("http://10.0.2.2:5000/medicgo-api/v1/users/login")
                        .openConnection() as HttpURLConnection

                    connection.doOutput = true
                    connection.requestMethod = "POST"
                    connection.setRequestProperty("Content-Type", "application/json")

                    val jsonBody = JSONObject().apply {
                        put("email", email)
                        put("password", password)
                    }

                    connection.outputStream.use { os ->
                        os.write(jsonBody.toString().toByteArray())
                    }

                    val responseCode = connection.responseCode
                    Log.d("responseCode", responseCode.toString())

                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        val bodyResponse = connection.inputStream.bufferedReader().readText()
                        val bodyJson = JSONObject(bodyResponse)
                        val data = bodyJson.getJSONObject("data")
                        val token = data.getString("token")
                        val role = data.getString("role")

                        runOnUiThread {
                            if (role.lowercase() != "patient") {
                                Toast.makeText(this, "Akses ditolak. Hanya untuk pasien.", Toast.LENGTH_LONG).show()
                                return@runOnUiThread
                            }

                            val editor = prefs.edit()
                            editor.putString("token", token)
                            editor.apply()

                            Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, DiscoveryActivity::class.java))
                            finish()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this, "Login gagal! Periksa email atau password.", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this, "Error koneksi: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}