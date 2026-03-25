package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class TeacherAlertsActivity : AppCompatActivity() {

    private lateinit var spinnerStudents: Spinner
    private lateinit var spinnerAlertType: Spinner
    private lateinit var spinnerPriority: Spinner
    private lateinit var etMessage: EditText
    private lateinit var btnSendAlert: Button
    private lateinit var rvAlertsHistory: RecyclerView
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvEmptyAlerts: TextView

    private val alertsList = mutableListOf<AlertData>()
    private lateinit var alertsAdapter: AlertsAdapter
    private val studentsList = mutableListOf<String>()
    
    // Using SharedPreferences or a global fallback for teacher name
    private val teacherName: String
        get() = TeacherSession.teacherName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_alerts)

        // Initialize Views
        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            val intent = Intent(this, TeacherDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        spinnerStudents = findViewById(R.id.spinner_students)
        spinnerAlertType = findViewById(R.id.spinner_alert_type)
        spinnerPriority = findViewById(R.id.spinner_priority)
        etMessage = findViewById(R.id.et_message)
        btnSendAlert = findViewById(R.id.btn_send_alert)
        rvAlertsHistory = findViewById(R.id.rv_alerts_history)
        pbLoading = findViewById(R.id.pb_loading)
        tvEmptyAlerts = findViewById(R.id.tv_empty_alerts)

        // Setup Spinners
        val alertTypes = arrayOf("Attendance Warning", "Low Performance", "Behavior Issue", "Counseling Required", "General Notice")
        val priorities = arrayOf("Low", "Medium", "High")
        spinnerAlertType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, alertTypes)
        spinnerPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priorities)

        // Setup RecyclerView
        alertsAdapter = AlertsAdapter(alertsList)
        rvAlertsHistory.layoutManager = LinearLayoutManager(this)
        rvAlertsHistory.adapter = alertsAdapter

        // Fetch Data
        fetchStudentsForSpinner()
        fetchAlertsHistory()

        btnSendAlert.setOnClickListener {
            sendAlert()
        }
    }

    private fun fetchStudentsForSpinner() {
        val schoolCode = java.net.URLEncoder.encode(TeacherSession.currentSchoolCode, "UTF-8")
        val className = java.net.URLEncoder.encode(TeacherSession.assignedClass, "UTF-8")
        val rawClassName = TeacherSession.assignedClass
        val url = "${ApiConfig.BASE_URL}/get-students?school_code=$schoolCode&class_name=$className"
        
        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                studentsList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    val studentClass = obj.optString("class_name", "")
                    
                    // Frontend filtering to guarantee only correct class students
                    val normalizedTeacherClass = TeacherSession.normalizeClass(rawClassName)
                    val normalizedStudentClass = TeacherSession.normalizeClass(studentClass)
                    
                    if (rawClassName.isBlank() || normalizedTeacherClass.equals(normalizedStudentClass, ignoreCase = true)) {
                        val name = obj.getString("name")
                        val roll = obj.getString("roll_no")
                        studentsList.add("$name ($roll)")
                    }
                }
                if (studentsList.isEmpty()) {
                    studentsList.add("No Students Found")
                }
                spinnerStudents.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, studentsList)
            },
            { error ->
                Toast.makeText(this, "Failed to load students", Toast.LENGTH_SHORT).show()
                studentsList.add("Error loading students")
                spinnerStudents.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, studentsList)
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun fetchAlertsHistory() {
        pbLoading.visibility = View.VISIBLE
        val className = TeacherSession.assignedClass
        // Adjust IP/URL for your setup. Using teacherName in URL path
        val url = "${ApiConfig.BASE_URL}/api/alerts/teacher/$teacherName?class_name=$className"

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                pbLoading.visibility = View.GONE
                alertsList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    alertsList.add(
                        AlertData(
                            id = obj.getInt("alert_id"),
                            studentName = obj.optString("student_name", "Unknown"),
                            rollNumber = obj.optString("roll_number", "N/A"),
                            attendance = obj.optInt("attendance", 0).toString(),
                            alertType = obj.getString("alert_type"),
                            message = obj.getString("message"),
                            date = obj.getString("date")
                        )
                    )
                }
                alertsAdapter.notifyDataSetChanged()
                
                if (alertsList.isEmpty()) {
                    tvEmptyAlerts.visibility = View.VISIBLE
                } else {
                    tvEmptyAlerts.visibility = View.GONE
                }
            },
            { error ->
                pbLoading.visibility = View.GONE
                Toast.makeText(this, "Failed to load alerts history", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun sendAlert() {
        val selectedStudent = spinnerStudents.selectedItem.toString()
        if (selectedStudent == "No Students Found" || selectedStudent == "Error loading students") {
            Toast.makeText(this, "Please select a valid student", Toast.LENGTH_SHORT).show()
            return
        }

        val message = etMessage.text.toString().trim()
        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter an alert message", Toast.LENGTH_SHORT).show()
            return
        }

        // Extract raw name from "Name (RollNo)" format
        val rawName = if (selectedStudent.contains("(")) {
            selectedStudent.substringBefore(" (").trim()
        } else {
            selectedStudent
        }

        val rollNo = if (selectedStudent.contains("(")) {
            selectedStudent.substringAfter("(").substringBefore(")").trim()
        } else {
            ""
        }

        val jsonBody = JSONObject().apply {
            put("student_name", rawName)
            put("roll_number", rollNo)
            put("teacher_name", teacherName)
            put("alert_type", spinnerAlertType.selectedItem.toString())
            put("alert_message", message)
            put("priority", spinnerPriority.selectedItem.toString())
        }

        val url = "${ApiConfig.BASE_URL}/api/alerts/send"

        val request = JsonObjectRequest(
            Request.Method.POST, url, jsonBody,
            { response ->
                Toast.makeText(this, "Alert Sent Successfully!", Toast.LENGTH_SHORT).show()
                etMessage.text.clear()
                fetchAlertsHistory() // Refresh the list
            },
            { error ->
                Toast.makeText(this, "Failed to send alert", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    // Data Class
    data class AlertData(
        val id: Int,
        val studentName: String,
        val rollNumber: String,
        val attendance: String,
        val alertType: String,
        val message: String,
        val date: String
    )

    // Adapter for History List
    inner class AlertsAdapter(private val alerts: List<AlertData>) :
        RecyclerView.Adapter<AlertsAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate: TextView = view.findViewById(R.id.tv_alert_date)
            val tvStudent: TextView = view.findViewById(R.id.tv_alert_student)
            val tvRoll: TextView = view.findViewById(R.id.tv_alert_roll)
            val tvAttendance: TextView = view.findViewById(R.id.tv_alert_attendance)
            val tvType: TextView = view.findViewById(R.id.tv_alert_type)
            val tvMessage: TextView = view.findViewById(R.id.tv_alert_message)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_teacher_alert, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val alert = alerts[position]
            holder.tvDate.text = alert.date
            holder.tvStudent.text = "Student: ${alert.studentName}"
            holder.tvRoll.text = "Roll No: ${alert.rollNumber}"
            holder.tvAttendance.text = "Attendance: ${alert.attendance}%"
            holder.tvType.text = "Type: ${alert.alertType}"
            holder.tvMessage.text = alert.message
        }

        override fun getItemCount() = alerts.size
    }
}
