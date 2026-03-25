import os
import re

target_dir = r'c:\Users\mdpra\VidhyaRakshak\app\src\main\java\com\simats\vidhyarakshak'

api_config_path = os.path.join(target_dir, 'ApiConfig.kt')
if not os.path.exists(api_config_path):
    with open(api_config_path, 'w', encoding='utf-8') as f:
        f.write('package com.simats.vidhyarakshak\n\nobject ApiConfig {\n    const val BASE_URL = "http://192.168.46.109:5000"\n}\n')

# We want to catch instances with a trailing slash or just the IP itself
ip_pattern_exact = re.compile(r'"http://192\.168\.\d+\.\d+:5000"')
ip_pattern_partial = re.compile(r'"http://192\.168\.\d+\.\d+:5000/')

count = 0
for root, dirs, files in os.walk(target_dir):
    for file in files:
        if file.endswith('.kt') and file != 'ApiConfig.kt':
            path = os.path.join(root, file)
            with open(path, 'r', encoding='utf-8') as f:
                content = f.read()
            
            # Exact match replacing `"http://192.168.x.x:5000"` with `ApiConfig.BASE_URL`
            new_content = ip_pattern_exact.sub('ApiConfig.BASE_URL', content)
            
            # Partial match replacing `"http://192.168.x.x:5000/api..."` with `"${ApiConfig.BASE_URL}/api..."`
            new_content = ip_pattern_partial.sub('"${ApiConfig.BASE_URL}/', new_content)
            
            if new_content != content:
                print(f'Refactored {file}')
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(new_content)
                count += 1

print(f'Refactoring complete. {count} files updated.')
