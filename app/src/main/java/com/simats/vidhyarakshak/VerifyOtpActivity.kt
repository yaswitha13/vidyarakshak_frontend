package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class VerifyOtpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_otp)

        val btnVerifyOtp: Button = findViewById(R.id.btn_verify_otp)
        val tvChangeEmail: TextView = findViewById(R.id.tv_change_email)
        val llBackToLogin: LinearLayout = findViewById(R.id.ll_back_to_login)

        val etOtp1: android.widget.EditText = findViewById(R.id.et_otp_1)
        val etOtp2: android.widget.EditText = findViewById(R.id.et_otp_2)
        val etOtp3: android.widget.EditText = findViewById(R.id.et_otp_3)
        val etOtp4: android.widget.EditText = findViewById(R.id.et_otp_4)
        val etOtp5: android.widget.EditText = findViewById(R.id.et_otp_5)
        val etOtp6: android.widget.EditText = findViewById(R.id.et_otp_6)

        val otps = arrayOf(etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6)

        for (i in otps.indices) {
            otps[i].addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: android.text.Editable?) {
                    if (s?.length == 1 && i < otps.size - 1) {
                        otps[i + 1].requestFocus()
                    } else if (s?.length == 0 && i > 0) {
                        otps[i - 1].requestFocus()
                    }
                }
            })
            
            // Handle backspace when field is already empty
            otps[i].setOnKeyListener { _, keyCode, event ->
                if (event.action == android.view.KeyEvent.ACTION_DOWN && keyCode == android.view.KeyEvent.KEYCODE_DEL) {
                    if (otps[i].text.isEmpty() && i > 0) {
                        otps[i - 1].requestFocus()
                        otps[i - 1].text.clear()
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }

        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""
        val userRole = intent.getStringExtra("USER_ROLE") ?: "Teacher"


        btnVerifyOtp.setOnClickListener {
            val otpCode = "${etOtp1.text}${etOtp2.text}${etOtp3.text}${etOtp4.text}${etOtp5.text}${etOtp6.text}".trim()

            if (otpCode.length == 6) {
                val url = "${ApiConfig.BASE_URL}/api/verify-otp"

                val jsonBody = org.json.JSONObject()
                jsonBody.put("email", userEmail)
                jsonBody.put("role", userRole)
                jsonBody.put("otp_code", otpCode)

                val requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)
                val jsonObjectRequest = com.android.volley.toolbox.JsonObjectRequest(
                    com.android.volley.Request.Method.POST, url, jsonBody,
                    { response ->
                        Toast.makeText(this, response.optString("message", "OTP Verified successfully!"), Toast.LENGTH_SHORT).show()
                        val nextIntent = Intent(this, CreateNewPasswordActivity::class.java)
                        nextIntent.putExtra("USER_EMAIL", userEmail)
                        nextIntent.putExtra("USER_ROLE", userRole)
                        nextIntent.putExtra("OTP_CODE", otpCode)
                        startActivity(nextIntent)
                        finish()
                    },
                    { error ->
                        var message = "Invalid or expired OTP"
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            try {
                                val errorJson = org.json.JSONObject(String(error.networkResponse.data))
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
                Toast.makeText(this, "Please enter all 6 digits of the OTP", Toast.LENGTH_SHORT).show()
            }
        }

        tvChangeEmail.setOnClickListener {
            // Navigates back allowing user to type different email
            finish()
        }

        val tvTimer: TextView = findViewById(R.id.tv_timer)
        val tvResendLabel: TextView = findViewById(R.id.tv_change_email) // Reuse or find actual resend text if it exists

        // Start 55 second countdown timer
        var timer = object : android.os.CountDownTimer(55000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTimer.text = "${millisUntilFinished / 1000}s"
                tvTimer.isClickable = false
            }

            override fun onFinish() {
                tvTimer.text = "Resend"
                tvTimer.isClickable = true
            }
        }.start()

        tvTimer.setOnClickListener {
            if (tvTimer.text == "Resend") {
                // Trigger resend via Volley
                val url = "${ApiConfig.BASE_URL}/api/forgot-password"
                val jsonBody = org.json.JSONObject()
                jsonBody.put("email", userEmail)
                jsonBody.put("role", userRole)

                val requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)
                val jsonObjectRequest = com.android.volley.toolbox.JsonObjectRequest(
                    com.android.volley.Request.Method.POST, url, jsonBody,
                    { response ->
                        Toast.makeText(this, "OTP Resent successfully", Toast.LENGTH_SHORT).show()
                        timer.start() // Restart the timer
                    },
                    { error ->
                        Toast.makeText(this, "Failed to resend OTP", Toast.LENGTH_SHORT).show()
                        timer.start()
                    }
                )
                requestQueue.add(jsonObjectRequest)
            }
        }

        llBackToLogin.setOnClickListener {
            // Clears stack back to Role Selection Activity
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}
