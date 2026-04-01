package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley

class AdminAlertsActivity : AppCompatActivity() {

    private lateinit var rvAlerts: RecyclerView
    private lateinit var pbLoading: ProgressBar
    
    private val alertsList = mutableListOf<AdminAlertData>()
    private lateinit var alertsAdapter: AdminAlertsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_alerts)

        val logoutIcon: ImageView = findViewById(R.id.iv_logout)
        val navDashboard: LinearLayout = findViewById(R.id.nav_dashboard)
        val navStudents: LinearLayout = findViewById(R.id.nav_students)
        val navTeachers: LinearLayout = findViewById(R.id.nav_teachers)
        val navProfile: LinearLayout = findViewById(R.id.nav_profile)

        logoutIcon.setOnClickListener { LogoutHelper.showLogoutConfirmation(this) }
        
        navDashboard.setOnClickListener {
            startActivity(Intent(this, AdminDashboardActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_CLEAR_TOP })
            overridePendingTransition(0, 0)
        }
        navStudents.setOnClickListener {
            startActivity(Intent(this, AdminStudentsActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_CLEAR_TOP })
            overridePendingTransition(0, 0)
        }
        navTeachers.setOnClickListener {
            startActivity(Intent(this, AdminTeachersActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_CLEAR_TOP })
            overridePendingTransition(0, 0)
        }
        navProfile.setOnClickListener {
            startActivity(Intent(this, AdminProfileActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_CLEAR_TOP })
            overridePendingTransition(0, 0)
        }

        rvAlerts = findViewById(R.id.rv_admin_alerts)
        pbLoading = findViewById(R.id.pb_loading)

        alertsAdapter = AdminAlertsAdapter(alertsList) { alert ->
            deleteAlert(alert.id)
        }
        rvAlerts.layoutManager = LinearLayoutManager(this)
        rvAlerts.adapter = alertsAdapter

        fetchAllAlerts()
    }

    private fun fetchAllAlerts() {
        pbLoading.visibility = View.VISIBLE
        val schoolCode = AdminProfileRepository.schoolCode
        val url = "${ApiConfig.BASE_URL}/api/alerts/all?school_code=$schoolCode"

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                pbLoading.visibility = View.GONE
                alertsList.clear()
                
                var highCount = 0
                var mediumCount = 0
                var lowCount = 0
                
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    val priority = obj.getString("priority")
                    
                    when (priority) {
                        "High" -> highCount++
                        "Medium" -> mediumCount++
                        else -> lowCount++
                    }
                    
                    alertsList.add(
                        AdminAlertData(
                            id = obj.getInt("alert_id"),
                            studentName = obj.optString("student_name", "Unknown"),
                            rollNumber = obj.optString("roll_number", "N/A"),
                            className = obj.optString("class_name", "Unknown"),
                            teacherName = obj.optString("teacher_name", "Unknown"),
                            alertType = obj.getString("alert_type"),
                            message = obj.getString("message"),
                            date = obj.getString("date"),
                            status = obj.getString("status")
                        )
                    )
                }
                
                // Update stats UI
                findViewById<TextView>(R.id.tv_total_alerts).text = alertsList.size.toString()
                findViewById<TextView>(R.id.tv_high_risk).text = highCount.toString()
                findViewById<TextView>(R.id.tv_medium_risk).text = mediumCount.toString()
                findViewById<TextView>(R.id.tv_low_risk).text = lowCount.toString()

                alertsAdapter.notifyDataSetChanged()
            },
            { error ->
                pbLoading.visibility = View.GONE
                Toast.makeText(this, "Failed to load alerts", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun deleteAlert(alertId: Int) {
        val url = "${ApiConfig.BASE_URL}/api/alerts/$alertId"

        val request = object : com.android.volley.toolbox.StringRequest(
            Request.Method.DELETE, url,
            { response ->
                Toast.makeText(this, "Alert Deleted", Toast.LENGTH_SHORT).show()
                fetchAllAlerts() // Refresh list
            },
            { error ->
                Toast.makeText(this, "Failed to delete alert", Toast.LENGTH_SHORT).show()
            }
        ) {}
        Volley.newRequestQueue(this).add(request)
    }

    data class AdminAlertData(
        val id: Int,
        val studentName: String,
        val rollNumber: String,
        val className: String,
        val teacherName: String,
        val alertType: String,
        val message: String,
        val date: String,
        val status: String
    )

    // Adapter matching admin alert layout
    inner class AdminAlertsAdapter(
        private val alerts: List<AdminAlertData>,
        private val onDeleteClick: (AdminAlertData) -> Unit
    ) : RecyclerView.Adapter<AdminAlertsAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate: TextView = view.findViewById(R.id.tv_alert_date)
            val tvRoll: TextView = view.findViewById(R.id.tv_alert_roll)
            val tvStudent: TextView = view.findViewById(R.id.tv_alert_student)
            val tvClass: TextView = view.findViewById(R.id.tv_alert_class)
            val tvTeacher: TextView = view.findViewById(R.id.tv_alert_teacher)
            val tvType: TextView = view.findViewById(R.id.tv_alert_type)
            val tvMessage: TextView = view.findViewById(R.id.tv_alert_message)
            val tvStatus: TextView = view.findViewById(R.id.tv_alert_status)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_admin_alert, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val alert = alerts[position]
            holder.tvDate.text = alert.date
            holder.tvRoll.text = "Roll No: ${alert.rollNumber}"
            holder.tvStudent.text = "Student: ${alert.studentName}"
            holder.tvClass.text = "Class: ${alert.className}"
            holder.tvTeacher.text = "Teacher: ${alert.teacherName}"
            holder.tvType.text = "Type: ${alert.alertType}"
            holder.tvMessage.text = alert.message
            holder.tvStatus.text = "Status: ${alert.status}"



            // Style status text
            if (alert.status == "Seen") {
                holder.tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
            } else {
                holder.tvStatus.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
            }
        }

        override fun getItemCount() = alerts.size
    }
}
