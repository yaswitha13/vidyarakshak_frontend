package com.simats.vidhyarakshak

data class StudentAlert(
    val studentId: String,
    val title: String,
    val message: String,
    val date: String,
    val type: String // e.g., "Attendance", "Academic", "Behavior"
)

object AlertRepository {
    val alerts = mutableListOf<StudentAlert>(
        StudentAlert(
            studentId = "card_rahul",
            title = "Academic Performance",
            message = "Rahul has shown great improvement in Mathematics this month. Keep it up!",
            date = "2024-03-01",
            type = "Academic"
        )
    )

    fun getAlertsForStudent(studentId: String) = alerts.filter { it.studentId == studentId }

    fun addAlert(studentId: String, title: String, message: String, date: String, type: String) {
        alerts.add(StudentAlert(studentId, title, message, date, type))
    }
}
