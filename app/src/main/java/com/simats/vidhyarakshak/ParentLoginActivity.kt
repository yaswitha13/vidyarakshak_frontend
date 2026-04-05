package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ParentLoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_login)

        val etSchoolCode = findViewById<EditText>(R.id.et_school_code)
        val etStudentId = findViewById<EditText>(R.id.et_student_id)
        val etPassword = findViewById<EditText>(R.id.et_password)
        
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
        val btnSignIn = findViewById<Button>(R.id.btn_sign_in)
        val tvForgotPassword = findViewById<TextView>(R.id.tv_forgot_password)
        val llBack = findViewById<LinearLayout>(R.id.ll_back)

        llBack.setOnClickListener {
            finish()
        }

        btnSignIn.setOnClickListener {
            val schoolCodeInput = etSchoolCode?.text?.toString()?.trim() ?: ""
            val rollNoInput = etStudentId?.text?.toString()?.trim() ?: ""
            val passwordInput = etPassword?.text?.toString()?.trim() ?: ""

            if (schoolCodeInput.isEmpty() || rollNoInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- CONNECT TO BACKEND ---
            val url = "${ApiConfig.BASE_URL}/login"

            val jsonBody = JSONObject()
            jsonBody.put("role", "Parent")
            jsonBody.put("school_code", schoolCodeInput)
            jsonBody.put("roll_no", rollNoInput)
            jsonBody.put("password", passwordInput)

            val requestQueue = Volley.newRequestQueue(this)

            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    val message = response.optString("message", "Login Successful")
                    
                    // Extract exact matched student info from backend response
                    val studentData = response.optJSONObject("student_data")
                    if (studentData != null) {
                        ParentSession.studentId = studentData.optString("id", "")
                        ParentSession.currentRollNo = studentData.optString("roll_no", "")
                        ParentSession.currentSchoolCode = studentData.optString("school_code", "")
                        
                        android.util.Log.d("ParentLogin", "Login Match: Student ID ${ParentSession.studentId}, Roll: ${ParentSession.currentRollNo}")

                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        val premiumIntent = Intent(this, PremiumSubscriptionActivity::class.java)
                        premiumIntent.putExtra("USER_ROLE", "Parent")
                        startActivity(premiumIntent)
                        finish()
                    } else {
                        Toast.makeText(this, "Student data not found in response", Toast.LENGTH_SHORT).show()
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

        tvForgotPassword.setOnClickListener {
            val intent = Intent(this, ResetPasswordActivity::class.java)
            intent.putExtra("USER_ROLE", "Parent")
            startActivity(intent)
        }
    }
}
