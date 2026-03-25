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
import com.google.android.material.bottomnavigation.BottomNavigationView

class ParentAlertsActivity : AppCompatActivity() {

    private lateinit var rvAlerts: RecyclerView
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvEmptyAlerts: View

    private val alertsList = mutableListOf<ParentAlertData>()
    private lateinit var alertsAdapter: ParentAlertsAdapter
    
    private val rollNumber: String
        get() = ParentSession.currentRollNo
    private val schoolCode: String
        get() = ParentSession.currentSchoolCode

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_alerts)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            val intent = Intent(this, ParentDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        findViewById<ImageView>(R.id.iv_logout).setOnClickListener { LogoutHelper.showLogoutConfirmation(this) }
        
        rvAlerts = findViewById(R.id.rv_parent_alerts)
        pbLoading = findViewById(R.id.pb_loading)
        tvEmptyAlerts = findViewById(R.id.tv_empty_alerts)

        alertsAdapter = ParentAlertsAdapter(alertsList) { alert ->
            if (alert.status == "Not Seen") {
                markAlertAsSeen(alert)
            }
        }
        
        rvAlerts.layoutManager = LinearLayoutManager(this)
        rvAlerts.adapter = alertsAdapter

        // Setup Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_alerts

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, ParentDashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_alerts -> true
                R.id.nav_counseling -> {
                    val intent = Intent(this, ParentCounselingActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    val intent = Intent(this, ParentProfileActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }

        fetchMyChildsAlerts()
    }

    private fun fetchMyChildsAlerts() {
        pbLoading.visibility = View.VISIBLE
        // Adjust IP/URL for your setup
        val url = "${ApiConfig.BASE_URL}/api/alerts/student/$schoolCode/$rollNumber"

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                pbLoading.visibility = View.GONE
                alertsList.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    alertsList.add(
                        ParentAlertData(
                            id = obj.getInt("alert_id"),
                            studentName = obj.optString("student_name", "Unknown"),
                            rollNumber = obj.optString("roll_number", "N/A"),
                            alertType = obj.getString("alert_type"),
                            message = obj.getString("message"),
                            sentBy = obj.optString("sent_by", "Unknown"),
                            date = obj.getString("date"),
                            status = obj.getString("status"),
                            priority = obj.optString("priority", "Low")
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
                Toast.makeText(this, "Failed to load alerts", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }
    
    private fun markAlertAsSeen(alert: ParentAlertData) {
        val url = "${ApiConfig.BASE_URL}/api/alerts/read/${alert.id}"
        val request = JsonObjectRequest(
            Request.Method.PUT, url, null,
            { response ->
                // Update local list without re-fetching entire list
                val index = alertsList.indexOfFirst { it.id == alert.id }
                if (index != -1) {
                    alertsList[index].status = "Seen"
                    alertsAdapter.notifyItemChanged(index)
                }
            },
            { error ->
                // Silently fail or log
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    // Data Class
    data class ParentAlertData(
        val id: Int,
        val studentName: String,
        val rollNumber: String,
        val alertType: String,
        val message: String,
        val sentBy: String,
        val date: String,
        var status: String,
        val priority: String
    )

    // Adapter matching parent alert layout
    inner class ParentAlertsAdapter(
        private val alerts: List<ParentAlertData>,
        private val onAlertClick: (ParentAlertData) -> Unit
    ) : RecyclerView.Adapter<ParentAlertsAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate: TextView = view.findViewById(R.id.tv_alert_date)
            val tvRoll: TextView = view.findViewById(R.id.tv_alert_roll)
            val tvStatus: TextView = view.findViewById(R.id.tv_alert_status)
            val tvStudent: TextView = view.findViewById(R.id.tv_alert_student)
            val tvType: TextView = view.findViewById(R.id.tv_alert_type)
            val tvTeacher: TextView = view.findViewById(R.id.tv_alert_teacher)
            val tvMessage: TextView = view.findViewById(R.id.tv_alert_message)
            
            val llBg: LinearLayout = view.findViewById(R.id.ll_alert_bg)
            val ivIcon: ImageView = view.findViewById(R.id.iv_alert_icon)
            val flIconBg: FrameLayout = view.findViewById(R.id.fl_alert_icon_bg)
            
            init {
                view.setOnClickListener {
                    onAlertClick(alerts[adapterPosition])
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_parent_alert, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val alert = alerts[position]
            holder.tvDate.text = alert.date
            holder.tvRoll.text = "Roll No: ${alert.rollNumber}"
            holder.tvStudent.text = alert.studentName
            holder.tvType.text = alert.alertType
            holder.tvTeacher.text = "Sent by: ${alert.sentBy}"
            holder.tvMessage.text = alert.message
            holder.tvStatus.text = if (alert.status == "Seen") "Seen" else "New"

            // Style status
            if (alert.status == "Seen") {
                holder.tvStatus.background = holder.itemView.context.resources.getDrawable(R.drawable.bg_stat_green_light, null)
                holder.tvStatus.setTextColor(holder.itemView.context.resources.getColor(android.R.color.holo_green_dark, null))
            } else {
                holder.tvStatus.background = holder.itemView.context.resources.getDrawable(R.drawable.bg_stat_red_light, null)
                holder.tvStatus.setTextColor(holder.itemView.context.resources.getColor(android.R.color.holo_red_dark, null))
            }
            
            val isHighRisk = alert.priority.equals("High", true) || 
                             alert.alertType.contains("Attendance", true) || 
                             alert.alertType.contains("Critical", true)
                             
            if (isHighRisk) {
                holder.llBg.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFF1F2"))
                holder.tvType.setTextColor(android.graphics.Color.parseColor("#E11D48")) // Rose 600
                holder.ivIcon.setColorFilter(android.graphics.Color.parseColor("#E11D48"))
                holder.ivIcon.setImageResource(android.R.drawable.ic_dialog_alert) // Generic warning
                holder.flIconBg.setBackgroundResource(R.drawable.bg_stat_red_light)
            } else {
                holder.llBg.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFFFFF"))
                holder.tvType.setTextColor(android.graphics.Color.parseColor("#1E3A8A")) // Blue 900
                holder.ivIcon.setColorFilter(android.graphics.Color.parseColor("#2563EB"))
                holder.ivIcon.setImageResource(R.drawable.ic_nav_alerts)
                holder.flIconBg.setBackgroundResource(R.drawable.bg_stat_blue_light)
            }
        }

        override fun getItemCount() = alerts.size
    }
}
