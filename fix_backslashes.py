import os

website_dir = r'c:\Users\mdpra\VidhyaRakshak\website'
html_files = [os.path.join(website_dir, f) for f in os.listdir(website_dir) if f.endswith('.html')]

for filepath in html_files:
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    new_content = content
    # Fix the mistakes from previous script
    new_content = new_content.replace('onclick=\\"', 'onclick="')
    new_content = new_content.replace('\\"\'', '"')
    new_content = new_content.replace('\\"', '"')
    
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Fixed {os.path.basename(filepath)}")

print("Done")
