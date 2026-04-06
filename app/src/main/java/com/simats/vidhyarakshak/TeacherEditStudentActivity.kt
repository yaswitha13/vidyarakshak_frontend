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

class TeacherEditStudentActivity : AppCompatActivity() {
    private var studentId: String = ""
    private var currentRollNo: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_edit_student)

        studentId = intent.getStringExtra("STUDENT_ID") ?: ""
        if (studentId.isEmpty()) {
            Toast.makeText(this, "Student ID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupSpinners()
        setupDatePicker()
        fetchStudentDetails()

        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }
        findViewById<Button>(R.id.btn_cancel).setOnClickListener { finish() }

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            saveStudentDetails()
        }

        setupBottomNavigation()
        attachValidations()
    }

    private fun attachValidations() {
        val etFullName = findViewById<EditText>(R.id.et_full_name)
        val etDob = findViewById<EditText>(R.id.et_dob)
        val etGuardianName = findViewById<EditText>(R.id.et_guardian_name)
        val etParentPhone = findViewById<EditText>(R.id.et_parent_phone)
        val etParentEmail = findViewById<EditText>(R.id.et_parent_email)
        val etIncome = findViewById<EditText>(R.id.et_income)
        val etDistance = findViewById<EditText>(R.id.et_distance)
        val etAddress = findViewById<EditText>(R.id.et_address)

        ValidationUtils.attachRealTimeValidation(etFullName, "name") {}
        ValidationUtils.attachRealTimeValidation(etDob, "required") {}
        ValidationUtils.attachRealTimeValidation(etGuardianName, "name") {}
        ValidationUtils.attachRealTimeValidation(etParentPhone, "phone") {}
        ValidationUtils.attachRealTimeValidation(etParentEmail, "email") {}
        ValidationUtils.attachRealTimeValidation(etIncome, "income") {}
        ValidationUtils.attachRealTimeValidation(etDistance, "distance") {}
        ValidationUtils.attachRealTimeValidation(etAddress, "required") {}
    }

    private fun fetchStudentDetails() {
        val url = "${ApiConfig.BASE_URL}/get-student/$studentId"
        val requestQueue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            { response ->
                fillFields(response)
            },
            { error ->
                Toast.makeText(this, "Error fetching student details", Toast.LENGTH_SHORT).show()
                finish()
            }
        )
        requestQueue.add(jsonObjectRequest)
    }

    private fun fillFields(s: JSONObject) {
        currentRollNo = s.getString("roll_no")
        findViewById<EditText>(R.id.et_full_name).setText(s.optString("name"))
        findViewById<EditText>(R.id.et_roll_no).setText(currentRollNo)
        findViewById<EditText>(R.id.et_dob).setText(s.optString("dob"))
        findViewById<EditText>(R.id.et_guardian_name).setText(s.optString("parent_name"))
        findViewById<EditText>(R.id.et_parent_phone).setText(s.optString("mobile_number"))
        findViewById<EditText>(R.id.et_parent_email).setText(s.optString("parent_email"))
        findViewById<EditText>(R.id.et_address).setText(s.optString("address"))
        findViewById<EditText>(R.id.et_income).setText(s.optString("family_income"))
        findViewById<EditText>(R.id.et_education).setText(s.optString("parents_edu"))
        findViewById<EditText>(R.id.et_siblings).setText(s.optInt("num_siblings", 0).toString())
        findViewById<EditText>(R.id.et_father_job).setText(s.optString("parents_occ"))
        findViewById<EditText>(R.id.et_distance).setText(s.optString("distance"))

        // Set Spinners
        val classValue = s.optString("class_name")
        val genderValue = s.optString("gender")
        val envValue = s.optString("home_env")

        setSpinnerValue(findViewById(R.id.sp_class), classValue)
        setSpinnerValue(findViewById(R.id.sp_gender), genderValue)
        
        val spEnv = findViewById<Spinner>(R.id.sp_environment)
        val envOptions = arrayOf("Supportive", "Neutral", "Challenging", "Others")
        if (envOptions.contains(envValue)) {
            setSpinnerValue(spEnv, envValue)
        } else if (envValue.isNotEmpty()) {
            setSpinnerValue(spEnv, "Others")
            findViewById<EditText>(R.id.et_environment_other).setText(envValue)
            findViewById<EditText>(R.id.et_environment_other).visibility = View.VISIBLE
        }
    }

    private fun setSpinnerValue(spinner: Spinner, value: String) {
        val adapter = spinner.adapter as ArrayAdapter<String>
        val pos = adapter.getPosition(value)
        if (pos != -1) spinner.setSelection(pos)
    }

    private fun saveStudentDetails() {
        val name = findViewById<EditText>(R.id.et_full_name).text.toString().trim()
        val classSpinner = findViewById<Spinner>(R.id.sp_class)
        val selectedClass = classSpinner.selectedItem?.toString() ?: ""
        val dob = findViewById<EditText>(R.id.et_dob).text.toString().trim()
        val genderSpinner = findViewById<Spinner>(R.id.sp_gender)
        val gender = genderSpinner.selectedItem?.toString() ?: ""
        val income = findViewById<EditText>(R.id.et_income).text.toString().trim()
        val education = findViewById<EditText>(R.id.et_education).text.toString().trim()
        val distance = findViewById<EditText>(R.id.et_distance).text.toString().trim()
        val guardianName = findViewById<EditText>(R.id.et_guardian_name).text.toString().trim()
        val parentPhone = findViewById<EditText>(R.id.et_parent_phone).text.toString().trim()
        val parentEmail = findViewById<EditText>(R.id.et_parent_email).text.toString().trim()
        val address = findViewById<EditText>(R.id.et_address).text.toString().trim()
        val siblings = findViewById<EditText>(R.id.et_siblings).text.toString().trim()
        val fatherJob = findViewById<EditText>(R.id.et_father_job).text.toString().trim()
        
        val envSpinner = findViewById<Spinner>(R.id.sp_environment)
        val selectedEnv = envSpinner.selectedItem?.toString() ?: ""
        val environment = if (selectedEnv == "Others") {
            findViewById<EditText>(R.id.et_environment_other).text.toString().trim()
        } else {
            selectedEnv
        }

        if (name.isEmpty() || selectedClass == "Select Class" || guardianName.isEmpty() || parentPhone.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!ValidationUtils.isValidName(name)) {
            Toast.makeText(this, "Student Name must contain only letters, spaces, and be at least 3 characters long", Toast.LENGTH_LONG).show()
            return
        }

        if (!ValidationUtils.isValidAnnualIncome(income)) {
            Toast.makeText(this, "Please enter a valid annual income (e.g., Below ₹50,000/year)", Toast.LENGTH_LONG).show()
            return
        }

        if (!ValidationUtils.isValidDistance(distance)) {
            Toast.makeText(this, "Please enter a valid distance (e.g., 2 km)", Toast.LENGTH_LONG).show()
            return
        }

        // Phone Validation (10 digits starting with 6-9) - Skip if blank, "nil", or "no"
        val phoneTrim = parentPhone.trim()
        if (phoneTrim != "" && phoneTrim.lowercase() != "nil" && phoneTrim.lowercase() != "no") {
            if (!phoneTrim.matches(Regex("^[6-9][0-9]{9}$"))) {
                Toast.makeText(this, "Phone number must be exactly 10 digits and start with 6, 7, 8, or 9", Toast.LENGTH_LONG).show()
                return
            }
        }

        // Email Validation (Gmail only) - Skip if blank, "nil", or "no"
        val emailTrim = parentEmail.trim().lowercase()
        if (emailTrim != "" && emailTrim != "nil" && emailTrim != "no") {
            if (!emailTrim.endsWith("@gmail.com")) {
                Toast.makeText(this, "Email must be a valid Gmail address (ending with @gmail.com)", Toast.LENGTH_LONG).show()
                return
            }
        }

        val url = "${ApiConfig.BASE_URL}/update-student"
        val jsonBody = JSONObject()
        jsonBody.put("roll_no", currentRollNo) // Identifier
        jsonBody.put("name", name)
        jsonBody.put("class_name", selectedClass)
        jsonBody.put("gender", gender)
        jsonBody.put("dob", dob)
        jsonBody.put("family_income", income)
        jsonBody.put("parents_edu", education)
        jsonBody.put("distance", distance)
        jsonBody.put("parent_name", guardianName)
        jsonBody.put("mobile_number", parentPhone)
        jsonBody.put("parent_email", parentEmail)
        jsonBody.put("address", address)
        jsonBody.put("num_siblings", siblings.toIntOrNull() ?: 0)
        jsonBody.put("home_env", environment)
        jsonBody.put("parents_occ", fatherJob)

        val requestQueue = Volley.newRequestQueue(this)
        val request = JsonObjectRequest(Request.Method.POST, url, jsonBody,
            { _ ->
                // Update local repository for immediate UI consistency
                val index = StudentRepository.students.indexOfFirst { it.rollNo == currentRollNo }
                if (index != -1) {
                    val old = StudentRepository.students[index]
                    StudentRepository.students[index] = old.copy(
                        name = name,
                        className = selectedClass,
                        gender = gender,
                        dob = dob,
                        familyIncome = income,
                        parentsEdu = education,
                        distance = distance,
                        parentName = guardianName,
                        mobileNumber = parentPhone,
                        parentEmail = parentEmail,
                        address = address
                    )
                }

                Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            },
            { error ->
                Toast.makeText(this, "Update failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        requestQueue.add(request)
    }

    private fun setupSpinners() {
        val classes = arrayOf("Select Class", "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th", "11th", "12th")
        val genders = arrayOf("Select Gender", "Male", "Female", "Other")
        val environments = arrayOf("Select Environment", "Supportive", "Neutral", "Challenging", "Others")

        findViewById<Spinner>(R.id.sp_class).adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, classes).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        findViewById<Spinner>(R.id.sp_gender).adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genders).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        val spEnv = findViewById<Spinner>(R.id.sp_environment)
        spEnv.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, environments).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val etEnvOther = findViewById<EditText>(R.id.et_environment_other)
        spEnv.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                etEnvOther.visibility = if (environments[position] == "Others") View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun setupDatePicker() {
        val etDob = findViewById<EditText>(R.id.et_dob)
        etDob.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                etDob.setText("$d/${m + 1}/$y")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_students
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startAndClear(TeacherDashboardActivity::class.java); true }
                R.id.nav_students -> { startAndClear(TeacherAllStudentsActivity::class.java); true }
                R.id.nav_ai_risk -> { startAndClear(TeacherAIRiskActivity::class.java); true }
                R.id.nav_profile -> { startAndClear(TeacherProfileActivity::class.java); true }
                else -> false
            }
        }
    }

    private fun startAndClear(cls: Class<*>) {
        val intent = Intent(this, cls)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}
