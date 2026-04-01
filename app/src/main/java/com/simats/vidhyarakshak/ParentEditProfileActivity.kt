package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class ParentEditProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_edit_profile)

        val etParentName = findViewById<EditText>(R.id.et_parent_name)
        val etPhone = findViewById<EditText>(R.id.et_phone)
        val tvParentEmail = findViewById<TextView>(R.id.tv_parent_email)
        
        // Child Info Badge IDs
        val tvChildName = findViewById<TextView>(R.id.tv_info_child_name)
        val tvChildClass = findViewById<TextView>(R.id.tv_info_child_class)
        val tvChildRoll = findViewById<TextView>(R.id.tv_info_child_roll)
        val tvSchoolCode = findViewById<TextView>(R.id.tv_info_school_code)
        val tvAttendance = findViewById<TextView>(R.id.tv_info_child_attendance)
        val tvRisk = findViewById<TextView>(R.id.tv_info_child_risk)
        val llRiskBadge = findViewById<LinearLayout>(R.id.ll_risk_badge)

        val rollNo = ParentSession.currentRollNo
        val schoolCode = ParentSession.currentSchoolCode
        
        val url = "${ApiConfig.BASE_URL}/api/student/$schoolCode/$rollNo"
        val requestQueue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                etParentName.setText(response.optString("parent_name", "Unknown"))
                etPhone.setText(response.optString("mobile_number", "Unknown Phone"))
                val emailName = response.optString("parent_name", "Unknown").lowercase().replace(" ", "")
                tvParentEmail.text = "$emailName@vidhyarakshak.edu"
                
                tvChildName.text = response.optString("name", "Unknown")
                tvChildClass.text = response.optString("class_name", "Unknown")
                tvChildRoll.text = rollNo
                tvSchoolCode.text = schoolCode
                
                val attendancePercent = response.optDouble("attendance_percentage", 100.0).toInt()
                tvAttendance.text = "$attendancePercent%"
                val attColor = when {
                    attendancePercent >= 75 -> "#10B981"
                    attendancePercent >= 60 -> "#F59E0B"
                    else -> "#EF4444"
                }
                tvAttendance.setTextColor(Color.parseColor(attColor))
                
                val riskLevel = response.optString("risk_level", "LOW")
                tvRisk.text = riskLevel
                
                when(riskLevel) {
                    "HIGH" -> {
                        llRiskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                        tvRisk.setTextColor(Color.parseColor("#B91C1C"))
                    }
                    "MEDIUM" -> {
                        llRiskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                        tvRisk.setTextColor(Color.parseColor("#B45309"))
                    }
                    else -> {
                        llRiskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#D1FAE5"))
                        tvRisk.setTextColor(Color.parseColor("#065F46"))
                    }
                }
            },
            { error ->
                Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(jsonObjectRequest)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btn_save).setOnClickListener {
            val newName = etParentName.text.toString().trim()
            val newPhone = etPhone.text.toString().trim()

            if (newName.isEmpty() || !newName.matches(Regex("^[a-zA-Z\\s]{3,}$"))) {
                Toast.makeText(this, "Username (Name) must contain only letters, spaces, and be at least 3 characters long", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!newPhone.matches(Regex("^[6-9]\\d{9}$"))) {
                Toast.makeText(this, "The phone number should consist of 10 digits and start from 6 to 9.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val postUrl = "${ApiConfig.BASE_URL}/api/student/$schoolCode/$rollNo/parent"
            val jsonBody = JSONObject()
            jsonBody.put("parent_name", newName)
            jsonBody.put("mobile_number", newPhone)
            
            val updateRequest = JsonObjectRequest(
                Request.Method.POST, postUrl, jsonBody,
                { response ->
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
                    finish()
                },
                { error ->
                    Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            )
            requestQueue.add(updateRequest)
        }

        findViewById<LinearLayout>(R.id.btn_cancel).setOnClickListener {
            finish()
        }
    }
}
