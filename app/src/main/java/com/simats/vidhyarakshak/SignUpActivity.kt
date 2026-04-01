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

        // Auto-fill and lock School Code if Admin is logged in
        if (!AdminProfileRepository.schoolCode.isNullOrEmpty()) {
            etSchoolCode.setText(AdminProfileRepository.schoolCode)
            etSchoolCode.isFocusable = false
            etSchoolCode.isClickable = false
            etSchoolCode.isEnabled = false
            etSchoolCode.alpha = 0.7f
        }

        // --- REAL-TIME VALIDATION ---
        ValidationUtils.attachRealTimeValidation(etEmail, "email") {}
        ValidationUtils.attachRealTimeValidation(etSchoolCode, "required") { isValid ->
            if (isValid) {
                val roll = etRollNo.text.toString().trim()
                val school = etSchoolCode.text.toString().trim()
                if (roll.isNotEmpty() && school.isNotEmpty()) {
                    lastRollChecked = "" // Forces re-check
                    checkParentExistsRealTime(school, roll, etRollNo, btnCreateAccount)
                }
            }
        }
        ValidationUtils.attachRealTimeValidation(etRollNo, "roll_no") { isValid ->
            if (isValid) {
                val roll = etRollNo.text.toString().trim()
                val school = etSchoolCode.text.toString().trim()
                if (roll.isNotEmpty() && school.isNotEmpty()) {
                    checkParentExistsRealTime(school, roll, etRollNo, btnCreateAccount)
                }
            } else {
                btnCreateAccount.isEnabled = false
                btnCreateAccount.alpha = 0.5f
            }
        }
        ValidationUtils.attachRealTimeValidation(etPassword, "required") {}
        ValidationUtils.attachRealTimeValidation(etConfirmPassword, "required") {}

        btnCreateAccount.setOnClickListener {
            val email = etEmail?.text?.toString()?.trim() ?: ""
            val schoolCode = etSchoolCode?.text?.toString()?.trim() ?: ""
            val classAssigned = etClass?.text?.toString()?.trim() ?: ""
            val rollNoInput = etRollNo?.text?.toString()?.trim() ?: ""
            val password = etPassword?.text?.toString()?.trim() ?: ""
            val confirmPassword = etConfirmPassword?.text?.toString()?.trim() ?: ""
            val selectedRole = "Parent"

            if (schoolCode.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || rollNoInput.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole != "Parent") {
                if (email.isEmpty()) {
                    Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!ValidationUtils.isValidEmail(email)) {
                    Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            if (selectedRole == "Parent" && !ValidationUtils.isValidRollNo(rollNoInput)) {
                Toast.makeText(this, "Please enter a valid roll number", Toast.LENGTH_LONG).show()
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

    private val debounceHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var debounceRunnable: Runnable? = null
    private var lastRollChecked: String = ""

    private fun checkParentExistsRealTime(schoolCode: String, rollNo: String, et: EditText, btn: Button) {
        debounceRunnable?.let { debounceHandler.removeCallbacks(it) }
        debounceRunnable = Runnable {
            executeCheckParentExists(schoolCode, rollNo, et, btn)
        }
        debounceHandler.postDelayed(debounceRunnable!!, 800) // 800ms debounce
    }

    private fun executeCheckParentExists(schoolCode: String, rollNo: String, et: EditText, btn: Button) {
        val checkKey = "$schoolCode-$rollNo"
        if (checkKey == lastRollChecked) return
        
        val url = "${ApiConfig.BASE_URL}/api/check-parent-exists/$schoolCode/$rollNo"
        val requestQueue = Volley.newRequestQueue(this)
        
        val request = JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                lastRollChecked = checkKey
                val exists = response.optBoolean("exists", false)
                val studentExists = response.optBoolean("student_exists", true)
                val message = response.optString("message", "")

                if (exists) {
                    btn.isEnabled = false
                    btn.alpha = 0.5f
                    showPopup("Account Exists", "account is already created")
                } else if (!studentExists) {
                    btn.isEnabled = false
                    btn.alpha = 0.5f
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                } else {
                    // Student exists and account is not created -> do not pop any message
                    btn.isEnabled = true
                    btn.alpha = 1.0f
                }
            },
            { _ ->
                // Fallback or error handling
            }
        )
        requestQueue.add(request)
    }

    private fun showPopup(title: String, message: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
