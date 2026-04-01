package com.simats.vidhyarakshak

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley

class AdminStudentsActivity : ComponentActivity() {

    private lateinit var rvStudentList: RecyclerView
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvStudentCount: TextView
    private lateinit var tvRiskFilterText: TextView
    private lateinit var tvClassFilterText: TextView
    private lateinit var adapter: StudentAdapter

    private var currentRiskFilter  = "All Risk Levels"
    private var currentClassFilter = "All Classes"
    private val displayList = mutableListOf<StudentRecord>()

    private val classMap = mapOf(
        "1st Class"  to "1",
        "2nd Class"  to "2",
        "3rd Class"  to "3",
        "4th Class"  to "4",
        "5th Class"  to "5",
        "6th Class"  to "6",
        "7th Class"  to "7",
        "8th Class"  to "8",
        "9th Class"  to "9",
        "10th Class" to "10",
        "Drop Out"   to "Drop Out"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_students)

        rvStudentList    = findViewById(R.id.rv_student_list)
        pbLoading        = findViewById(R.id.pb_loading)
        tvStudentCount   = findViewById(R.id.tv_student_count)
        tvRiskFilterText = findViewById(R.id.tv_risk_filter_text)
        tvClassFilterText = findViewById(R.id.tv_class_filter_text)

        rvStudentList.layoutManager = LinearLayoutManager(this)
        adapter = StudentAdapter(displayList) { record ->
            startActivity(Intent(this, AdminStudentInfoActivity::class.java).apply {
                putExtra("STUDENT_NAME",       record.name)
                putExtra("STUDENT_CLASS",      record.className)
                putExtra("STUDENT_ROLL",       record.rollNo)
                putExtra("STUDENT_ATTENDANCE", record.attendance)
                putExtra("STUDENT_RISK",       record.riskLevel.name)
                putExtra("MATH_SCORE",         record.mathScore)
                putExtra("SCI_SCORE",          record.sciScore)
                putExtra("ENG_SCORE",          record.engScore)
                putExtra("SOC_SCORE",          record.socScore)
                putExtra("FAMILY_INCOME",      record.familyIncome)
                putExtra("PARENTS_EDU",        record.parentsEdu)
                putExtra("DISTANCE",           record.distance)
            })
        }
        rvStudentList.adapter = adapter

        // Read optional default filter from Intent
        val defaultRiskFilter = intent.getStringExtra("FILTER_RISK")
        if (!defaultRiskFilter.isNullOrEmpty()) {
            currentRiskFilter = defaultRiskFilter
            tvRiskFilterText.text = currentRiskFilter
        }

        // ── Navigation ───────────────────────────────────────────────────────
        val logoutIcon: ImageView = findViewById(R.id.iv_logout)
        logoutIcon.setOnClickListener { showLogoutConfirmationDialog() }

        findViewById<LinearLayout>(R.id.nav_dashboard).setOnClickListener {
            finish()
            overridePendingTransition(0, 0)
        }
        findViewById<LinearLayout>(R.id.nav_teachers).setOnClickListener {
            startActivity(Intent(this, AdminTeachersActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
            overridePendingTransition(0, 0)
        }
        findViewById<LinearLayout>(R.id.nav_alerts).setOnClickListener {
            startActivity(Intent(this, AdminAlertsActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
            overridePendingTransition(0, 0)
        }
        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            startActivity(Intent(this, AdminProfileActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
            overridePendingTransition(0, 0)
        }

        // ── Filters ──────────────────────────────────────────────────────────
        findViewById<LinearLayout>(R.id.filter_risk_level).setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("All Risk Levels")
            popup.menu.add("Low Risk")
            popup.menu.add("Medium Risk")
            popup.menu.add("High Risk")
            popup.setOnMenuItemClickListener { item ->
                currentRiskFilter = item.title.toString()
                tvRiskFilterText.text = currentRiskFilter
                rebuildStudentList()
                true
            }
            popup.show()
        }

        findViewById<LinearLayout>(R.id.filter_class).setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("All Classes")
            popup.menu.add("1st Class")
            popup.menu.add("2nd Class")
            popup.menu.add("3rd Class")
            popup.menu.add("4th Class")
            popup.menu.add("5th Class")
            popup.menu.add("6th Class")
            popup.menu.add("7th Class")
            popup.menu.add("8th Class")
            popup.menu.add("9th Class")
            popup.menu.add("10th Class")
            popup.menu.add("Drop Out")
            popup.setOnMenuItemClickListener { item ->
                currentClassFilter = item.title.toString()
                tvClassFilterText.text = currentClassFilter
                rebuildStudentList()
                true
            }
            popup.show()
        }
    }

    override fun onResume() {
        super.onResume()
        fetchStudentsFromBackend()
    }

    private fun fetchStudentsFromBackend() {
        pbLoading.visibility = View.VISIBLE
        // Limit query optional to allow pulling fresh cached DB state
        val schoolCode = AdminProfileRepository.schoolCode
        val url = "${ApiConfig.BASE_URL}/get-students?school_code=$schoolCode&t=${System.currentTimeMillis()}"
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
                
                pbLoading.visibility = View.GONE
                StudentRepository.syncStudents(backendList)
                rebuildStudentList()
            },
            { error ->
                pbLoading.visibility = View.GONE
                error.printStackTrace()
                rebuildStudentList()
            }
        )
        requestQueue.add(jsonArrayRequest)
    }

