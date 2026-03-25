import re

with open('website/teacher_profile.html', 'r', encoding='utf-8') as f:
    html = f.read()

new_main = """<main class="main-content">
        <div class="dashboard-header" style="margin-bottom: 24px;">
            <h1 class="dashboard-title">Profile</h1>
            <p style="color: var(--text-muted); font-size: 15px; margin-top: 4px;">Manage your account settings</p>
        </div>

        <div id="alertMsg"></div>

        <div style="max-width: 600px; margin: 0 auto;">
            <!-- Avatar Section -->
            <div class="profile-card" style="text-align: center; margin-bottom: 32px; padding: 32px 24px;">
                <div class="avatar-circle" id="avatarInitial" style="width: 80px; height: 80px; font-size: 32px; border: 2px solid #E2E8F0; margin-bottom: 12px; font-weight: 400; display: inline-flex; align-items: center; justify-content: center;">T</div>
                <h2 style="font-size: 20px; color: #1E293B; margin-bottom: 4px; font-weight: 600;" id="sideName">Teacher</h2>
                <div style="font-size: 14px; color: #3B82F6; font-weight: 600;">
                    <span id="roleText">Class Teacher</span> — <span id="sideClass">-</span>
                </div>
            </div>

            <!-- Section: ACCOUNT -->
            <div style="margin-bottom: 24px;">
                <div style="font-size: 12px; font-weight: 700; color: #94A3B8; letter-spacing: 0.05em; text-transform: uppercase; margin-bottom: 8px; margin-left: 12px;">Account</div>
                <div class="profile-card" style="padding: 0; overflow: hidden;">
                    
                    <div style="display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; border-bottom: 1px solid #F1F5F9; cursor: pointer; transition: background 0.2s;" onmouseenter="this.style.backgroundColor='#F8FAFC'" onmouseleave="this.style.backgroundColor='transparent'" onclick="toggleEditForm()">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748B" stroke-width="2.5"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path></svg>
                            <span style="font-size: 15px; color: #1E293B; font-weight: 500;">Edit Profile</span>
                        </div>
                        <svg width="16" height="16" viewBox="0 0 24 24" id="editChevron" fill="none" stroke="#CBD5E1" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </div>

                    <div id="editFormContainer" style="display: none; padding: 24px; background: #F8FAFC; border-bottom: 1px solid #F1F5F9;">
                        <form id="profileForm" onsubmit="handleProfileUpdate(event)">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">Full Name</label>
                                    <div class="input-wrapper" style="background: white; height: 42px;">
                                        <input type="text" id="name" class="form-input" required>
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Email Address (Locked 🔒)</label>
                                    <div class="input-wrapper" style="background: #e2e8f0; height: 42px; border-color:transparent;">
                                        <input type="email" id="email" class="form-input" disabled style="color: #64748B;">
                                    </div>
                                </div>
                            </div>
                            <div class="form-grid" style="margin-top: 16px;">
                                <div class="form-group">
                                    <label class="form-label">Phone Number</label>
                                    <div class="input-wrapper" style="background: white; height: 42px;">
                                        <input type="tel" id="phone" class="form-input">
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Gender</label>
                                    <div class="input-wrapper" style="background: white; height: 42px; padding: 0;">
                                        <select id="gender" class="form-select" style="height: 100%; border:none; background:transparent;">
                                            <option value="Male">Male</option>
                                            <option value="Female">Female</option>
                                        </select>
                                    </div>
                                </div>
                            </div>
                            <div class="form-grid" style="margin-top: 16px;">
                                <div class="form-group">
                                    <label class="form-label">Teacher ID (Locked 🔒)</label>
                                    <div class="input-wrapper" style="background: #e2e8f0; height: 42px; border-color:transparent;">
                                        <input type="text" id="teacherId" class="form-input" disabled style="color: #64748B;">
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label class="form-label">School Code (Locked 🔒)</label>
                                    <div class="input-wrapper" style="background: #e2e8f0; height: 42px; border-color:transparent;">
                                        <input type="text" id="schoolCode" class="form-input" disabled style="color: #64748B;">
                                    </div>
                                </div>
                            </div>
                            <div class="form-grid" style="margin-top: 16px;">
                                <div class="form-group">
                                    <label class="form-label">Assigned Class (Locked 🔒)</label>
                                    <div class="input-wrapper" style="background: #e2e8f0; height: 42px; border-color:transparent;">
                                        <input type="text" id="assignedClass" class="form-input" disabled style="color: #64748B;">
                                    </div>
                                </div>
                            </div>
                            <div style="display:flex; justify-content:flex-end; margin-top:24px;">
                                <button type="submit" class="btn btn-primary" id="submitBtn" style="width:auto; padding:0 32px; height: 40px; border-radius: 6px; font-size:14px;">Save Changes</button>
                            </div>
                        </form>
                    </div>

                    <a href="forgot_password.html" style="display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; text-decoration: none; cursor: pointer; transition: background 0.2s;" onmouseenter="this.style.backgroundColor='#F8FAFC'" onmouseleave="this.style.backgroundColor='transparent'">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748B" stroke-width="2.5"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect><path d="M7 11V7a5 5 0 0 1 10 0v4"></path></svg>
                            <span style="font-size: 15px; color: #1E293B; font-weight: 500;">Change Password</span>
                        </div>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </a>
                </div>
            </div>

            <!-- Section: CLASSROOM -->
            <div style="margin-bottom: 24px;">
                <div style="font-size: 12px; font-weight: 700; color: #94A3B8; letter-spacing: 0.05em; text-transform: uppercase; margin-bottom: 8px; margin-left: 12px;">Classroom</div>
                <div class="profile-card" style="padding: 0; overflow: hidden;">
                    <a href="teacher_attendance.html" style="display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; text-decoration: none; border-bottom: 1px solid #F1F5F9; cursor: pointer; transition: background 0.2s;" onmouseenter="this.style.backgroundColor='#F8FAFC'" onmouseleave="this.style.backgroundColor='transparent'">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748B" stroke-width="2.5"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect><line x1="16" y1="2" x2="16" y2="6"></line><line x1="8" y1="2" x2="8" y2="6"></line><line x1="3" y1="10" x2="21" y2="10"></line></svg>
                            <span style="font-size: 15px; color: #1E293B; font-weight: 500;">Mark Attendance</span>
                        </div>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </a>
                    
                    <a href="teacher_students.html" style="display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; text-decoration: none; cursor: pointer; transition: background 0.2s;" onmouseenter="this.style.backgroundColor='#F8FAFC'" onmouseleave="this.style.backgroundColor='transparent'">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748B" stroke-width="2.5"><path d="M17 21v-2a4 4 0 0 0-4-4H5c-2.2 0-4 1.8-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>
                            <span style="font-size: 15px; color: #1E293B; font-weight: 500;">Manage Students</span>
                        </div>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </a>
                </div>
            </div>

            <!-- Section: INFORMATION -->
            <div style="margin-bottom: 24px;">
                <div style="font-size: 12px; font-weight: 700; color: #94A3B8; letter-spacing: 0.05em; text-transform: uppercase; margin-bottom: 8px; margin-left: 12px;">Information</div>
                <div class="profile-card" style="padding: 0; overflow: hidden;">
                    <div style="display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; border-bottom: 1px solid #F1F5F9; cursor: pointer; transition: background 0.2s;" onmouseenter="this.style.backgroundColor='#F8FAFC'" onmouseleave="this.style.backgroundColor='transparent'">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748B" stroke-width="2.5"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path></svg>
                            <span style="font-size: 15px; color: #1E293B; font-weight: 500;">Privacy Policy</span>
                        </div>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </div>
                    
                    <div style="display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; cursor: pointer; transition: background 0.2s;" onmouseenter="this.style.backgroundColor='#F8FAFC'" onmouseleave="this.style.backgroundColor='transparent'">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748B" stroke-width="2.5"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>
                            <span style="font-size: 15px; color: #1E293B; font-weight: 500;">About App</span>
                        </div>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#CBD5E1" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </div>
                </div>
            </div>

            <!-- Section: ACCOUNT ACTIONS -->
            <div style="margin-bottom: 32px;">
                <div style="font-size: 12px; font-weight: 700; color: #94A3B8; letter-spacing: 0.05em; text-transform: uppercase; margin-bottom: 8px; margin-left: 12px;">Account Actions</div>
                <div class="profile-card" style="padding: 0; overflow: hidden; border-color: #FECACA;">
                    <button onclick="clearSession()" style="width: 100%; border: none; outline: none; display: flex; align-items: center; justify-content: space-between; padding: 16px 20px; cursor: pointer; transition: background 0.2s; background: white;" onmouseenter="this.style.backgroundColor='#FEF2F2'" onmouseleave="this.style.backgroundColor='white'">
                        <div style="display: flex; align-items: center; gap: 16px;">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#EF4444" stroke-width="2.5"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>
                            <span style="font-size: 15px; color: #EF4444; font-weight: 500;">Logout</span>
                        </div>
                    </button>
                </div>
            </div>
        </div>
    </main>"""

script_patch = """
        function toggleEditForm() {
            const container = document.getElementById('editFormContainer');
            const chevron = document.getElementById('editChevron');
            if (container.style.display === 'none') {
                container.style.display = 'block';
                chevron.innerHTML = '<polyline points="18 15 12 9 6 15"></polyline>';
            } else {
                container.style.display = 'none';
                chevron.innerHTML = '<polyline points="9 18 15 12 9 6"></polyline>';
            }
        }
"""

html = re.sub(r'<main class="main-content">.*?</main>', new_main, html, flags=re.DOTALL)
html = html.replace('</script>\n</body>', script_patch + '\n    </script>\n</body>')

with open('website/teacher_profile.html', 'w', encoding='utf-8') as f:
    f.write(html)
