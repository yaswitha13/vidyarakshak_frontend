package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class AdminLoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        val llBack: android.widget.LinearLayout = findViewById(R.id.ll_back)
        val etEmail: EditText = findViewById(R.id.et_email)
        val etSchoolCode: EditText = findViewById(R.id.et_school_code)
        val etPassword: EditText = findViewById(R.id.et_password)
        
        var isPasswordVisible = false
        val ivTogglePassword = findViewById<android.widget.ImageView>(R.id.iv_toggle_password)
        ivTogglePassword?.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etPassword.setSelection(etPassword.text.length)
        }
        val loginButton: Button = findViewById(R.id.btn_sign_in)

        llBack.setOnClickListener {
            finish()
        }

        loginButton.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val schoolCode = etSchoolCode.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || schoolCode.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all the details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!email.lowercase().endsWith("@gmail.com")) {
                Toast.makeText(this, "Please enter a valid Gmail address (ending with @gmail.com)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- CONNECT TO BACKEND ---
            val url = "${ApiConfig.BASE_URL}/login"

            val jsonBody = JSONObject()
            jsonBody.put("email", email)
            jsonBody.put("school_code", schoolCode)
            jsonBody.put("password", password)

            val requestQueue = Volley.newRequestQueue(this)

            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    val message = response.optString("message", "Login Successful")
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                    // Save session data
                    AdminProfileRepository.schoolCode = schoolCode
                    AdminProfileRepository.loggedInEmail = email

                    // Fetch profile from backend before transitioning
                    AdminProfileRepository.fetchProfile(this, email) { success ->
                        val premiumIntent = Intent(this, PremiumSubscriptionActivity::class.java)
                        premiumIntent.putExtra("USER_ROLE", "Admin")
                        startActivity(premiumIntent)
                        finish()
                    }
                },
                { error ->
                    var message = "Error connecting to server"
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
        }

        // Forgot password explicitly removed for Admins for security reasons
    }
}
