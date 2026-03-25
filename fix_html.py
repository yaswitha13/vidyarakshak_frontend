import re

content = open('c:/Users/mdpra/VidhyaRakshak/website/teacher_attendance.html', 'r', encoding='utf-8').read()

# Replace the title class
content = content.replace('<p style="color: #64748B; font-size: 14px;">Class 8th</p>', '<p id="displayClassName" style="color: #64748B; font-size: 14px;">Loading Class...</p>')

# Replace statTotal to give it an ID
content = content.replace('<div style="font-size: 32px; font-weight: 700; color: #1E293B; margin-bottom: 8px;">1</div>', '<div id="statTotal" style="font-size: 32px; font-weight: 700; color: #1E293B; margin-bottom: 8px;">0</div>')

# Replace the whole Student Entry section down to </main>
START = '<div style="display: flex; align-items: center; gap: 8px; margin-top: 16px; margin-bottom: 8px;">'
END = '</main>'

idx1 = content.find(START)
idx2 = content.find(END, idx1)

if idx1 != -1 and idx2 != -1:
    new_html = '''    <div style="display: flex; align-items: center; gap: 8px; margin-top: 16px; margin-bottom: 8px;">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#4F46E5" stroke-width="2"><path d="M16 21v-2a4 4 0 0 0-4-4H5c-2.2 0-4 1.8-4 4v2"></path><circle cx="8.5" cy="7" r="4"></circle><line x1="20" y1="8" x2="20" y2="14"></line><line x1="23" y1="11" x2="17" y2="11"></line></svg>
        <h2 style="font-size: 18px; color: #1E293B; font-weight: 700; margin: 0;">Student List</h2>
    </div>

    <div id="studentsListContainer" style="display: flex; flex-direction: column; gap: 16px;">
        <p style="text-align:center;color:#64748B;">Loading students...</p>
    </div>

    <button type="button" id="submitBtn" onclick="handleAttendance()" style="width: 100%; padding: 16px; background: #2563EB; color: white; border: none; border-radius: 12px; font-size: 16px; font-weight: 600; cursor: pointer; transition: background 0.2s; margin-top: 16px;">
        Save Attendance
    </button>
</div>
</main>
'''
    content = content[:idx1] + new_html + content[idx2 + len(END):]

