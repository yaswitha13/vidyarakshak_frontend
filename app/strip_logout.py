import os
import re

app_dir = r"c:\Users\mdpra\VidhyaRakshak\app\src\main"

xml_files = [
    "activity_teacher_dashboard.xml",
    "activity_teacher_all_students.xml",
    "activity_teacher_mark_attendance.xml",
    "activity_teacher_ai_risk.xml",
    "activity_teacher_alerts.xml",
    "activity_teacher_counselling.xml",
    "activity_teacher_add_student.xml",
    "activity_teacher_enter_marks.xml",
    "activity_teacher_student_info.xml"
]

kt_files = [
    "TeacherDashboardActivity.kt",
    "TeacherAllStudentsActivity.kt",
    "TeacherMarkAttendanceActivity.kt",
    "TeacherAIRiskActivity.kt",
    "TeacherAlertsActivity.kt",
    "TeacherCounsellingActivity.kt",
    "TeacherAddStudentActivity.kt",
    "TeacherEnterMarksActivity.kt",
    "TeacherStudentInfoActivity.kt"
]

xml_pattern = r'\s*<ImageView\s*android:id="@+id/iv_logout"[\s\S]*?/>'
kt_pattern1 = r'\s*findViewById<ImageView>\(R\.id\.iv_logout\)\.setOnClickListener\s*\{\s*LogoutHelper\.showLogoutConfirmation\(this\)\s*\}'
kt_pattern2 = r'\s*findViewById<ImageView>\(R\.id\.iv_logout\)\.setOnClickListener\s*\{\s*\}'
kt_pattern3 = r'\s*val\s+logoutIcon:\s*ImageView\s*=\s*findViewById\(R\.id\.iv_logout\)\s*logoutIcon\.setOnClickListener\s*\{\s*LogoutHelper\.showLogoutConfirmation\(this\)\s*\}'
# For cases like:
# findViewById<ImageView>(R.id.iv_logout).setOnClickListener {
#    ...
# }
kt_pattern4 = r'\s*findViewById<ImageView>\(R\.id\.iv_logout\)\.setOnClickListener\s*\{[^}]*\}'

for file in xml_files:
    path = os.path.join(app_dir, "res", "layout", file)
    if os.path.exists(path):
        with open(path, "r", encoding='utf-8') as f:
            content = f.read()
        
        # Remove the iv_logout xml block
        new_content = re.sub(xml_pattern, '', content)
        
        with open(path, "w", encoding='utf-8') as f:
            f.write(new_content)
        print(f"Removed iv_logout from {file}")

for file in kt_files:
    path = os.path.join(app_dir, "java", "com", "simats", "vidhyarakshak", file)
    if os.path.exists(path):
        with open(path, "r", encoding='utf-8') as f:
            content = f.read()
            
        # Remove the listeners
        new_content = re.sub(kt_pattern1, '', content)
        new_content = re.sub(kt_pattern2, '', new_content)
        new_content = re.sub(kt_pattern4, '', new_content)
        
        with open(path, "w", encoding='utf-8') as f:
            f.write(new_content)
        print(f"Removed iv_logout listener from {file}")
