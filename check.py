import xml.etree.ElementTree as ET
import re

tree_tr = ET.parse('ZalithLauncher/src/main/res/values-tr/strings.xml')
tree_en = ET.parse('ZalithLauncher/src/main/res/values/strings.xml')

root_tr = tree_tr.getroot()
root_en = tree_en.getroot()

en_map = {e.attrib['name']: (e.text or '', e.attrib) for e in root_en if e.tag == 'string' and 'name' in e.attrib}
tr_map = {e.attrib['name']: (e.text or '', e.attrib) for e in root_tr if e.tag == 'string' and 'name' in e.attrib}

# Check for empty strings
empty_tr = [k for k, (v, _) in tr_map.items() if not v.strip()]
print("Empty strings in TR:", len(empty_tr))
for k in empty_tr:
    print(f"  Empty: {k}")

# Check for strings with potential English text in TR (common English words that shouldn't be in Turkish strings)
english_words = {'the', 'and', 'for', 'with', 'this', 'that', 'these', 'those', 'please', 'failed', 'cannot', 'could', 'unable', 'successfully'}

suspicious_en_in_tr = []
for k, (tr_text, _) in tr_map.items():
    en_text = en_map.get(k, ('', {}))[0]
    words = re.findall(r'\b[a-zA-Z]+\b', tr_text.lower())
    matched_en_words = [w for w in words if w in english_words]
    if len(matched_en_words) >= 2:
        suspicious_en_in_tr.append((k, tr_text, en_text, matched_en_words))

print(f"Suspicious English text in TR ({len(suspicious_en_in_tr)} found):")
for k, tr_t, en_t, words in suspicious_en_in_tr[:30]:
    print(f"  [{k}] TR: {tr_t!r} | EN: {en_t!r} (words: {words})")
