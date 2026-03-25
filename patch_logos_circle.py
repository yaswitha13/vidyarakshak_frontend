import os
import re

dir_path = 'website'
html_files = [f for f in os.listdir(dir_path) if f.endswith('.html')]

# Previous img tag:
# <img src="assets/logo.png" alt="Logo" style="width: 40px; height: 40px; object-fit: contain; border-radius: 8px;">

# New img tag:
# <img src="assets/logo.png" alt="Logo" style="width: 44px; height: 44px; object-fit: cover; border-radius: 50%; background-color: #ffffff; padding: 0;">
# If the image itself has empty transparent or white padding, object-fit cover or scale might help. Let's use scale transform to zoom in slightly and crop the whitespace out.

new_img = '<div style="width: 44px; height: 44px; border-radius: 50%; overflow: hidden; display: flex; align-items: center; justify-content: center; background: white; flex-shrink: 0;"><img src="assets/logo.png" alt="Logo" style="width: 100%; height: 100%; object-fit: cover; transform: scale(1.15);"></div>'

old_img_pattern = re.compile(
    r'<img src="assets/logo\.png" alt="Logo" style="width: \d+px; height: \d+px; object-fit: contain; border-radius: \d+px;">',
    re.IGNORECASE
)

for f_name in html_files:
    path = os.path.join(dir_path, f_name)
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()

    new_content, count = old_img_pattern.subn(new_img, content)
    
    if count > 0:
        with open(path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f'Updated {f_name}')
