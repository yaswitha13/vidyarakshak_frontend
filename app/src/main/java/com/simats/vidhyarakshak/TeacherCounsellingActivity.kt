package com.simats.vidhyarakshak

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.Calendar

class TeacherCounsellingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_counselling)

        setupSpinners()
        setupDatePickers()
        handleIntentData()
        prefillTeacherInfo()
        fetchTeacherHistoryFromBackend()

        // Back Button
        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        // Logout

        // Save Button
        findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
            val spStudent = findViewById<Spinner>(R.id.sp_student)
            val spType = findViewById<Spinner>(R.id.sp_counseling_type)
            val spDropout = findViewById<Spinner>(R.id.sp_dropout_reason)
            val spMood = findViewById<Spinner>(R.id.sp_mood)
            val spStatus = findViewById<Spinner>(R.id.sp_status)
            val spBehavior = findViewById<Spinner>(R.id.sp_behavior)
            val spParent = findViewById<Spinner>(R.id.sp_parent_status)
            val etNotes = findViewById<EditText>(R.id.et_notes)
            val etAction = findViewById<EditText>(R.id.et_action_plan)
            val etFollowup = findViewById<EditText>(R.id.et_followup_date)

            // Identify student
            val studentIdFromIntent = intent.getStringExtra("STUDENT_ID")
            val selectedStudent: StudentRecord? = if (studentIdFromIntent != null) {
                StudentRepository.students.find { it.id == studentIdFromIntent }
            } else {
                val pos = spStudent.selectedItemPosition
                if (pos > 0) {
                    val classStudents = TeacherSession.classStudents()
                    StudentRepository.getStudentByRollNo(classStudents[pos - 1].rollNo)
                } else null
            }

            if (selectedStudent == null) {
                Toast.makeText(this, "Please select a student", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val counselor = TeacherSession.teacherName
            val date = findViewById<EditText>(R.id.et_session_date).text.toString()
            
            // Collect all data
            val jsonBody = JSONObject()
            jsonBody.put("student_roll_no", selectedStudent.rollNo)
            jsonBody.put("student_name", selectedStudent.name)
            jsonBody.put("class_name", selectedStudent.className)
            jsonBody.put("counselor_name", counselor)
            jsonBody.put("session_date", date)
            jsonBody.put("counseling_type", spType.selectedItem.toString())
            jsonBody.put("dropout_reason", spDropout.selectedItem.toString())
            jsonBody.put("student_mood", spMood.selectedItem.toString())
            jsonBody.put("progress_status", spStatus.selectedItem.toString())
            jsonBody.put("behavior_observation", spBehavior.selectedItem.toString())
            jsonBody.put("parent_involvement", spParent.selectedItem.toString())
            jsonBody.put("notes", etNotes.text.toString())
            jsonBody.put("action_plan", etAction.text.toString())
            jsonBody.put("followup_date", etFollowup.text.toString())
            jsonBody.put("school_code", TeacherSession.currentSchoolCode)

            val url = "${ApiConfig.BASE_URL}/add-counseling"
            val requestQueue = Volley.newRequestQueue(this)
            val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
                { _ ->
                    Toast.makeText(this, "Counseling Record Saved Systematically!", Toast.LENGTH_SHORT).show()
                    
                    // Sync with local repository so student info reflects new followup date immediately
                    selectedStudent?.let { s ->
                        val index = StudentRepository.students.indexOfFirst { it.id == s.id }
                        if (index != -1) {
                            StudentRepository.students[index] = StudentRepository.students[index].copy(
                                lastCounselingDate = date,
                                followUpStatus = etFollowup.text.toString().ifBlank { "Pending" }
                            )
                        }
                    }

                    // Refresh histories
                    fetchTeacherHistoryFromBackend()
                    if (selectedStudent != null) fetchHistoryFromBackend(selectedStudent.rollNo)
                    
                    // Clear some fields
                    etNotes.setText("")
                    etAction.setText("")
                },
                { error ->
                    Toast.makeText(this, "Error saving record: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
            requestQueue.add(request)
        }

        // Reminder Button
        findViewById<MaterialButton>(R.id.btn_reminder).setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val date = "$selectedYear-${selectedMonth + 1}-$selectedDay"
                Toast.makeText(this, "Follow-up Reminder Set for $date!", Toast.LENGTH_SHORT).show()
                findViewById<EditText>(R.id.et_followup_date).setText(date)
            }, year, month, day).show()
        }


        // Bottom Navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_ai_risk
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, TeacherDashboardActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_students -> {
                    startActivity(Intent(this, TeacherAllStudentsActivity::class.java))
                    finish()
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

    private fun setupSpinners() {
        // Students Spinner dynamically populated from teacher's class
        val classStudents = TeacherSession.classStudents()
        val studentNames = mutableListOf("Select Student")
        studentNames.addAll(classStudents.map { "${it.name} (${it.rollNo})" })

        val studentAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, studentNames)
        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.sp_student).adapter = studentAdapter

        // Counseling Type Spinner
        val types = arrayOf("Select Counseling Type", "Academic Support", "Behavioral Intervention", "Career Guidance", "Personal Counseling", "Other")
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        val spType = findViewById<Spinner>(R.id.sp_counseling_type)
        spType.adapter = typeAdapter
        
        val etTypeOther = findViewById<EditText>(R.id.et_counseling_type_other)
        spType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                etTypeOther.visibility = if (types[position] == "Other") View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Dropout Reason Spinner
        val dropoutReasons = arrayOf("Select Dropout Reason", "Financial Constraints", "Academic Struggle", "Distance from School", "Family Background", "Other")
        val dropoutAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dropoutReasons)
        dropoutAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        val spDropout = findViewById<Spinner>(R.id.sp_dropout_reason)
        spDropout.adapter = dropoutAdapter

        val etDropoutOther = findViewById<EditText>(R.id.et_dropout_reason_other)
        spDropout.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                etDropoutOther.visibility = if (dropoutReasons[position] == "Other") View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Mood Spinner
        val moods = arrayOf("Select Student Mood", "Happy/Engaged", "Neutral/Observant", "Anxious/Stressed", "Disengaged/Withdrawn")
        val moodAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, moods)
        moodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.sp_mood).adapter = moodAdapter

        // Progress Status Spinner
        val statuses = arrayOf("Select Progress", "Improvising", "Stable", "Declining", "Critical")
        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.sp_status).adapter = statusAdapter

        // Behavior Observation Spinner
        val behaviors = arrayOf("Select Behavior", "Excellent Participation", "Polite & Respectful", "Needs Improvement (Disruptive)", "Withdrawn / Quiet", "Frequent Absences / Tardiness", "Improved Behavior")
        val behaviorAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, behaviors)
        behaviorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.sp_behavior).adapter = behaviorAdapter

        // Parent Involvement Spinner
        val parentStatuses = arrayOf("Select Parent Involvement", "Very Active", "Cooperative", "Responsive", "No Involvement")
        val parentAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, parentStatuses)
        parentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.sp_parent_status).adapter = parentAdapter
    }

    private fun prefillTeacherInfo() {
        findViewById<EditText>(R.id.et_counselor_name).setText(TeacherSession.teacherName)
        val c = Calendar.getInstance()
        val date = "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"
        findViewById<EditText>(R.id.et_session_date).setText(date)
    }

    private fun handleIntentData() {
        val studentId = intent.getStringExtra("STUDENT_ID")
        val spinner = findViewById<Spinner>(R.id.sp_student)
        
        if (studentId != null) {
            val student = StudentRepository.students.find { it.id == studentId }
            if (student != null) {
                // Hide selection spinner
                spinner.visibility = android.view.View.GONE
                displayStudentInfo(student)
            }
        } else {
            // Setup listener for dynamic selection within the screen
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (position == 0) {
                        findViewById<View>(R.id.cv_student_info_card).visibility = View.GONE
                        findViewById<View>(R.id.ll_history_section).visibility = View.GONE
                    } else {
                        val classStudents = TeacherSession.classStudents()
                        val selectedStudent = classStudents[position - 1]
                        displayStudentInfo(selectedStudent)
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun displayStudentInfo(student: StudentRecord) {
        val infoCard = findViewById<View>(R.id.cv_student_info_card)
        infoCard.visibility = View.VISIBLE
        
        // Update Student Info Card
        findViewById<TextView>(R.id.tv_student_initial).text = student.name.first().toString()
        findViewById<TextView>(R.id.tv_student_name).text = student.name
        findViewById<TextView>(R.id.tv_student_class_roll).text = "${student.className} - ${student.rollNo}"
        findViewById<TextView>(R.id.tv_student_risk).text = student.riskLevel.name
        findViewById<TextView>(R.id.tv_student_attendance).text = String.format("%.1f%%", student.attendance)

        // Color risk text
        val riskColor = when(student.riskLevel) {
            RiskLevel.HIGH -> "#EF4444"
            RiskLevel.MEDIUM -> "#F59E0B"
            RiskLevel.LOW -> "#10B981"
        }
        findViewById<TextView>(R.id.tv_student_risk).setTextColor(android.graphics.Color.parseColor(riskColor))

        // History Logic
        fetchHistoryFromBackend(student.rollNo)
        fetchTeacherHistoryFromBackend() // Also refresh teacher history
    }

    private fun fetchTeacherHistoryFromBackend() {
        val container = findViewById<android.widget.LinearLayout>(R.id.ll_teacher_history_cards_container)
        container.removeAllViews()

        val teacherName = TeacherSession.teacherName
        val schoolCode = TeacherSession.currentSchoolCode
        val url = "${ApiConfig.BASE_URL}/get-counseling?counselor_name=$teacherName&school_code=$schoolCode"
        val requestQueue = Volley.newRequestQueue(this)
        
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                val backendHistory = mutableListOf<CounselingRecord>()
                for (i in 0 until response.length()) {
                    val r = response.getJSONObject(i)
                    backendHistory.add(parseCounselingRecord(r))
                }
                
                if (backendHistory.isNotEmpty()) {
                    for (record in backendHistory) {
                        container.addView(createTeacherHistoryCard(record))
                    }
                } else {
                    container.addView(createEmptyStateTextView("No history found for your sessions."))
                }
            },
            { _ ->
                container.addView(createEmptyStateTextView("Error loading your history."))
            }
        )
        requestQueue.add(request)
    }

    private fun parseCounselingRecord(r: JSONObject): CounselingRecord {
        return CounselingRecord(
            studentRollNo = r.getString("student_roll_no"),
            studentName = r.getString("student_name"),
            className = r.getString("class_name"),
            counselorName = r.getString("counselor_name"),
            sessionDate = r.getString("session_date"),
            counselingType = r.getString("counseling_type"),
            dropoutReason = r.optString("dropout_reason"),
            studentMood = r.optString("student_mood"),
            progressStatus = r.optString("progress_status"),
            behaviorObservation = r.optString("behavior_observation"),
            parentInvolvement = r.optString("parent_involvement"),
            notes = r.optString("notes"),
            actionPlan = r.optString("action_plan"),
            followupDate = r.optString("followup_date"),
            counselingStatus = r.optString("counseling_status", "Upcoming")
        )
    }

    private fun createEmptyStateTextView(message: String): TextView {
        return TextView(this).apply {
            text = message
            setTextColor(android.graphics.Color.parseColor("#94A3B8"))
            textSize = 14f
            gravity = android.view.Gravity.CENTER
            setPadding(0, (24 * resources.displayMetrics.density).toInt(), 0, (24 * resources.displayMetrics.density).toInt())
        }
    }

    private fun fetchHistoryFromBackend(rollNo: String) {
        val historySection = findViewById<View>(R.id.ll_history_section)
        val historyContainer = findViewById<android.widget.LinearLayout>(R.id.ll_history_cards_container)
        historyContainer.removeAllViews()

        val schoolCode = TeacherSession.currentSchoolCode
        val url = "${ApiConfig.BASE_URL}/get-counseling?roll_no=$rollNo&school_code=$schoolCode"
        val requestQueue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(Request.Method.GET, url, null,
            { response ->
                val backendHistory = mutableListOf<CounselingRecord>()
                for (i in 0 until response.length()) {
                    val r = response.getJSONObject(i)
                    backendHistory.add(parseCounselingRecord(r))
                }
                
                historySection.visibility = View.VISIBLE
                if (backendHistory.isNotEmpty()) {
                    for (record in backendHistory) {
                        historyContainer.addView(createHistoryCard(record))
                    }
                } else {
                    historyContainer.addView(createEmptyStateTextView("No previous counseling records found for this student."))
                }
            },
            { _ ->
                historySection.visibility = View.VISIBLE
                historyContainer.addView(createEmptyStateTextView("Failed to load student history."))
            }
        )
        requestQueue.add(request)
    }

    private fun createHistoryCard(record: CounselingRecord): View {
        val cardView = layoutInflater.inflate(R.layout.item_counseling_history, null)
        val params = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, (12 * resources.displayMetrics.density).toInt(), 0, 0)
        cardView.layoutParams = params

        cardView.findViewById<TextView>(R.id.tv_history_date).text = "🗓️ ${record.sessionDate}"
        cardView.findViewById<TextView>(R.id.tv_history_counselor).text = "By: ${record.counselorName}"
        cardView.findViewById<TextView>(R.id.tv_history_type).text = record.counselingType
        cardView.findViewById<TextView>(R.id.tv_history_type_tag).text = record.counselingType.uppercase()
        cardView.findViewById<TextView>(R.id.tv_history_notes).text = record.notes
        cardView.findViewById<TextView>(R.id.tv_history_action).text = "Action: ${record.actionPlan}"
        
        // Update Status Badge
        val tvStatus = cardView.findViewById<TextView>(R.id.tv_history_status)
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val sessionDate = sdf.parse(record.sessionDate)
            val today = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }.time
            
            if (sessionDate != null) {
                if (sessionDate.before(today)) {
                    tvStatus.text = "COMPLETED"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#10B981")) // Green
                    tvStatus.setBackgroundResource(R.drawable.bg_pill_green_light)
                } else if (sessionDate.after(today)) {
                    tvStatus.text = "UPCOMING"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#F59E0B")) // Orange
                    tvStatus.setBackgroundResource(R.drawable.bg_pill_blue_light)
                } else {
                    tvStatus.text = "TODAY"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#8B5CF6")) // Purple
                    tvStatus.setBackgroundResource(R.drawable.bg_stat_purple_light)
                }
            } else {
                tvStatus.visibility = android.view.View.GONE
            }
        } catch (e: Exception) {
            tvStatus.visibility = android.view.View.GONE
        }

        cardView.setOnClickListener {
            showHistoryDetailsDialog(
                record.sessionDate, record.counselorName, record.counselingType, record.notes,
                record.actionPlan, record.followupDate, record.progressStatus,
                "Student: ${record.studentName} (${record.studentRollNo})"
            )
        }
        return cardView
    }

    private fun createTeacherHistoryCard(record: CounselingRecord): View {
        val cardView = layoutInflater.inflate(R.layout.item_counseling_history, null)
        val params = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, (12 * resources.displayMetrics.density).toInt(), 0, 0)
        cardView.layoutParams = params

        cardView.findViewById<TextView>(R.id.tv_history_date).text = "🗓️ ${record.sessionDate}"
        cardView.findViewById<TextView>(R.id.tv_history_counselor).text = "Student: ${record.studentName} (${record.studentRollNo})"
        cardView.findViewById<TextView>(R.id.tv_history_type).text = record.counselingType
        cardView.findViewById<TextView>(R.id.tv_history_type_tag).text = record.counselingType.uppercase()
        cardView.findViewById<TextView>(R.id.tv_history_notes).text = record.notes
        cardView.findViewById<TextView>(R.id.tv_history_action).text = "Action: ${record.actionPlan}"

        // Update Status Badge
        val tvStatus = cardView.findViewById<TextView>(R.id.tv_history_status)
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val sessionDate = sdf.parse(record.sessionDate)
            val today = java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }.time
            
            if (sessionDate != null) {
                if (sessionDate.before(today)) {
                    tvStatus.text = "COMPLETED"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#10B981")) // Green
                    tvStatus.setBackgroundResource(R.drawable.bg_pill_green_light)
                } else if (sessionDate.after(today)) {
                    tvStatus.text = "UPCOMING"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#F59E0B")) // Orange
                    tvStatus.setBackgroundResource(R.drawable.bg_pill_blue_light)
                } else {
                    tvStatus.text = "TODAY"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#8B5CF6")) // Purple
                    tvStatus.setBackgroundResource(R.drawable.bg_stat_purple_light)
                }
            } else {
                tvStatus.visibility = android.view.View.GONE
            }
        } catch (e: Exception) {
            tvStatus.visibility = android.view.View.GONE
        }

        cardView.setOnClickListener {
            showHistoryDetailsDialog(
                record.sessionDate, record.counselorName, record.counselingType, record.notes,
                record.actionPlan, record.followupDate, record.progressStatus,
                "Student: ${record.studentName} (${record.studentRollNo})"
            )
        }
        return cardView
    }

    private fun setupDatePickers() {
        val etSessionDate = findViewById<EditText>(R.id.et_session_date)
        val etFollowupDate = findViewById<EditText>(R.id.et_followup_date)

        etSessionDate.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val picker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val date = "$selectedYear-${selectedMonth + 1}-$selectedDay"
                etSessionDate.setText(date)
            }, year, month, day)
            
            // Only allow present date
            picker.datePicker.minDate = c.timeInMillis
            picker.datePicker.maxDate = c.timeInMillis
            picker.show()
        }

        etFollowupDate.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val picker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val date = "$selectedYear-${selectedMonth + 1}-$selectedDay"
                etFollowupDate.setText(date)
            }, year, month, day)
            
            // Only allow future dates (starting from tomorrow)
            val tomorrow = Calendar.getInstance()
            tomorrow.add(Calendar.DAY_OF_YEAR, 1)
            picker.datePicker.minDate = tomorrow.timeInMillis
            picker.show()
        }
    }
    private fun showHistoryDetailsDialog(
        date: String,
        counselor: String,
        type: String,
        notes: String,
        actionPlan: String,
        followUp: String,
        status: String,
        studentInfo: String
    ) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_counselling_details, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.tv_dialog_date).text = "🗓️ $date"
        dialogView.findViewById<TextView>(R.id.tv_dialog_counselor).text = "By: $counselor"
        dialogView.findViewById<TextView>(R.id.tv_dialog_student_info).text = studentInfo
        dialogView.findViewById<TextView>(R.id.tv_dialog_type).text = type
        dialogView.findViewById<TextView>(R.id.tv_dialog_notes).text = notes
        dialogView.findViewById<TextView>(R.id.tv_dialog_action_plan).text = actionPlan
        dialogView.findViewById<TextView>(R.id.tv_dialog_followup).text = followUp
        dialogView.findViewById<TextView>(R.id.tv_dialog_status).text = status

        // Color status and type
        val color = when(status.lowercase()) {
            "critical", "declining" -> "#EF4444"
            "stable" -> "#F59E0B"
            else -> "#22C55E"
        }
        dialogView.findViewById<TextView>(R.id.tv_dialog_status).setTextColor(android.graphics.Color.parseColor(color))
        dialogView.findViewById<TextView>(R.id.tv_dialog_type).setTextColor(android.graphics.Color.parseColor(color))

        dialogView.findViewById<ImageView>(R.id.iv_close_dialog).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<MaterialButton>(R.id.btn_dialog_close).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
