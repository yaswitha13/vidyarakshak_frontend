package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.android.volley.toolbox.JsonArrayRequest
import org.json.JSONObject
import org.json.JSONArray
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout

class AdminDashboardActivity : ComponentActivity() {

    private lateinit var tvTotalStudents: TextView
    private lateinit var tvHighRisk: TextView
    private lateinit var tvLowRisk: TextView
    private lateinit var tvTeacherCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        tvTotalStudents = findViewById(R.id.tv_total_students_count)
        tvHighRisk = findViewById(R.id.tv_high_risk_count)
        tvLowRisk = findViewById(R.id.tv_low_risk_count)
        tvTeacherCount = findViewById(R.id.tv_teacher_count)

        val logoutIcon: ImageView = findViewById(R.id.iv_logout)
        val navStudents: android.widget.LinearLayout = findViewById(R.id.nav_students)

        logoutIcon.setOnClickListener {
            showLogoutConfirmationDialog()
        }

        navStudents.setOnClickListener {
            val intent = Intent(this, AdminStudentsActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        val navTeachers: android.widget.LinearLayout = findViewById(R.id.nav_teachers)
        navTeachers.setOnClickListener {
            val intent = Intent(this, AdminTeachersActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        val navAlerts: android.widget.LinearLayout = findViewById(R.id.nav_alerts)
        navAlerts.setOnClickListener {
            val intent = Intent(this, AdminAlertsActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        
        val navProfile: android.widget.LinearLayout = findViewById(R.id.nav_profile)
        navProfile.setOnClickListener {
            val intent = Intent(this, AdminProfileActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        findViewById<TextView>(R.id.tv_view_all_risk).setOnClickListener {
            val intent = Intent(this, AdminStudentsActivity::class.java)
            intent.putExtra("FILTER_RISK", "High Risk")
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.ll_counseling_records).setOnClickListener {
            val intent = Intent(this, AdminCounselingActivity::class.java)
            startActivity(intent)
        }

        findViewById<android.view.View>(R.id.ll_create_parent_account).setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh counts and dynamic sections from backend
        fetchStatsFromBackend()
        fetchRecentHighRiskStudents()
    }

    private fun fetchStatsFromBackend() {
        val schoolCode = AdminProfileRepository.schoolCode
        val url = "${ApiConfig.BASE_URL}/student-stats?school_code=$schoolCode"
        val requestQueue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                try {
                    val total = response.getInt("total_students")
                    val highRisk = response.getInt("high_risk_count")
                    val lowRisk = response.getInt("low_risk_count")

                    tvTotalStudents.text = total.toString()
                    tvHighRisk.text = highRisk.toString()
                    tvLowRisk.text = lowRisk.toString()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { _ ->
                // Silent fallback
            }
        )
        requestQueue.add(jsonObjectRequest)

        // Also fetch teacher counts
        val teacherUrl = "${ApiConfig.BASE_URL}/get-teachers?school_code=$schoolCode"
        val teacherRequest = JsonArrayRequest(Request.Method.GET, teacherUrl, null,
            { response ->
                var approvedCount = 0
                for (i in 0 until response.length()) {
                    if (response.getJSONObject(i).getString("status") == "APPROVED") {
                        approvedCount++
                    }
                }
                tvTeacherCount.text = approvedCount.toString()
            },
            { _ -> }
        )
        requestQueue.add(teacherRequest)
    }

    private fun fetchRecentHighRiskStudents() {
        val schoolCode = AdminProfileRepository.schoolCode
        val url = "${ApiConfig.BASE_URL}/recent-high-risk?school_code=$schoolCode"
        val container = findViewById<LinearLayout>(R.id.ll_high_risk_students_container)
        container.removeAllViews()

        val requestQueue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                if (response.length() == 0) {
                    val emptyView = TextView(this).apply {
                        text = "No high risk students found."
                        setTextColor(android.graphics.Color.GRAY)
                        setPadding(0, 20, 0, 20)
                    }
                    container.addView(emptyView)
                } else {
                    for (i in 0 until response.length()) {
                        val student = response.getJSONObject(i)
                        val card: View = LayoutInflater.from(this).inflate(R.layout.item_student_risk_card, container, false)
                        
                        card.findViewById<TextView>(R.id.tv_student_name).text = student.getString("name")
                        card.findViewById<TextView>(R.id.tv_student_info).text = "${student.getString("class_name")} • ${student.getString("attendance")} attendance"
                        
                        container.addView(card)
                    }
                }
            },
            { _ -> }
        )
        requestQueue.add(request)
    }

    private fun showLogoutConfirmationDialog() {
        LogoutHelper.showLogoutConfirmation(this)
    }
}
