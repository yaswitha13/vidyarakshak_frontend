package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ResetPasswordActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        val backToLogin: LinearLayout = findViewById(R.id.ll_back_to_login)
        val sendOtpButton: Button = findViewById(R.id.btn_send_otp)
        val emailField: EditText = findViewById(R.id.et_email)

        // The role of the user requesting a reset (Admin, Teacher, Parent)
        val userRole = intent.getStringExtra("USER_ROLE") ?: "Teacher"

        backToLogin.setOnClickListener {
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        sendOtpButton.setOnClickListener {
            val email = emailField.text.toString().trim()
            if (email.isNotEmpty()) {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "Please enter a valid email address containing '@'", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Add loading state
                sendOtpButton.isEnabled = false
                sendOtpButton.text = "Sending OTP..."
                
                val url = "${ApiConfig.BASE_URL}/api/forgot-password"

                val jsonBody = JSONObject()
                jsonBody.put("email", email)
                jsonBody.put("role", userRole)

                val requestQueue = Volley.newRequestQueue(this)
                val jsonObjectRequest = JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    { response ->
                        sendOtpButton.isEnabled = true
                        sendOtpButton.text = "Send OTP"
                        Toast.makeText(this, response.optString("message", "OTP sent successfully"), Toast.LENGTH_SHORT).show()
                        val verificationIntent = Intent(this, VerifyOtpActivity::class.java)
                        verificationIntent.putExtra("USER_EMAIL", email)
                        verificationIntent.putExtra("USER_ROLE", userRole)
                        startActivity(verificationIntent)
                    },
                    { error ->
                        sendOtpButton.isEnabled = true
                        sendOtpButton.text = "Send OTP"
                        var message = "Error generating OTP"
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            try {
                                val errorJson = JSONObject(String(error.networkResponse.data))
                                message = errorJson.optString("message", message)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                )

                requestQueue.add(jsonObjectRequest)

            } else {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
