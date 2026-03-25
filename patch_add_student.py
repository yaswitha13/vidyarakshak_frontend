import re

with open('website/teacher_add_student.html', 'r', encoding='utf-8') as f:
    content = f.read()

form_html = '''            <form id="addStudentForm" onsubmit="handleAddStudent(event)">
                <h3 style="margin-bottom: 16px; color: #1E293B; font-weight: 700;">Student Details</h3>
                <div class="form-grid">
                    <div class="form-group">
                        <label class="form-label">Full Name *</label>
                        <input type="text" id="name" class="form-input" required placeholder="Student Name">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Roll Number *</label>
                        <input type="text" id="rollNumber" class="form-input" required placeholder="Ex: 101">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Class *</label>
                        <input type="text" id="className" class="form-input" required placeholder="Ex: 8">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Date of Birth *</label>
                        <input type="date" id="dob" class="form-input" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Gender *</label>
                        <select id="gender" class="form-select" required style="padding: 0 12px;">
                            <option value="">Select Gender</option>
                            <option value="Male">Male</option>
                            <option value="Female">Female</option>
                        </select>
                    </div>
                </div>

                <hr style="margin: 24px 0; border: none; border-top: 1px solid #E2E8F0;">
                <h3 style="margin-bottom: 16px; color: #1E293B; font-weight: 700;">Parent/Guardian Details</h3>
                
                <div class="form-grid">
                    <div class="form-group">
                        <label class="form-label">Parent/Guardian Name *</label>
                        <input type="text" id="parentName" class="form-input" required placeholder="Enter parent/guardian name">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Parent Phone *</label>
                        <input type="text" id="parentPhone" class="form-input" required placeholder="Enter phone number">
                    </div>
                    <div class="form-group" style="grid-column: span 2;" id="emailContainer">
                        <label class="form-label">Parent Email</label>
                        <input type="email" id="parentEmail" class="form-input" placeholder="Enter email address (optional)">
                    </div>
                </div>

                <hr style="margin: 24px 0; border: none; border-top: 1px solid #E2E8F0;">
                <h3 style="margin-bottom: 16px; color: #1E293B; font-weight: 700;">Family Information</h3>

                <div class="form-group" style="margin-bottom: 20px;">
                    <label class="form-label">Address</label>
                    <textarea id="address" class="form-input" rows="3" style="height:auto; padding: 12px;" placeholder="Enter complete address"></textarea>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label class="form-label">Annual Family Income</label>
                        <input type="text" id="familyIncome" class="form-input" placeholder="e.g., Below ₹50,000/year">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Parents Education Level</label>
                        <input type="text" id="parentsEdu" class="form-input" placeholder="e.g., Primary, Secondary, Graduate">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Number of Siblings</label>
                        <input type="number" id="numSiblings" class="form-input" value="0" min="0">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Home Environment</label>
                        <select id="homeEnv" class="form-select" style="padding: 0 12px;">
                            <option value="">Select Environment</option>
                            <option value="Stable / Supportive">Stable / Supportive</option>
                            <option value="Financial Stress">Financial Stress</option>
                            <option value="Family Conflicts / Single Parent">Family Conflicts / Single Parent</option>
                            <option value="Living with Relatives / Hostels">Living with Relatives / Hostels</option>
                            <option value="Others">Others</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Father's Occupation</label>
                        <input type="text" id="parentsOcc" class="form-input" placeholder="Enter occupation">
                    </div>
                </div>

                <div style="display: flex; gap: 16px; margin-top: 32px; justify-content: flex-end;">
                    <a href="teacher_students.html" class="btn" style="background: white; border: 1px solid #CBD5E1; color: #475569; padding: 0 32px; height: 48px; border-radius: 8px; text-decoration: none; display: flex; align-items: center; justify-content: center;">Cancel</a>
                    <button type="submit" class="btn btn-primary" id="submitBtn" style="padding: 0 32px; height: 48px; border-radius: 8px; width: auto;">Add Student</button>
                </div>
            </form>'''

# Replace form
content = re.sub(r'<form id="addStudentForm" onsubmit="handleAddStudent\(event\)">(.*?)</form>', form_html, content, flags=re.DOTALL)

