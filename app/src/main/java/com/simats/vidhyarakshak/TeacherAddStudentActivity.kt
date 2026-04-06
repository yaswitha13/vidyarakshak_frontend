package com.simats.vidhyarakshak

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import android.app.DatePickerDialog
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONObject
import java.util.Calendar
class TeacherAddStudentActivity : androidx.appcompat.app.AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_add_student)

        fetchStudentsFromBackend()
        setupSpinners()
        setupDatePicker()

        // Cancel Button
        findViewById<Button>(R.id.btn_cancel).setOnClickListener {
            finish()
        }

        val etFullName = findViewById<EditText>(R.id.et_full_name)
        val etGuardianName = findViewById<EditText>(R.id.et_guardian_name)
        val etParentPhone = findViewById<EditText>(R.id.et_parent_phone)
        val etParentEmail = findViewById<EditText>(R.id.et_parent_email)
        val etDob = findViewById<EditText>(R.id.et_dob)
        val etIncome = findViewById<EditText>(R.id.et_income)
        val etDistance = findViewById<EditText>(R.id.et_distance)
        val etAddress = findViewById<EditText>(R.id.et_address)
        val spClass = findViewById<Spinner>(R.id.sp_class)
        val spGender = findViewById<Spinner>(R.id.sp_gender)

        val tvIncomeError = findViewById<android.widget.TextView>(R.id.tv_income_error)
        val tvDistanceError = findViewById<android.widget.TextView>(R.id.tv_distance_error)

        // --- REAL-TIME VALIDATION ---
        ValidationUtils.attachRealTimeValidation(etFullName, "name") {}
        ValidationUtils.attachRealTimeValidation(etGuardianName, "name") {}
        ValidationUtils.attachRealTimeValidation(etParentPhone, "phone") {}
        ValidationUtils.attachRealTimeValidation(etParentEmail, "email") {}
        ValidationUtils.attachRealTimeValidation(etDob, "required") {}
        ValidationUtils.attachRealTimeValidation(etIncome, "income") { isValid ->
            if (isValid) {
                tvIncomeError.visibility = View.GONE
            } else {
                val input = etIncome.text.toString().trim()
                tvIncomeError.text = if (input.isEmpty()) "Annual income is required" else "Enter valid annual income"
                tvIncomeError.visibility = View.VISIBLE
            }
        }
        ValidationUtils.attachRealTimeValidation(etDistance, "distance") { isValid ->
            tvDistanceError.visibility = if (isValid) View.GONE else View.VISIBLE
        }
        ValidationUtils.attachRealTimeValidation(etAddress, "required") {}

        findViewById<Button>(R.id.btn_add_student).setOnClickListener {
            val name = etFullName.text.toString().trim()
            val selectedClass = spClass.selectedItem?.toString() ?: ""
            val dob = etDob.text.toString().trim()
            val gender = spGender.selectedItem?.toString() ?: ""
            val income = etIncome.text.toString().trim()
            val distance = etDistance.text.toString().trim()
            val guardianName = etGuardianName.text.toString().trim()
            val parentPhone = etParentPhone.text.toString().trim()
            val parentEmail = etParentEmail.text.toString().trim()
            val address = etAddress.text.toString().trim()
            
            // --- VALIDATION ---
            if (name.isEmpty() || selectedClass.isEmpty() || selectedClass.contains("Select") ||
                dob.isEmpty() || gender.isEmpty() || gender.contains("Select") ||
                guardianName.isEmpty() || parentPhone.isEmpty() || 
                address.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidName(name)) {
                Toast.makeText(this, "Please enter a valid name", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidName(guardianName)) {
                Toast.makeText(this, "Please enter a valid guardian name", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidAnnualIncome(income)) {
                tvIncomeError.text = if (income.isEmpty()) "Annual income is required" else "Enter valid annual income"
                tvIncomeError.visibility = View.VISIBLE
                etIncome.requestFocus()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidDistance(distance)) {
                tvDistanceError.visibility = View.VISIBLE
                etDistance.requestFocus()
                return@setOnClickListener
            }

            // Phone Validation
            val phoneTrim = parentPhone.trim()
                if (!ValidationUtils.isValidPhoneNumber(phoneTrim)) {
                    Toast.makeText(this, "Please enter a valid 10-digit phone number starting with 6-9", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

            // Email Validation
            val emailTrim = parentEmail.trim().lowercase()
            if (emailTrim != "" && emailTrim != "nil" && emailTrim != "no") {
                if (!ValidationUtils.isValidEmail(emailTrim)) {
                    Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            val finalClass = if (TeacherSession.assignedClass.isNotBlank()) {
                TeacherSession.normalizeClass(TeacherSession.assignedClass)
            } else {
                selectedClass
            }

            val finalRollNo = StudentRepository.getNextRollNo(finalClass)

            // --- CONNECT TO BACKEND ---
            val url = "${ApiConfig.BASE_URL}/add-student"
            val jsonBody = JSONObject()
            jsonBody.put("name", name)
            jsonBody.put("class_name", finalClass)
            jsonBody.put("roll_no", finalRollNo)
            jsonBody.put("school_code", TeacherSession.currentSchoolCode)
            jsonBody.put("gender", if (gender.contains("Select")) "Not Specified" else gender)
            jsonBody.put("dob", if (dob.isEmpty()) "Not Specified" else dob)
            jsonBody.put("family_income", income)
            jsonBody.put("distance", distance)
            jsonBody.put("parent_name", guardianName)
            jsonBody.put("mobile_number", parentPhone)
            jsonBody.put("parent_email", parentEmail)
            jsonBody.put("address", address)

            val requestQueue = Volley.newRequestQueue(this)
            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonBody,
                { response ->
                    // Add locally for UI consistency (optional but helpful)
                    StudentRepository.addStudent(
                        name = name, className = finalClass, rollNo = finalRollNo,
                        gender = gender, dob = dob, familyIncome = income,
                        distance = distance,
                        parentName = guardianName, mobileNumber = parentPhone,
                        parentEmail = parentEmail, address = address
                    )
                    Toast.makeText(this, "Student details stored successfully", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, TeacherAllStudentsActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                },
                { error ->
                    var message = "Error adding student to server"
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            val errorJson = JSONObject(String(error.networkResponse.data))
                            message = errorJson.optString("message", message)
                        } catch (e: Exception) { e.printStackTrace() }
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            )
            requestQueue.add(jsonObjectRequest)
        }

        // Logout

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
                    val intent = Intent(this, TeacherAllStudentsActivity::class.java)
                    startActivity(intent)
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

    private fun fetchStudentsFromBackend() {
        val schoolCode = java.net.URLEncoder.encode(TeacherSession.currentSchoolCode, "UTF-8")
        val className = java.net.URLEncoder.encode(TeacherSession.assignedClass, "UTF-8")
        val url = "${ApiConfig.BASE_URL}/get-students?school_code=$schoolCode&class_name=$className"
        val requestQueue = Volley.newRequestQueue(this)

        val jsonArrayRequest = com.android.volley.toolbox.JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                val backendList = mutableListOf<StudentRecord>()
                for (i in 0 until response.length()) {
                    val s = response.getJSONObject(i)
                    backendList.add(StudentRecord(
                        id = "db_${s.getString("roll_no")}",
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
                        mobileNumber = s.optString("mobile_number", "")
                    ))
                }
                
                StudentRepository.syncStudents(backendList)
                updateRollNo()
            },
            { error ->
                error.printStackTrace()
            }
        )
        requestQueue.add(jsonArrayRequest)
    }

    private fun setupSpinners() {
        val assignedClass = TeacherSession.assignedClass
        val classes = if (assignedClass.isNotBlank()) {
            arrayOf(assignedClass)
        } else {
            arrayOf("Select Class", "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th", "11th", "12th")
        }
        val genders = arrayOf("Select Gender", "Male", "Female", "Other")

        val classAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, classes)
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        val spClass = findViewById<Spinner>(R.id.sp_class)
        spClass.adapter = classAdapter

        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.sp_gender).adapter = genderAdapter


        // Initial Roll Number generation
        updateRollNo()

        // Update roll number when class changes
        spClass.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                updateRollNo()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun updateRollNo() {
        val spClass = findViewById<Spinner>(R.id.sp_class)
        val selectedClass = spClass.selectedItem?.toString() ?: ""
        if (selectedClass != "Select Class") {
            val nextRollNo = StudentRepository.getNextRollNo(selectedClass)
            findViewById<EditText>(R.id.et_roll_no).setText(nextRollNo)
        } else {
            findViewById<EditText>(R.id.et_roll_no).setText("")
        }
    }

    private fun setupDatePicker() {
        val etDob = findViewById<EditText>(R.id.et_dob)
        etDob.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val date = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                etDob.setText(date)
            }, year, month, day)
            dpd.show()
        }
    }
}
