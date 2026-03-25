import os
import re

new_ip = "192.168.46.109"
target_dir = r"c:\Users\mdpra\VidhyaRakshak\app\src\main\java\com\simats\vidhyarakshak"

for root, dirs, files in os.walk(target_dir):
    for file in files:
        if file.endswith(".kt"):
            path = os.path.join(root, file)
            with open(path, 'r', encoding='utf-8') as f:
                content = f.read()
            
            # Replace any http://<ip>:5000 with the new IP
            new_content = re.sub(r'http://[0-9]+\.[0-9]+\.[0-9]+\.[0-9]+:5000', f'http://{new_ip}:5000', content)
            
            if new_content != content:
                print(f"Updating {path}")
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(new_content)
