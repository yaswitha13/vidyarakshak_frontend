package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class AdminChangePasswordActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_change_password)

        val etCurrentPwd = findViewById<EditText>(R.id.et_current_pwd)
        val etNewPwd = findViewById<EditText>(R.id.et_new_pwd)
        val etConfirmPwd = findViewById<EditText>(R.id.et_confirm_pwd)

        var isCurrentPwdVisible = false
        val ivToggleCurrentPwd = findViewById<android.widget.ImageView>(R.id.iv_toggle_current_pwd)
        ivToggleCurrentPwd?.setOnClickListener {
            isCurrentPwdVisible = !isCurrentPwdVisible
            if (isCurrentPwdVisible) {
                etCurrentPwd?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleCurrentPwd.setImageResource(R.drawable.ic_eye_open)
            } else {
                etCurrentPwd?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleCurrentPwd.setImageResource(R.drawable.ic_eye_closed)
            }
            etCurrentPwd?.setSelection(etCurrentPwd.text?.length ?: 0)
        }

        var isNewPwdVisible = false
        val ivToggleNewPwd = findViewById<android.widget.ImageView>(R.id.iv_toggle_new_pwd)
        ivToggleNewPwd?.setOnClickListener {
            isNewPwdVisible = !isNewPwdVisible
            if (isNewPwdVisible) {
                etNewPwd?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleNewPwd.setImageResource(R.drawable.ic_eye_open)
            } else {
                etNewPwd?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleNewPwd.setImageResource(R.drawable.ic_eye_closed)
            }
            etNewPwd?.setSelection(etNewPwd.text?.length ?: 0)
        }

        var isConfirmPwdVisible = false
        val ivToggleConfirmPwd = findViewById<android.widget.ImageView>(R.id.iv_toggle_confirm_pwd)
        ivToggleConfirmPwd?.setOnClickListener {
            isConfirmPwdVisible = !isConfirmPwdVisible
            if (isConfirmPwdVisible) {
                etConfirmPwd?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleConfirmPwd.setImageResource(R.drawable.ic_eye_open)
            } else {
                etConfirmPwd?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleConfirmPwd.setImageResource(R.drawable.ic_eye_closed)
            }
            etConfirmPwd?.setSelection(etConfirmPwd.text?.length ?: 0)
        }

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_update_password).setOnClickListener {
            val currentPwd = etCurrentPwd.text.toString().trim()
            val newPwd = etNewPwd.text.toString().trim()
            val confirmPwd = etConfirmPwd.text.toString().trim()

            if (currentPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPwd != confirmPwd) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$"
            if (!newPwd.matches(Regex(passwordPattern))) {
                Toast.makeText(this, "Password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // --- CONNECT TO BACKEND ---
            val url = "${ApiConfig.BASE_URL}/change-password"
            val jsonBody = JSONObject()
            jsonBody.put("email", AdminProfileRepository.loggedInEmail)
            jsonBody.put("role", "Admin")
            jsonBody.put("current_password", currentPwd)
            jsonBody.put("new_password", newPwd)

            val requestQueue = Volley.newRequestQueue(this)
            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    val success = response.optBoolean("success", true)
                    val message = response.optString("message", "Password Updated Successfully")
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    if (success) {
                        finish()
                    }
                },
                { error ->
                    var message = "Error updating password"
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
