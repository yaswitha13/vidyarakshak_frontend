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

class TeacherLoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_login)

        val etSchoolCode = findViewById<EditText>(R.id.et_school_code)
        val etClass = findViewById<EditText>(R.id.et_class)
        val etEmail = findViewById<EditText>(R.id.et_email) // Assuming et_email exists in teacher login layout
        val etPassword = findViewById<EditText>(R.id.et_password) // Assuming et_password exists in teacher login layout
        
        var isPasswordVisible = false
        val ivTogglePassword = findViewById<android.widget.ImageView>(R.id.iv_toggle_password)
        ivTogglePassword?.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etPassword?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etPassword?.setSelection(etPassword.text?.length ?: 0)
        }

        // Back button
        findViewById<LinearLayout>(R.id.ll_back).setOnClickListener {
            finish()
        }

        // Sign In button
        findViewById<Button>(R.id.btn_sign_in).setOnClickListener {
            val schoolCode = etSchoolCode?.text?.toString()?.trim() ?: ""
            val enteredClass = etClass?.text?.toString()?.trim() ?: ""
            val email = etEmail?.text?.toString()?.trim() ?: ""
            val password = etPassword?.text?.toString()?.trim() ?: ""

            if (schoolCode.isEmpty() || enteredClass.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all required details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!email.lowercase().endsWith("@gmail.com")) {
                Toast.makeText(this, "Please enter a valid Gmail address (ending with @gmail.com)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- CONNECT TO BACKEND ---
            val url = "${ApiConfig.BASE_URL}/login"

            val jsonBody = JSONObject()
            jsonBody.put("role", "Teacher")
            jsonBody.put("school_code", schoolCode)
            jsonBody.put("class_assigned", enteredClass)
            jsonBody.put("email", email)
            jsonBody.put("password", password)

            val requestQueue = Volley.newRequestQueue(this)

            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    val message = response.optString("message", "Login Successful")
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                    // Normalize and store the assigned class in the session from the backend response
                    val userJson = response.optJSONObject("user")
                    val classFromBackend = userJson?.optString("class_assigned") ?: enteredClass
                    TeacherSession.assignedClass = TeacherSession.normalizeClass(classFromBackend)
                    TeacherSession.teacherName = userJson?.optString("full_name", "Teacher") ?: "Teacher"
                    TeacherSession.teacherEmail = email
                    TeacherSession.currentSchoolCode = schoolCode

                    val premiumIntent = Intent(this, PremiumSubscriptionActivity::class.java)
                    premiumIntent.putExtra("USER_ROLE", "Teacher")
                    startActivity(premiumIntent)
                    finish()
                },
                { error ->
                    var message = "Error connecting to server"
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            val errorJson = JSONObject(String(error.networkResponse.data))
                            message = errorJson.optString("message", message)
                            android.util.Log.e("TeacherLogin", "Server Response Error: $message")
                        } catch (e: Exception) {
                            android.util.Log.e("TeacherLogin", "JSON Parse Error on server response: " + e.message)
                            e.printStackTrace()
                        }
                    } else {
                        android.util.Log.e("TeacherLogin", "Volley Error: " + error.toString())
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            )

            requestQueue.add(jsonObjectRequest)
        }

        // Forgot Password
        findViewById<android.widget.TextView>(R.id.tv_forgot_password).setOnClickListener {
            val intent = Intent(this, ResetPasswordActivity::class.java)
            intent.putExtra("USER_ROLE", "Teacher")
            startActivity(intent)
        }

    }
}
