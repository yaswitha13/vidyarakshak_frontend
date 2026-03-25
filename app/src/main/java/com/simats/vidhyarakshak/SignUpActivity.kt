package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

import android.view.View
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class SignUpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        val etEmail = findViewById<EditText>(R.id.et_email)
        val etSchoolCode = findViewById<EditText>(R.id.et_school_code)
        val etClass = findViewById<EditText>(R.id.et_class)
        val etRollNo = findViewById<EditText>(R.id.et_student_id)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val etConfirmPassword = findViewById<EditText>(R.id.et_confirm_password)
        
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

        var isConfirmPasswordVisible = false
        val ivToggleConfirmPassword = findViewById<android.widget.ImageView>(R.id.iv_toggle_confirm_password)
        ivToggleConfirmPassword?.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                etConfirmPassword?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                etConfirmPassword?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_closed)
            }
            etConfirmPassword?.setSelection(etConfirmPassword.text?.length ?: 0)
        }
        val btnCreateAccount = findViewById<Button>(R.id.btn_create_account)
        
        val llClass = findViewById<LinearLayout>(R.id.ll_class_assigned)
        val llRollNo = findViewById<LinearLayout>(R.id.ll_student_id)
        val llEmail = findViewById<LinearLayout>(R.id.ll_email_container)

        // Hardcode visibility for Parent role
        llClass?.visibility = View.GONE
        llRollNo?.visibility = View.VISIBLE
        llEmail?.visibility = View.GONE

        findViewById<android.view.View>(R.id.ll_back).setOnClickListener {
            finish()
        }

        btnCreateAccount.setOnClickListener {
            val email = etEmail?.text?.toString()?.trim() ?: ""
            val schoolCode = etSchoolCode?.text?.toString()?.trim() ?: ""
            val classAssigned = etClass?.text?.toString()?.trim() ?: ""
            val rollNoInput = etRollNo?.text?.toString()?.trim() ?: ""
            val password = etPassword?.text?.toString()?.trim() ?: ""
            val confirmPassword = etConfirmPassword?.text?.toString()?.trim() ?: ""
            val selectedRole = "Parent"

            if (schoolCode.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please enter all required details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole != "Parent" && email.isEmpty()) {
                Toast.makeText(this, "Please enter email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole != "Parent" && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email address containing '@'", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole == "Teacher" && classAssigned.isEmpty()) {
                Toast.makeText(this, "Please enter your assigned class", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole == "Parent" && rollNoInput.isEmpty()) {
                Toast.makeText(this, "Please enter Roll No", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$"
            if (!password.matches(Regex(passwordPattern))) {
                Toast.makeText(this, "Password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // --- CONNECT TO BACKEND ---
            val url = "${ApiConfig.BASE_URL}/signup"
            
            val jsonBody = JSONObject()
            jsonBody.put("full_name", if (selectedRole == "Parent") "Parent of $rollNoInput" else "Teacher")
            jsonBody.put("email", if (selectedRole == "Parent") JSONObject.NULL else email)
            jsonBody.put("password", password)
            jsonBody.put("confirm_password", confirmPassword)
            jsonBody.put("role", selectedRole)
            jsonBody.put("school_code", schoolCode)
            jsonBody.put("class_assigned", if (selectedRole == "Teacher") classAssigned else JSONObject.NULL)
            jsonBody.put("roll_no", if (selectedRole == "Parent") rollNoInput else JSONObject.NULL)

            val requestQueue = Volley.newRequestQueue(this)
            
            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    val message = response.optString("message", "Success")
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    finish()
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
    }
}
