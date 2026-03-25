import os
import re

dir_path = 'website'
html_files = [f for f in os.listdir(dir_path) if f.endswith('.html')]

# The target block looks something like:
# <div class="sidebar-header">
#     <div class="sidebar-brand-title">
#         VidyaRakshak
#     </div>
#     <div class="sidebar-brand-subtitle">Teacher Portal</div>
# </div>

pattern = re.compile(
    r'<div class="sidebar-header">\s*<div class="sidebar-brand-title">\s*VidyaRakshak\s*</div>\s*<div class="sidebar-brand-subtitle">(.*?)</div>\s*</div>',
    re.DOTALL | re.IGNORECASE
)

for f_name in html_files:
    path = os.path.join(dir_path, f_name)
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()

    def replacer(match):
        subtitle = match.group(1).strip()
        return f"""<div class="sidebar-header" style="display: flex; align-items: center; gap: 12px; padding: 24px; border-bottom: 1px solid rgba(255,255,255,0.05); margin-bottom: 12px;">
            <img src="assets/logo.png" alt="Logo" style="width: 40px; height: 40px; object-fit: contain; border-radius: 8px;">
            <div>
                <div class="sidebar-brand-title" style="margin-bottom: 2px;">VidyaRakshak</div>
                <div class="sidebar-brand-subtitle" style="margin: 0; font-size: 11px; letter-spacing: 0.5px;">{subtitle}</div>
            </div>
        </div>"""

    new_content, count = pattern.subn(replacer, content)
    
    if count > 0:
        with open(path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f'Updated {f_name}')
