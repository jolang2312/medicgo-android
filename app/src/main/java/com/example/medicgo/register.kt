package com.example.medicgo

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.medicgo.databinding.ActivityRegisterBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class register : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Kembali ke MainActivity (Login)
        binding.tvLoginLink.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPass = binding.etConfirmPassword.text.toString()

            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPass) {
                Toast.makeText(this, "Password dan konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val generatedUsername = email.substringBefore("@")

            thread {
                try {
                    val connection = URL("http://10.0.2.2:5000/medicgo-api/v1/users/register")
                        .openConnection() as HttpURLConnection
                    connection.doOutput = true
                    connection.requestMethod = "POST"
                    connection.setRequestProperty("Content-Type", "application/json")

                    val jsonBody = JSONObject().apply {
                        put("username", generatedUsername)
                        put("fullName", fullName)
                        put("email", email)
                        put("phone", phone)
                        put("password", password)
                    }

                    connection.outputStream.use { os ->
                        os.write(jsonBody.toString().toByteArray())
                    }

                    if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                        runOnUiThread {
                            Toast.makeText(this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    } else {
                        val errText = connection.errorStream?.bufferedReader()?.readText() ?: "Registrasi gagal"
                        runOnUiThread {
                            Toast.makeText(this, errText, Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}