js_prefill = '''                        document.getElementById('name').value = existingStudent.name || '';
                        document.getElementById('className').value = existingStudent.class_name || '';
                        if (existingStudent.gender) document.getElementById('gender').value = existingStudent.gender;
                        if (existingStudent.dob) document.getElementById('dob').value = existingStudent.dob;
                        
                        document.getElementById('parentName').value = existingStudent.parent_name || '';
                        document.getElementById('parentPhone').value = existingStudent.mobile_number || '';
                        document.getElementById('parentEmail').value = existingStudent.parent_email || '';
                        
                        document.getElementById('address').value = existingStudent.address || '';
                        document.getElementById('familyIncome').value = existingStudent.family_income || '';
                        document.getElementById('parentsEdu').value = existingStudent.parents_edu || '';
                        document.getElementById('numSiblings').value = existingStudent.num_siblings || 0;
                        document.getElementById('parentsOcc').value = existingStudent.parents_occ || '';
                        
                        if (existingStudent.home_env || existingStudent.home_environment) {
                            const envSelect = document.getElementById('homeEnv');
                            let envToSet = existingStudent.home_env || existingStudent.home_environment;
                            let optionExists = Array.from(envSelect.options).some(opt => opt.value === envToSet);
                            if (optionExists) {
                                envSelect.value = envToSet;
                            } else {
                                envSelect.value = 'Others';
                            }
                        }
'''

content = re.sub(r'document\.getElementById\(\'name\'\)\.value = existingStudent\.name \|\| \'\';.*?showAlert\(\'alertMsg\'', js_prefill + "                        showAlert('alertMsg'", content, flags=re.DOTALL)

js_submit = '''        async function handleAddStudent(e) {
            e.preventDefault();
            const btn = document.getElementById('submitBtn');
            btn.textContent = 'Saving...';
            btn.disabled = true;

            try {
                const session = getSession();
                const profileRes = await apiRequest('/get-teacher-profile?email=' + encodeURIComponent(session.email), 'GET');
                if (!profileRes || !profileRes.school_code) throw new Error('Could not identify teacher school context.');

                const reqBody = {
                    name: document.getElementById('name').value,
                    roll_no: document.getElementById('rollNumber').value,
                    class_name: document.getElementById('className').value,
                    dob: document.getElementById('dob').value,
                    gender: document.getElementById('gender').value,
                    parent_name: document.getElementById('parentName').value,
                    mobile_number: document.getElementById('parentPhone').value,
                    parent_email: document.getElementById('parentEmail').value,
                    address: document.getElementById('address').value,
                    family_income: document.getElementById('familyIncome').value,
                    parents_edu: document.getElementById('parentsEdu').value,
                    num_siblings: document.getElementById('numSiblings').value,
                    home_env: document.getElementById('homeEnv').value,
                    parents_occ: document.getElementById('parentsOcc').value,
                    school_code: profileRes.school_code
                };

                const response = await apiRequest('/add-student', 'POST', reqBody);
                
                if (response.success || response.message) {
                    showAlert('alertMsg', 'Student added/updated successfully!', 'success');
                    setTimeout(() => { window.location.href = 'teacher_students.html'; }, 1500);
                }
            } catch (error) {
                showAlert('alertMsg', error.message || 'Server error.', 'error');
                btn.textContent = 'Add Student';
                btn.disabled = false;
            }
        }'''

content = re.sub(r'async function handleAddStudent\(e\).*?\}$', js_submit, content, flags=re.DOTALL|re.MULTILINE)

# Remove toggleOtherEnv logic as it is not strictly in the screenshot for adding fields, it just expects "e.g." text
content = re.sub(r'function toggleOtherEnv\(\) \{.*?\}', '', content, flags=re.DOTALL)

# Expand the .form-card max-width from 600px to maybe 800px so the grid fields breathe nicely
content = content.replace('max-width: 600px;', 'max-width: 900px;')

with open('website/teacher_add_student.html', 'w', encoding='utf-8') as f:
    f.write(content)
print('UI Rewritten')
