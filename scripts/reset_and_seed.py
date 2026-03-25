import os
import sys

# Add backend directory to path to import app and models
sys.path.append(os.path.abspath(os.path.join(os.path.dirname(__file__), '..', 'backend')))

from app import app, db, User, Teacher, Student, AdminProfile, TeacherProfile, CounselingRecord, AttendanceLog, OTP, Alert

def reset_and_seed():
    with app.app_context():
        print("Clearing database...")
        db.session.query(OTP).delete()
        db.session.query(Alert).delete()
        db.session.query(AttendanceLog).delete()
        db.session.query(CounselingRecord).delete()
        db.session.query(TeacherProfile).delete()
        db.session.query(AdminProfile).delete()
        db.session.query(Student).delete()
        db.session.query(Teacher).delete()
        db.session.query(User).delete()
        
        print("Seeding primary Admin account...")
        admin_email = "vidhyarakshaka@gmail.com"
        admin_pass = "admin"
        school_code = "32"
        
        master_admin = User(
            full_name="VidyaRakshak Master Admin",
            email=admin_email,
            password=admin_pass,
            role="Admin",
            school_code=school_code
        )
        db.session.add(master_admin)
        
        master_admin_profile = AdminProfile(
            name="VidyaRakshak Master Admin",
            email=admin_email,
            phone="",
            school="HQ",
            state=""
        )
        db.session.add(master_admin_profile)
        
        db.session.commit()
        print(f"Success! Admin created with email: {admin_email}, school_code: {school_code}")

if __name__ == "__main__":
    reset_and_seed()
