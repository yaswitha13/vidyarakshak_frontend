import os
import re

website_dir = r'c:\Users\mdpra\VidhyaRakshak\website'
html_files = [os.path.join(website_dir, f) for f in os.listdir(website_dir) if f.endswith('.html')]

# Improved Fix Script
def fix_file(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    new_content = content
    
    # 1. Fix innerHTML with nested quotes
    # Replace innerHTML = '... <i class='...'></i>' with double quotes for the inner class
    new_content = re.sub(r"innerHTML\s*=\s*'([^']*)'([^']*)'([^']*)'", r"innerHTML = '\1\"\2\"\3'", new_content)

    # 2. Fix onclick handlers with nested quotes
    # Replace onclick='... id='...' ... display='...' '
    # This is a bit complex, let's target the most common ones
    
    # Matches onclick='anything.style.display='none''
    new_content = re.sub(r"onclick='([^']*.style.display\s*=\s*)'([^']*)''", r"onclick=\"\1'\2'\"", new_content)
    
    # Matches onclick='document.getElementById('anything')....'
    new_content = re.sub(r"onclick='(document\.getElementById\()'([^']*)'(\)..*?)'", r"onclick=\"\1'\2'\3\"", new_content)
    
    # 3. Specifically fix the "Loading students..." hang if due to requireAuth
    # The screenshot shows "Showing 0 students" and "Loading students..."
    # This means renderCards was never called.
    # This usually means fetchAllStudents hung or was never called.
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Updated {os.path.basename(filepath)}")

for f in html_files:
    fix_file(f)

print("Done")
