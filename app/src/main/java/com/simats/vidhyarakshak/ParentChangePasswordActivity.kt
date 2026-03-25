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

class ParentChangePasswordActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_change_password)

        val etCurrent = findViewById<EditText>(R.id.et_current_pwd)
        val etNew     = findViewById<EditText>(R.id.et_new_pwd)
        val etConfirm = findViewById<EditText>(R.id.et_confirm_pwd)

        var isCurrentPwdVisible = false
        val ivToggleCurrentPwd = findViewById<android.widget.ImageView>(R.id.iv_toggle_current_pwd)
        ivToggleCurrentPwd?.setOnClickListener {
            isCurrentPwdVisible = !isCurrentPwdVisible
            if (isCurrentPwdVisible) {
                etCurrent?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleCurrentPwd.setImageResource(R.drawable.ic_eye_open)
            } else {
                etCurrent?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleCurrentPwd.setImageResource(R.drawable.ic_eye_closed)
            }
            etCurrent?.setSelection(etCurrent.text?.length ?: 0)
        }

        var isNewPwdVisible = false
        val ivToggleNewPwd = findViewById<android.widget.ImageView>(R.id.iv_toggle_new_pwd)
        ivToggleNewPwd?.setOnClickListener {
            isNewPwdVisible = !isNewPwdVisible
            if (isNewPwdVisible) {
                etNew?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleNewPwd.setImageResource(R.drawable.ic_eye_open)
            } else {
                etNew?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleNewPwd.setImageResource(R.drawable.ic_eye_closed)
            }
            etNew?.setSelection(etNew.text?.length ?: 0)
        }

        var isConfirmPwdVisible = false
        val ivToggleConfirmPwd = findViewById<android.widget.ImageView>(R.id.iv_toggle_confirm_pwd)
        ivToggleConfirmPwd?.setOnClickListener {
            isConfirmPwdVisible = !isConfirmPwdVisible
            if (isConfirmPwdVisible) {
                etConfirm?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivToggleConfirmPwd.setImageResource(R.drawable.ic_eye_open)
            } else {
                etConfirm?.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivToggleConfirmPwd.setImageResource(R.drawable.ic_eye_closed)
            }
            etConfirm?.setSelection(etConfirm.text?.length ?: 0)
        }

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_update_password).setOnClickListener {
            val current = etCurrent.text.toString().trim()
            val newPwd = etNew.text.toString().trim()
            val confirm = etConfirm.text.toString().trim()

            if (current.isEmpty() || newPwd.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPwd != confirm) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{8,}$"
            if (!newPwd.matches(Regex(passwordPattern))) {
                Toast.makeText(this, "Password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val url = "${ApiConfig.BASE_URL}/change-password"
            val requestBody = JSONObject()
            requestBody.put("email", ParentSession.currentRollNo)
            requestBody.put("school_code", ParentSession.currentSchoolCode)
            requestBody.put("role", "Parent")
            requestBody.put("current_password", current)
            requestBody.put("new_password", newPwd)

            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, requestBody,
                { response ->
                    val success = response.optBoolean("success", true)
                    val msg = response.optString("message", "Password updated successfully")
                    
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    if (success) {
                        finish()
                    }
                },
                { error ->
                    var errorMsg = "Failed to update password"
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            val errorJson = JSONObject(String(error.networkResponse.data))
                            errorMsg = errorJson.optString("message", errorMsg)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                }
            )
            Volley.newRequestQueue(this).add(jsonObjectRequest)
        }
    }
}
