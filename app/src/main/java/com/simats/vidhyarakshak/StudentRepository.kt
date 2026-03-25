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
    val attendance: Int,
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
            attendance < 65 -> "Continuous absence — attendance at $attendance%. Immediate intervention needed."
            mathScore < 50 || sciScore < 50 || engScore < 50 ->
                "Grades dropped significantly. Average score below passing threshold."
            else -> "Multiple risk indicators detected. Requires urgent follow-up."
        }
        RiskLevel.MEDIUM -> when {
            attendance in 65..74 -> "Attendance declining ($attendance%). Monitor closely."
            else -> "Missed consecutive assignments. Performance needs attention."
        }
        RiskLevel.LOW -> "Student performing well. Routine check recommended."
    }
}

object StudentRepository {

    private var nextId = 100

    val students: MutableList<StudentRecord> = mutableListOf(
        StudentRecord(
            id = "card_rahul",
            name = "Rahul Kumar",
            className = "10th",
            rollNo = "1001",
            gender = "Male",
            dob = "12/05/2009",
            attendance = 85,
            riskLevel = RiskLevel.LOW,
            mathScore = 82, sciScore = 78, engScore = 85, socScore = 80,
            familyIncome = "₹15,000-25,000",
            parentsEdu = "High School",
            distance = "3 km",
            parentName = "Suresh Kumar",
            mobileNumber = "98765 43210"
        ),
        StudentRecord(
            id = "card_priya",
            name = "Priya Sharma",
            className = "10th",
            rollNo = "1002",
            gender = "Female",
            dob = "24/11/2009",
            attendance = 92,
            riskLevel = RiskLevel.LOW,
            mathScore = 90, sciScore = 88, engScore = 92, socScore = 85,
            familyIncome = "₹25,000-35,000",
            parentsEdu = "Graduate",
            distance = "2 km",
            parentName = "Vijay Sharma",
            mobileNumber = "98765 43211"
        ),
        StudentRecord(
            id = "card_amit",
            name = "Amit Verma",
            className = "9th",
            rollNo = "901",
            gender = "Male",
            dob = "10/02/2010",
            attendance = 65,
            riskLevel = RiskLevel.HIGH,
            mathScore = 45, sciScore = 50, engScore = 48, socScore = 55,
            familyIncome = "₹10,000-15,000",
            parentsEdu = "Primary",
            distance = "8 km",
            parentName = "Manoj Verma",
            mobileNumber = "98765 43212"
        ),
        StudentRecord(
            id = "card_sneha",
            name = "Sneha Patel",
            className = "9th",
            rollNo = "902",
            gender = "Female",
            dob = "05/08/2010",
            attendance = 75,
            riskLevel = RiskLevel.MEDIUM,
            mathScore = 65, sciScore = 70, engScore = 68, socScore = 72,
            familyIncome = "₹20,000-30,000",
            parentsEdu = "High School",
            distance = "5 km",
            parentName = "Raj Patel",
            mobileNumber = "98765 43213"
        ),
        StudentRecord(
            id = "card_rajesh",
            name = "Rajesh Singh",
            className = "8th",
            rollNo = "801",
            gender = "Male",
            dob = "18/03/2011",
            attendance = 58,
            riskLevel = RiskLevel.HIGH,
            mathScore = 40, sciScore = 42, engScore = 38, socScore = 45,
            familyIncome = "₹8,000-12,000",
            parentsEdu = "Primary",
            distance = "10 km",
            parentName = "Karan Singh",
            mobileNumber = "98765 43214"
        ),
        StudentRecord(
            id = "card_ramesh",
            name = "Ramesh Yadav",
            className = "8th",
            rollNo = "802",
            gender = "Male",
            dob = "15/05/2011",
            attendance = 78,
            riskLevel = RiskLevel.HIGH,
            mathScore = 55, sciScore = 60, engScore = 58, socScore = 62,
            familyIncome = "₹12,000-18,000",
            parentsEdu = "Middle School",
            distance = "7 km",
            parentName = "Deepak Yadav",
            mobileNumber = "98765 43215"
        ),
        StudentRecord(
            id = "card_anjali",
            name = "Anjali Singh",
            className = "8th",
            rollNo = "803",
            gender = "Female",
            dob = "21/09/2011",
            attendance = 92,
            riskLevel = RiskLevel.LOW,
            mathScore = 95, sciScore = 92, engScore = 94, socScore = 90,
            familyIncome = "₹30,000-45,000",
            parentsEdu = "Post Graduate",
            distance = "3 km",
            parentName = "Anand Singh",
            mobileNumber = "98765 43216"
        )
    )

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
        mobileNumber: String = ""
    ): StudentRecord {
        val record = StudentRecord(
            id = "card_new_${nextId++}",
            name = name,
            className = className,
            rollNo = rollNo,
            gender = gender,
            dob = dob,
            attendance = 100,          // new student starts with full attendance
            riskLevel = RiskLevel.LOW, // default until AI evaluates
            mathScore = 0, sciScore = 0, engScore = 0, socScore = 0,
            familyIncome = familyIncome,
            parentsEdu = parentsEdu,
            distance = distance,
            parentName = if (parentName.isNotEmpty()) parentName else "Guardian of $name",
            mobileNumber = if (mobileNumber.isNotEmpty()) mobileNumber else "90000 00000"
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
                (student.attendance + 1).coerceAtMost(100)
            } else {
                (student.attendance - 2).coerceAtLeast(0)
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
    var currentRollNo: String = "" // Set during login
    var currentSchoolCode: String = "" // Set during login
}