# Replace JS
content = re.sub(r'<script>\n.*?</script>', '''<script>
        let globalSchoolCode = '';
        let globalClassName = '';
        let studentsList = [];

        document.addEventListener('DOMContentLoaded', async () => { 
            requireAuth('Teacher');
            await loadStudents();
        });

        async function loadStudents() {
            try {
                const session = getSession();
                const profileRes = await apiRequest('/get-teacher-profile?email=' + encodeURIComponent(session.email), 'GET');
                if (!profileRes || !profileRes.school_code) throw new Error('Could not identify teacher school context.');
                
                globalSchoolCode = profileRes.school_code;
                globalClassName = profileRes.assigned_class;
                document.getElementById('displayClassName').innerText = "Class " + globalClassName;

                const studentsUrl = '/get-students?school_code=' + globalSchoolCode + '&class_name=' + encodeURIComponent(globalClassName);
                studentsList = await apiRequest(studentsUrl, 'GET');
                
                renderStudentList();
            } catch (err) {
                showAlert('alertMsg', 'Error loading students: ' + err.message, 'error');
            }
        }

        function toggleStatus(rollNo, status) {
            const btnP = document.getElementById(`btnPresent_${rollNo}`);
            const btnA = document.getElementById(`btnAbsent_${rollNo}`);
            const statusVal = document.getElementById(`statusVal_${rollNo}`);
            const reasonDiv = document.getElementById(`reasonDiv_${rollNo}`);
            
            statusVal.value = status;
            
            if (status === 'Present') {
                btnP.style.backgroundColor = 'var(--secondary)';
                btnP.style.color = 'white';
                btnP.style.borderColor = 'var(--secondary)';
                btnA.style.backgroundColor = 'transparent';
                btnA.style.color = 'var(--danger)';
                btnA.style.borderColor = 'var(--danger)';
                reasonDiv.style.display = 'none';
            } else {
                btnA.style.backgroundColor = 'var(--danger)';
                btnA.style.color = 'white';
                btnP.style.backgroundColor = 'transparent';
                btnP.style.color = 'var(--text-main)';
                btnP.style.borderColor = 'var(--border)';
                reasonDiv.style.display = 'block';
            }
        }

        function renderStudentList() {
            const container = document.getElementById('studentsListContainer');
            container.innerHTML = '';
            
            document.getElementById('statTotal').innerText = studentsList.length;
            document.getElementById('attendanceDate').value = new Date().toISOString().split('T')[0];
            
            if(studentsList.length === 0) {
                container.innerHTML = '<p style="text-align:center;color:#64748B;">No students found for this class.</p>';
                document.getElementById('submitBtn').style.display = 'none';
                return;
            }
            
            studentsList.forEach(student => {
                const cardHtml = `
                    <div style="background: white; border-radius: 12px; padding: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.02); border: 1px solid #E2E8F0;">
                        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px;">
                            <div>
                                <div style="font-size: 16px; font-weight: 700; color: #111827;">${student.name}</div>
                                <div style="color: #6B7280; font-size: 13px;">Roll No: ${student.roll_no}</div>
                            </div>
                            <div style="display: flex; gap: 8px;">
                                <button type="button" id="btnPresent_${student.roll_no}" onclick="toggleStatus('${student.roll_no}', 'Present')" style="padding: 8px 16px; border-radius: 20px; border: 1px solid #D1D5DB; background: white; font-size: 13px; cursor: pointer; transition: all 0.2s;">
                                    Present
                                </button>
                                <button type="button" id="btnAbsent_${student.roll_no}" onclick="toggleStatus('${student.roll_no}', 'Absent')" style="padding: 8px 16px; border-radius: 20px; border: 1px solid #D1D5DB; background: white; font-size: 13px; cursor: pointer; transition: all 0.2s;">
                                    Absent
                                </button>
                                <input type="hidden" id="statusVal_${student.roll_no}" value="Present">
                            </div>
                        </div>
                        <div id="reasonDiv_${student.roll_no}" style="display:none; margin-top: 16px;">
                            <select id="reason_${student.roll_no}" style="width: 100%; padding: 12px; border-radius: 8px; border: 1px solid #E5E7EB;">
                                <option value="" disabled selected>Select reason for absence</option>
                                <option value="Sick">Sick Leave</option>
                                <option value="Family">Family Emergency</option>
                                <option value="Other">Other</option>
                            </select>
                        </div>
                    </div>
                `;
                container.insertAdjacentHTML('beforeend', cardHtml);
                toggleStatus(student.roll_no, 'Present');
            });
        }

        async function handleAttendance() {
            const btn = document.getElementById('submitBtn');
            btn.textContent = 'Saving...';
            btn.disabled = true;

            const date = document.getElementById('attendanceDate').value;
            const records = [];

            studentsList.forEach(student => {
                const status = document.getElementById(`statusVal_${student.roll_no}`).value;
                const reasonSelect = document.getElementById(`reason_${student.roll_no}`);
                const reason = status === 'Absent' ? (reasonSelect.value || '') : '';
                records.push({
                    roll_no: student.roll_no,
                    status: status.toUpperCase(),
                    reason: reason,
                    class_name: globalClassName
                });
            });

            try {
                const reqBody = {
                    school_code: globalSchoolCode,
                    class_name: globalClassName,
                    date: date,
                    records: records
                };

                const response = await apiRequest('/save-attendance', 'POST', reqBody);
                
                if (response.success || response.status === 'Success') {
                    showAlert('alertMsg', 'Attendance saved for ' + records.length + ' students!', 'success');
                    btn.textContent = 'Save Attendance';
                    btn.disabled = false;
                } else {
                    showAlert('alertMsg', response.message || 'Failed to save attendance.', 'error');
                    btn.textContent = 'Save Attendance';
                    btn.disabled = false;
                }
            } catch (error) {
                showAlert('alertMsg', error.message || 'Server error.', 'error');
                btn.textContent = 'Save Attendance';
                btn.disabled = false;
            }
        }
</script>''', content, flags=re.DOTALL)

open('c:/Users/mdpra/VidhyaRakshak/website/teacher_attendance.html', 'w', encoding='utf-8').write(content)
print('Done!')
