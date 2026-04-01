package com.simats.vidhyarakshak

data class CounselingRecord(
    val id: String = java.util.UUID.randomUUID().toString(),
    val studentRollNo: String,
    val studentName: String,
    val className: String,
    val counselorName: String,
    val sessionDate: String,
    val counselingType: String,
    val dropoutReason: String = "",
    val studentMood: String = "",
    val progressStatus: String = "",
    val behaviorObservation: String = "",
    val parentInvolvement: String = "",
    val notes: String = "",
    val actionPlan: String = "",
    val followupDate: String = "",
    val counselingStatus: String = "Upcoming"
)

object CounselingRepository {
    val records = mutableListOf<CounselingRecord>()

    fun getAllRecords() = records

    fun syncRecords(backendRecords: List<CounselingRecord>) {
        records.clear()
        records.addAll(backendRecords)
    }

    fun addRecord(record: CounselingRecord) {
        records.add(0, record)
    }
}
