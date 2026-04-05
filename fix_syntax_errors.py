import os
import re

website_dir = r'c:\Users\mdpra\VidhyaRakshak\website'
html_files = [os.path.join(website_dir, f) for f in os.listdir(website_dir) if f.endswith('.html')]

# 1. Fix innerHTML = '... class='...' ...'
def fix_inner_html(content):
    # This regex matches innerHTML = '... <... class='...' ...> ...'
    # and replaces the inner single quotes with double quotes
    def repl(match):
        start = match.group(1)
        inner = match.group(2)
        end = match.group(3)
        # Replace all single quotes inside 'inner' with double quotes
        fixed_inner = inner.replace("'", '"')
        return f"innerHTML = '{start}{fixed_inner}{end}'"

    return re.sub(r"innerHTML\s*=\s*'([^']*)'([^']*)'([^']*)'", r"innerHTML = '\1\"\2\"\3'", content)

# 2. Fix onclick = 'window.location.href = '...' '
def fix_onclick(content):
    # This regex matches onclick='window.location.href = '...' '
    # and replaces the inner single quotes with escaped double quotes or different quotes
    def repl(match):
        prefix = match.group(1)
        inner_quote = match.group(2)
        page = match.group(3)
        suffix = match.group(4)
        # Using double quotes for the inner part and escaping them if needed (but the outer is single)
        return f"{prefix}=\"window.location.href = '{page}'\"{suffix}"

    return re.sub(r"(onclick)\s*=\s*'window\.location\.href\s*=\s*'([^'\"].*?)''", r"\1=\"window.location.href = '\2'\"", content)

for filepath in html_files:
    if not os.path.isfile(filepath):
        continue
        
    print(f"Processing {os.path.basename(filepath)}...")
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    new_content = content
    
    # Simple direct replacements for the most common errors
    new_content = new_content.replace("'Verifying... <i class='ri-loader-4-line ri-spin'></i>'", "'Verifying... <i class=\"ri-loader-4-line ri-spin\"></i>'")
    new_content = new_content.replace("'Processing... <i class='ri-loader-4-line ri-spin'></i>'", "'Processing... <i class=\"ri-loader-4-line ri-spin\"></i>'")
    new_content = new_content.replace("'Saving... <i class='ri-loader-4-line ri-spin'></i>'", "'Saving... <i class=\"ri-loader-4-line ri-spin\"></i>'")
    new_content = new_content.replace("'Loading... <i class='ri-loader-4-line ri-spin'></i>'", "'Loading... <i class=\"ri-loader-4-line ri-spin\"></i>'")
    
    # Fix the onclick handlers
    new_content = re.sub(r"onclick='window\.location\.href\s*=\s*'([^']*)''", r"onclick=\"window.location.href = '\1'\"", new_content)
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"  Updated {os.path.basename(filepath)}")

print("Done!")
