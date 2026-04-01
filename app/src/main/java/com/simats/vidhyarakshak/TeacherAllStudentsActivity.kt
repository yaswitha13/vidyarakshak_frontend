package com.simats.vidhyarakshak

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.cardview.widget.CardView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView

class TeacherAllStudentsActivity : ComponentActivity() {

    private lateinit var llStudentList: LinearLayout
    private lateinit var tvTitle: TextView
    private lateinit var tvClassSubtitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_all_students)

        llStudentList = findViewById(R.id.ll_student_list)
        tvTitle = findViewById(R.id.tv_all_students_title)
        tvClassSubtitle = findViewById(R.id.tv_class_subtitle)

        // Add Student Button
        findViewById<Button>(R.id.btn_add_student).setOnClickListener {
            val intent = Intent(this, TeacherAddStudentActivity::class.java)
            startActivity(intent)
        }

        // Logout
        findViewById<ImageView>(R.id.iv_logout).setOnClickListener {
            LogoutHelper.showLogoutConfirmation(this)
        }

        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_students

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, TeacherDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_students -> {
                    // Already here
                    true
                }
                R.id.nav_ai_risk -> {
                    startActivity(Intent(this, TeacherAIRiskActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, TeacherProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchStudentsFromBackend()
    }

    private fun fetchStudentsFromBackend() {
        val schoolCode = java.net.URLEncoder.encode(TeacherSession.currentSchoolCode, "UTF-8")
        val className = java.net.URLEncoder.encode(TeacherSession.assignedClass, "UTF-8")
        val url = "${ApiConfig.BASE_URL}/get-students?school_code=$schoolCode&class_name=$className&t=${System.currentTimeMillis()}"
        val requestQueue = Volley.newRequestQueue(this)
        requestQueue.cache.clear()

        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                val backendList = mutableListOf<StudentRecord>()
                for (i in 0 until response.length()) {
                    val s = response.getJSONObject(i)
                    backendList.add(StudentRecord(
                        id = s.optString("id", "db_${s.getString("roll_no")}"),
                        name = s.getString("name"),
                        className = s.getString("class_name"),
                        rollNo = s.getString("roll_no"),
                        gender = s.optString("gender", "Not Specified"),
                        dob = s.optString("dob", "Not Specified"),
                        attendance = s.optDouble("attendance_percentage", 100.0),
                        riskLevel = when(s.optString("risk_level", "LOW")) {
                            "HIGH" -> RiskLevel.HIGH
                            "MEDIUM" -> RiskLevel.MEDIUM
                            else -> RiskLevel.LOW
                        },
                        mathScore = s.optInt("math_score", 0),
                        sciScore = s.optInt("sci_score", 0),
                        engScore = s.optInt("eng_score", 0),
                        socScore = s.optInt("soc_score", 0),
                        familyIncome = s.optString("family_income", ""),
                        parentsEdu = s.optString("parents_edu", ""),
                        distance = s.optString("distance", ""),
                        parentName = s.optString("parent_name", ""),
                        mobileNumber = s.optString("mobile_number", ""),
                        parentEmail = s.optString("parent_email", ""),
                        address = s.optString("address", "Not Specified"),
                        lastCounselingDate = s.optString("last_counseling_date", "None"),
                        followUpStatus = s.optString("follow_up_status", "Pending"),
                        totalClasses = s.optInt("total_classes", 0),
                        presentDays = s.optInt("present_days", 0),
                        absentDays = s.optInt("absent_days", 0)
                    ))
                }
                
                // Sync the local repository
                StudentRepository.syncStudents(backendList)
                
                rebuildStudentList()
            },
            { error ->
                error.printStackTrace()
                // Online-only behavior: refresh list (which will be empty) and show connection error
                rebuildStudentList()
                Toast.makeText(this, "Connection Error: Check your network", Toast.LENGTH_LONG).show()
            }
        )
        requestQueue.add(jsonArrayRequest)
    }

    @Suppress("DEPRECATION")
    private fun rebuildStudentList() {
        llStudentList.removeAllViews()

        // Use session-filtered students (only the teacher's assigned class)
        val students = TeacherSession.classStudents()
        tvTitle.text = "All My Students (${students.size})"

        val cls = TeacherSession.assignedClass
        tvClassSubtitle.text = if (cls.isNotBlank()) "Class $cls" else "All Classes"

        for (record in students) {
            llStudentList.addView(createStudentCard(record))
        }
    }

    @Suppress("DEPRECATION")
    private fun createStudentCard(r: StudentRecord): View {
        val view = layoutInflater.inflate(R.layout.item_student_list_card, llStudentList, false)
        
        val tvName = view.findViewById<TextView>(R.id.tv_student_name)
        val tvClass = view.findViewById<TextView>(R.id.tv_student_class_badge)
        val tvRoll = view.findViewById<TextView>(R.id.tv_student_roll_no)
        val tvAttendance = view.findViewById<TextView>(R.id.tv_student_attendance)
        val tvRisk = view.findViewById<TextView>(R.id.tv_student_risk_badge)
        
        tvName.text = r.name
        tvClass.text = "Class ${r.className}"
        tvRoll.text = "Roll No: ${r.rollNo}"
        tvAttendance.text = String.format("%.1f%%", r.attendance)
        
        when (r.riskLevel) {
            RiskLevel.HIGH -> {
                tvRisk.text = "HIGH RISK"
                tvRisk.setTextColor(Color.parseColor("#EF4444"))
                tvRisk.setBackgroundResource(R.drawable.bg_pill_red)
            }
            RiskLevel.MEDIUM -> {
                tvRisk.text = "MEDIUM RISK"
                tvRisk.setTextColor(Color.parseColor("#D97706"))
                tvRisk.setBackgroundResource(R.drawable.bg_pill_yellow)
            }
            RiskLevel.LOW -> {
                tvRisk.text = "LOW RISK"
                tvRisk.setTextColor(Color.parseColor("#16A34A"))
                tvRisk.setBackgroundResource(R.drawable.bg_pill_green)
            }
        }

        view.setOnClickListener {
            val intent = Intent(this, TeacherStudentInfoActivity::class.java)
            intent.putExtra("STUDENT_ID", r.id)
            startActivity(intent)
        }
        
        return view
    }
}