    private fun rebuildStudentList() {
        displayList.clear()
        
        fun normalize(c: String): String = c.lowercase()
            .replace("st", "").replace("nd", "").replace("rd", "").replace("th", "")
            .replace("class", "").trim()

        for (record in StudentRepository.students) {
            val matchesRisk = when (currentRiskFilter) {
                "Low Risk"    -> record.riskLevel == RiskLevel.LOW
                "Medium Risk" -> record.riskLevel == RiskLevel.MEDIUM
                "High Risk"   -> record.riskLevel == RiskLevel.HIGH
                else          -> true
            }
            
            val matchesClass = if (currentClassFilter == "All Classes") {
                true
            } else {
                normalize(record.className) == normalize(currentClassFilter)
            }

            if (matchesRisk && matchesClass) {
                displayList.add(record)
            }
        }
        tvStudentCount.text = "Showing ${displayList.size} students"
        adapter.notifyDataSetChanged()
    }

    // ── RecyclerView Adapter for Lazy Loading ────────────────────────────────

    inner class StudentAdapter(
        private val list: List<StudentRecord>,
        private val onClick: (StudentRecord) -> Unit
    ) : RecyclerView.Adapter<StudentAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tv_student_name)
            val tvClass: TextView = view.findViewById(R.id.tv_student_class_badge)
            val tvRoll: TextView = view.findViewById(R.id.tv_student_roll_no)
            val tvAttendance: TextView = view.findViewById(R.id.tv_student_attendance)
            val tvRisk: TextView = view.findViewById(R.id.tv_student_risk_badge)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_student_list_card, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val r = list[position]
            holder.tvName.text = r.name
            holder.tvClass.text = "Class ${r.className}"
            holder.tvRoll.text = "Roll No: ${r.rollNo}"
            holder.tvAttendance.text = String.format("%.1f%%", r.attendance)

            when (r.riskLevel) {
                RiskLevel.HIGH -> {
                    holder.tvRisk.text = "HIGH RISK"
                    holder.tvRisk.setTextColor(Color.parseColor("#EF4444"))
                    holder.tvRisk.setBackgroundResource(R.drawable.bg_pill_red)
                }
                RiskLevel.MEDIUM -> {
                    holder.tvRisk.text = "MEDIUM RISK"
                    holder.tvRisk.setTextColor(Color.parseColor("#D97706"))
                    holder.tvRisk.setBackgroundResource(R.drawable.bg_pill_yellow)
                }
                RiskLevel.LOW -> {
                    holder.tvRisk.text = "LOW RISK"
                    holder.tvRisk.setTextColor(Color.parseColor("#16A34A"))
                    holder.tvRisk.setBackgroundResource(R.drawable.bg_pill_green)
                }
            }

            holder.itemView.setOnClickListener { onClick(r) }
        }

        override fun getItemCount() = list.size
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    private fun showLogoutConfirmationDialog() {
        LogoutHelper.showLogoutConfirmation(this)
    }
}
