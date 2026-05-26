import urllib.request
import re

url = 'https://wiki.biligame.com/yysls/'
req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
html = urllib.request.urlopen(req, timeout=30).read().decode('utf-8', errors='ignore')

# Extract all internal links
links = re.findall(r'href="(/yysls/[^"]+)"', html)
seen = set()
for l in links:
    decoded = urllib.parse.unquote(l)
    if decoded not in seen:
        seen.add(decoded)

print("=== BWIKI 燕云十六声 内部链接 ===")
for l in sorted(seen):
    print(l)
