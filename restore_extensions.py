import os
import re

website_dir = r'c:\Users\mdpra\VidhyaRakshak\website'
html_files = [f for f in os.listdir(website_dir) if f.endswith('.html')]
js_files = [os.path.join('js', f) for f in os.listdir(os.path.join(website_dir, 'js')) if f.endswith('.js')]

all_files = html_files + js_files

# List of known HTML files without the extension
valid_pages = [f[:-5] for f in html_files]

def fix_content(content):
    # Fix window.location.href = '...'
    def repl_js(match):
        quote = match.group(1)
        page = match.group(2)
        if page in valid_pages:
            return f"window.location.href = {quote}{page}.html{quote}"
        return match.group(0)

    content = re.sub(r"window\.location\.href\s*=\s*(['\"])([^'\".#]+)\1", repl_js, content)

    # Fix href='...'
    def repl_href(match):
        prefix = match.group(1)
        quote = match.group(2)
        page = match.group(3)
        if page in valid_pages:
            return f"{prefix}={quote}{page}.html{quote}"
        return match.group(0)

    content = re.sub(r"(href|action)\s*=\s*(['\"])([^'\".#?]+)\2", repl_href, content)
    
    return content

for filename in all_files:
    filepath = os.path.join(website_dir, filename)
    if not os.path.isfile(filepath):
        continue
        
    print(f"Processing {filename}...")
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    new_content = fix_content(content)
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"  Updated {filename}")

print("Done!")
