package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

class CreateNewPasswordActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_new_password)

        val btnResetPassword: Button = findViewById(R.id.btn_reset_password)
        val llBackToLogin: LinearLayout = findViewById(R.id.ll_back_to_login)
        val etNewPass: EditText = findViewById(R.id.et_new_password)
        val etConfirmPass: EditText = findViewById(R.id.et_confirm_password)
        
        var isNewPasswordVisible = false
        val ivToggleNewPassword = findViewById<android.widget.ImageView>(R.id.iv_toggle_new_password)
        ivToggleNewPassword?.setOnClickListener {
            isNewPasswordVisible = !isNewPasswordVisible
            if (isNewPasswordVisible) {
                etNewPass.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleNewPassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etNewPass.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleNewPassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etNewPass.setSelection(etNewPass.text.length)
        }

        var isConfirmPasswordVisible = false
        val ivToggleConfirmPassword = findViewById<android.widget.ImageView>(R.id.iv_toggle_confirm_password)
        ivToggleConfirmPassword?.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                etConfirmPass.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etConfirmPass.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etConfirmPass.setSelection(etConfirmPass.text.length)
        }

        val userEmail = intent.getStringExtra("USER_EMAIL") ?: ""
        val userRole = intent.getStringExtra("USER_ROLE") ?: "Teacher"
        val otpCode = intent.getStringExtra("OTP_CODE") ?: ""

        btnResetPassword.setOnClickListener {
            val p1 = etNewPass.text.toString()
            val p2 = etConfirmPass.text.toString()

            if (p1 != p2) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$"
            if (!p1.matches(Regex(passwordPattern))) {
                Toast.makeText(this, "Password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val url = "${ApiConfig.BASE_URL}/api/reset-password"

            val jsonBody = org.json.JSONObject()
            jsonBody.put("email", userEmail)
            jsonBody.put("role", userRole)
            jsonBody.put("otp_code", otpCode)
            jsonBody.put("new_password", p1)

            val requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this)
            val jsonObjectRequest = com.android.volley.toolbox.JsonObjectRequest(
                com.android.volley.Request.Method.POST, url, jsonBody,
                { response ->
                    Toast.makeText(this, response.optString("message", "Password Reset Successful"), Toast.LENGTH_SHORT).show()
                    val nextIntent = Intent(this, PasswordResetSuccessfulActivity::class.java)
                    startActivity(nextIntent)
                    finish()
                },
                { error ->
                    var message = "Error resetting password"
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
        }

        llBackToLogin.setOnClickListener {
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}
