package com.simats.vidhyarakshak

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import android.widget.Toast
import android.view.View
import java.util.Calendar
import java.util.Locale
import java.text.SimpleDateFormat

class AdminCounselingActivity : ComponentActivity() {

    private lateinit var recordsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_counseling)

        recordsContainer = findViewById(R.id.ll_records_container)

        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        refreshRecords()
    }

    private fun refreshRecords() {
        val schoolCode = AdminProfileRepository.schoolCode
        val url = "${ApiConfig.BASE_URL}/get-counseling?school_code=$schoolCode"
        val requestQueue = Volley.newRequestQueue(this)
        
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                recordsContainer.removeAllViews()
                val backendRecords = mutableListOf<CounselingRecord>()
                for (i in 0 until response.length()) {
                    val r = response.getJSONObject(i)
                    backendRecords.add(CounselingRecord(
                        studentRollNo = r.getString("student_roll_no"),
                        studentName = r.getString("student_name"),
                        className = r.getString("class_name"),
                        counselorName = r.getString("counselor_name"),
                        sessionDate = r.getString("session_date"),
                        counselingType = r.getString("counseling_type"),
                        notes = r.optString("notes"),
                        actionPlan = r.optString("action_plan")
                    ))
                }
                
                for (record in backendRecords) {
                    val cardView = layoutInflater.inflate(R.layout.item_admin_counseling_record, null)
                    
                    cardView.findViewById<TextView>(R.id.tv_student).text = record.studentName
                    cardView.findViewById<TextView>(R.id.tv_date).text = "🗓️ ${record.sessionDate}"
                    cardView.findViewById<TextView>(R.id.tv_class_teacher).text = "Class ${record.className} • Teacher: ${record.counselorName}"
                    cardView.findViewById<TextView>(R.id.tv_reason).text = record.counselingType

                    val tvStatus = cardView.findViewById<TextView>(R.id.tv_status)
                    try {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val sessionDate = sdf.parse(record.sessionDate)
                        val cal = Calendar.getInstance()
                        cal.set(Calendar.HOUR_OF_DAY, 0)
                        cal.set(Calendar.MINUTE, 0)
                        cal.set(Calendar.SECOND, 0)
                        cal.set(Calendar.MILLISECOND, 0)
                        val today = cal.time
                        
                        if (sessionDate != null) {
                            if (sessionDate.before(today)) {
                                tvStatus.text = "COMPLETED"
                                tvStatus.setTextColor(android.graphics.Color.parseColor("#10B981"))
                                tvStatus.setBackgroundResource(R.drawable.bg_pill_green_light)
                            } else if (sessionDate.after(today)) {
                                tvStatus.text = "UPCOMING"
                                tvStatus.setTextColor(android.graphics.Color.parseColor("#F59E0B"))
                                tvStatus.setBackgroundResource(R.drawable.bg_pill_blue_light)
                            } else {
                                tvStatus.text = "TODAY"
                                tvStatus.setTextColor(android.graphics.Color.parseColor("#8B5CF6"))
                                tvStatus.setBackgroundResource(R.drawable.bg_stat_purple_light)
                            }
                        }
                    } catch (e: Exception) {
                        tvStatus.visibility = View.GONE
                    }
                    
                    val displayNotes = if (record.notes.isNullOrBlank() || record.notes == "null") "No notes provided." else record.notes
                    cardView.findViewById<TextView>(R.id.tv_notes).text = displayNotes

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 16)
                    cardView.layoutParams = params
                    
                    recordsContainer.addView(cardView)
                }
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(request)
    }
}
