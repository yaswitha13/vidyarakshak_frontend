package com.simats.vidhyarakshak

import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EnterMarksAdapter(
    private val students: List<StudentRecord>
) : RecyclerView.Adapter<EnterMarksAdapter.MarksViewHolder>() {

    private val marksMap = mutableMapOf<String, Int>()

    fun getEnteredMarks(): Map<String, Int> = marksMap

    class MarksViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_student_name)
        val tvRollNo: TextView = view.findViewById(R.id.tv_roll_no)
        val tvGrade: TextView = view.findViewById(R.id.tv_grade)
        val etMarks: EditText = view.findViewById(R.id.et_marks)
        val tvPct: TextView = view.findViewById(R.id.tv_pct)
        val pbMarks: ProgressBar = view.findViewById(R.id.pb_marks)
        var watcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarksViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_enter_marks_student, parent, false)
        return MarksViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarksViewHolder, position: Int) {
        val student = students[position]

        holder.tvName.text = student.name
        holder.tvRollNo.text = "Roll No: ${student.rollNo}"

        // Remove old watcher before resetting to avoid recycling issues
        holder.watcher?.let { holder.etMarks.removeTextChangedListener(it) }
        holder.etMarks.setText("")
        holder.tvPct.text = "0%"
        holder.tvGrade.text = "Grade: -"
        holder.tvGrade.setTextColor(Color.parseColor("#3B82F6"))
        holder.tvGrade.setBackgroundResource(R.drawable.bg_grade_badge)
        holder.pbMarks.progress = 0

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val marks = s?.toString()?.toFloatOrNull()?.coerceIn(0f, 100f) ?: 0f
                val pct = marks.toInt()

                // Save to internal map for retrieval
                marksMap[student.rollNo] = pct

                // Update percentage text
                holder.tvPct.text = "$pct%"

                // Update progress bar value
                holder.pbMarks.progress = pct

                // === Dynamic progress bar color ===
                val context = holder.itemView.context
                holder.pbMarks.progressDrawable = when {
                    pct in 70..100 -> context.getDrawable(R.drawable.progress_marks_green)
                    pct in 40..69  -> context.getDrawable(R.drawable.progress_marks_yellow)
                    else           -> context.getDrawable(R.drawable.progress_marks_red)
                }
                holder.pbMarks.progress = pct // re-apply progress after drawable swap

                // === Grade & badge color ===
                val (grade, hexColor, bgRes) = getGradeInfo(pct)
                holder.tvGrade.text = "Grade: $grade"
                holder.tvGrade.setTextColor(Color.parseColor(hexColor))
                holder.tvGrade.setBackgroundResource(bgRes)
            }
        }
        holder.watcher = watcher
        holder.etMarks.addTextChangedListener(watcher)
    }

    override fun getItemCount(): Int = students.size

    /**
     * Returns Triple(gradeLabel, textHexColor, backgroundDrawableRes)
     * aligned with the 3-band color scheme:
     *  0–39   → Fail   → Red
     *  40–69  → Moderate → Yellow/Amber
     *  70–100 → Good   → Green
     */
    private fun getGradeInfo(pct: Int): Triple<String, String, Int> = when {
        pct >= 90 -> Triple("A+", "#16A34A", R.drawable.bg_grade_badge_green)
        pct >= 80 -> Triple("A",  "#16A34A", R.drawable.bg_grade_badge_green)
        pct >= 70 -> Triple("B",  "#16A34A", R.drawable.bg_grade_badge_green)
        pct >= 60 -> Triple("C",  "#D97706", R.drawable.bg_grade_badge_yellow)
        pct >= 40 -> Triple("D",  "#D97706", R.drawable.bg_grade_badge_yellow)
        pct >  0  -> Triple("F",  "#EF4444", R.drawable.bg_grade_badge_red)
        else      -> Triple("-",  "#3B82F6", R.drawable.bg_grade_badge)
    }
}
