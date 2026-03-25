package com.simats.vidhyarakshak

// ── Domain model ──────────────────────────────────────────────────────────────

data class TeacherData(
    val id: Int,
    val name: String,
    val subject: String,
    val email: String,
    val phone: String,
    var status: TeacherStatus,
    val assignedClass: String = ""
)

enum class TeacherStatus { PENDING, APPROVED, REJECTED }

/**
 * In-memory store for the teacher list shared across the admin session.
 * Because AdminTeachersActivity can be recreated (e.g. via back-stack),
 * keeping the list here ensures newly added teachers are never lost during
 * normal navigation.
 */
object TeacherRepository {


    val teachers: MutableList<TeacherData> = mutableListOf(
        TeacherData(1, "Ms. Kavita Desai",  "English",       "kavita.desai@school.edu",  "+91 98765 43212", TeacherStatus.PENDING, "8 A"),
        TeacherData(2, "Mr. Rajiv Mehta",   "Social Studies","rajiv.mehta@school.edu",   "+91 98765 43213", TeacherStatus.PENDING, "9 B"),
        TeacherData(3, "Dr. Sunita Rao",    "Mathematics",   "sunita.rao@school.edu",    "+91 98765 43210", TeacherStatus.APPROVED, "10 A"),
        TeacherData(4, "Mr. Anil Kumar",    "Science",       "anil.kumar@school.edu",    "+91 98765 43211", TeacherStatus.APPROVED, "7 C")
    )

    fun nextId(): Int = (teachers.maxOfOrNull { it.id } ?: 0) + 1

    fun addTeacher(name: String, subject: String, email: String, phone: String, assignedClass: String): TeacherData {
        val teacher = TeacherData(
            id            = nextId(),
            name          = name,
            subject       = subject,
            email         = email,
            phone         = phone,
            status        = TeacherStatus.PENDING,
            assignedClass = assignedClass
        )
        teachers.add(teacher)
        return teacher
    }
}
