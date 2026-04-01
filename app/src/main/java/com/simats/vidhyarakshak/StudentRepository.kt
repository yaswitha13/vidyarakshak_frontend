package com.simats.vidhyarakshak

/**
 * Shared data source for student records across the entire app.
 * Both the Admin and Teacher dashboards read from this single
 * source of truth so that counts, lists, and alerts stay in sync.
 */

enum class RiskLevel { HIGH, MEDIUM, LOW }

data class StudentRecord(
    val id: String,
    val name: String,
    val className: String,
    val rollNo: String,
    val gender: String,
    val dob: String,
    val attendance: Double,
    val riskLevel: RiskLevel,
    val mathScore: Int,
    val sciScore: Int,
    val engScore: Int,
    val socScore: Int,
    val familyIncome: String,
    val parentsEdu: String,
    val distance: String,
    val parentName: String,
    val mobileNumber: String,
    val parentEmail: String = "",
    val guardianRelation: String = "Father",
    val address: String = "Vidhyanagar Village",
    val lastCounselingDate: String = "None",
    val followUpStatus: String = "Pending",
    val totalClasses: Int = 0,
    val presentDays: Int = 0,
    val absentDays: Int = 0
) {
    /** Computed average marks across all subjects. */
    val averageMarks: Int get() = (mathScore + sciScore + engScore + socScore) / 4
    /** Human-readable alert message generated from the student's risk profile. */
    fun alertMessage(): String = when (riskLevel) {
        RiskLevel.HIGH -> when {
            attendance < 65.0 -> "Continuous absence — attendance at $attendance%. Immediate intervention needed."
            mathScore < 50 || sciScore < 50 || engScore < 50 ->
                "Grades dropped significantly. Average score below passing threshold."
            else -> "Multiple risk indicators detected. Requires urgent follow-up."
        }
        RiskLevel.MEDIUM -> when {
            attendance >= 65.0 && attendance < 75.0 -> "Attendance declining ($attendance%). Monitor closely."
            else -> "Missed consecutive assignments. Performance needs attention."
        }
        RiskLevel.LOW -> "Student performing well. Routine check recommended."
    }
}

object StudentRepository {

    private var nextId = 100

    val students: MutableList<StudentRecord> = mutableListOf()

    /** Refreshes students list from backend data. */
    fun syncStudents(backendStudents: List<StudentRecord>) {
        students.clear()
        students.addAll(backendStudents)
    }

    /** Adds a new student to the shared repository. */
    fun addStudent(
        name: String,
        className: String,
        rollNo: String,
        gender: String = "Not Specified",
        dob: String = "Not Specified",
        familyIncome: String = "",
        parentsEdu: String = "",
        distance: String = "",
        parentName: String = "",
        mobileNumber: String = "",
        parentEmail: String = "",
        address: String = "Not Specified"
    ): StudentRecord {
        val record = StudentRecord(
            id = "card_new_${nextId++}",
            name = name,
            className = className,
            rollNo = rollNo,
            gender = gender,
            dob = dob,
            attendance = 100.0,
            riskLevel = RiskLevel.LOW,
            mathScore = 0, sciScore = 0, engScore = 0, socScore = 0,
            familyIncome = familyIncome,
            parentsEdu = parentsEdu,
            distance = distance,
            parentName = if (parentName.isNotEmpty()) parentName else "Guardian of $name",
            mobileNumber = if (mobileNumber.isNotEmpty()) mobileNumber else "90000 00000",
            parentEmail = parentEmail,
            address = address
        )
        students.add(record)
        return record
    }

    fun countByRisk(level: RiskLevel) = students.count { it.riskLevel == level }
    fun totalCount() = students.size

    /** Returns students ordered HIGH → MEDIUM → LOW for the Recent Alerts list. */
    fun studentsForAlerts(): List<StudentRecord> =
        students.sortedBy {
            when (it.riskLevel) {
                RiskLevel.HIGH   -> 0
                RiskLevel.MEDIUM -> 1
                RiskLevel.LOW    -> 2
            }
        }

    fun updateMarks(rollNo: String, subject: String, score: Int) {
        val index = students.indexOfFirst { it.rollNo == rollNo }
        if (index != -1) {
            val student = students[index]
            val updatedStudent = when (subject.lowercase()) {
                "math", "mathematics" -> student.copy(mathScore = score)
                "science" -> student.copy(sciScore = score)
                "english" -> student.copy(engScore = score)
                "social studies", "social", "soc" -> student.copy(socScore = score)
                else -> student // Or handle other subjects if needed
            }
            students[index] = updatedStudent
        }
    }

    fun getStudentByRollNo(rollNo: String): StudentRecord? =
        students.find { it.rollNo == rollNo }

    fun updateAttendance(rollNo: String, isPresent: Boolean) {
        val index = students.indexOfFirst { it.rollNo == rollNo }
        if (index != -1) {
            val student = students[index]
            val newAttendance = if (isPresent) {
                (student.attendance + 1.0).coerceAtMost(100.0)
            } else {
                (student.attendance - 2.0).coerceAtLeast(0.0)
            }
            students[index] = student.copy(attendance = newAttendance)
        }
    }

    fun updateParentInfo(rollNo: String, parentName: String, phone: String) {
        val index = students.indexOfFirst { it.rollNo == rollNo }
        if (index != -1) {
            students[index] = students[index].copy(
                parentName = parentName,
                mobileNumber = phone
            )
        }
    }

    fun getNextRollNo(className: String): String {
        val classNum = className.filter { it.isDigit() }
        if (classNum.isEmpty()) return "0000"
        
        // Find existing roll numbers for this class to ensure uniqueness
        val existingRolls = students.filter { 
            val studentClassNum = it.className.filter { c -> c.isDigit() }
            studentClassNum == classNum
        }.map { it.rollNo }

        var nextSeq = 1
        var rollNo: String
        do {
            // New logic: Class + 2-digit student serial number
            // Example: 10th class + serial 1 = 1001, 9th class + serial 1 = 901
            rollNo = classNum + String.format("%02d", nextSeq)
            nextSeq++
        } while (existingRolls.contains(rollNo))
        
        return rollNo
    }
}

object ParentSession {
    var studentId: String = "" // Backend ID
    var currentRollNo: String = "" // Set during login
    var currentSchoolCode: String = "" // Set during login
    var role: String = "Parent"
}

