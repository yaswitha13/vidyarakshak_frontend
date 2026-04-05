import os
import re

website_dir = r'c:\Users\mdpra\VidhyaRakshak\website'
html_files = [os.path.join(website_dir, f) for f in os.listdir(website_dir) if f.endswith('.html')]

def clean_file(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    new_content = content
    
    # Fix the mistakes from previous scripts
    # Fix broken innerHTML assignments like = '\";
    new_content = new_content.replace("innerHTML = '\\\";", "innerHTML = '';")
    new_content = new_content.replace('innerHTML = "\\";', "innerHTML = '';")
    new_content = new_content.replace("innerHTML = '';", "innerHTML = '';") # Normalize
    
    # Fix broken getElementById calls like getElementById(\"id')
    new_content = new_content.replace('getElementById(\\"', "getElementById('")
    new_content = new_content.replace('getElementById(\"', "getElementById('")
    
    # Fix broken onclick nesting like onclick=\" ... \"display=\"none''
    new_content = new_content.replace('\\"none\'\'', "'none'\"")
    new_content = new_content.replace('\\"none"', "'none'\"")
    
    # General cleanup of backslashes before quotes in HTML attributes
    new_content = new_content.replace('\\"', '"')
    
    # Restore correct onclick format
    # Replace onclick="...id='...'...display='...'..."
    # If it was onclick="...display='none'..." then it's fine.
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Cleaned {os.path.basename(filepath)}")

for f in html_files:
    clean_file(f)

print("Done")
