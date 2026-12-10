"""Reads the PDF outline of the generated report and writes heading -> page map."""
import json
import re
import sys

PDF = sys.argv[1] if len(sys.argv) > 1 else "docs/FOP_Project_Report_CampusCare.pdf"
OUT = sys.argv[2] if len(sys.argv) > 2 else "tools/toc_pages.json"

data = open(PDF, "rb").read()

objects = {}
for match in re.finditer(rb"(\d+)\s+0\s+obj(.*?)endobj", data, re.S):
    objects[int(match.group(1))] = match.group(2)


def get(obj_num):
    return objects.get(obj_num, b"")


# page order from the root /Pages /Kids array
pages_obj = None
for num, body in objects.items():
    if b"/Type/Pages" in body and b"/Parent" not in body:
        pages_obj = num
        break
if pages_obj is None:
    raise SystemExit("pages tree not found")

kids = re.search(rb"/Kids\s*\[(.*?)\]", get(pages_obj), re.S)
page_order = [int(x) for x in re.findall(rb"(\d+)\s+0\s+R", kids.group(1))]
page_index = {ref: i + 1 for i, ref in enumerate(page_order)}

# outline tree: First/Next chain, depth first
outline_root = None
for num, body in objects.items():
    if b"/Type/Catalog" in body:
        ref = re.search(rb"/Outlines\s+(\d+)\s+0\s+R", body)
        if ref:
            outline_root = int(ref.group(1))
        break
if outline_root is None:
    raise SystemExit("outline not found")

entries = {}


def decode_title(raw):
    raw = raw.strip()
    if raw.startswith(b"<"):
        hex_text = raw[1:-1].decode("ascii", "ignore")
        hex_text = re.sub(r"[^0-9A-Fa-f]", "", hex_text)
        try:
            text = bytes.fromhex(hex_text).decode("utf-16-be", "ignore")
        except ValueError:
            text = ""
        return text.replace("\ufeff", "").strip()
    if raw.startswith(b"("):
        text = raw[1:-1].decode("latin-1", "ignore")
        return text.replace("\\(", "(").replace("\\)", ")").strip()
    return ""


def walk(node_num, depth=0):
    visited = 0
    while node_num and visited < 200:
        body = get(node_num)
        if not body:
            return
        title = re.search(rb"/Title\s*(<[0-9A-Fa-f\s]*>|\(.*?\))\s*/", body, re.S)
        dest = re.search(rb"/Dest\s*\[\s*(\d+)\s+0\s+R", body)
        if title:
            text = decode_title(title.group(1))
            if dest and int(dest.group(1)) in page_index:
                entries[text] = page_index[int(dest.group(1))]
        first = re.search(rb"/First\s+(\d+)\s+0\s+R", body)
        if first:
            walk(int(first.group(1)), depth + 1)
        nxt = re.search(rb"/Next\s+(\d+)\s+0\s+R", body)
        node_num = int(nxt.group(1)) if nxt else None
        visited += 1


first = re.search(rb"/First\s+(\d+)\s+0\s+R", get(outline_root))
if first:
    walk(int(first.group(1)))

json.dump(entries, open(OUT, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
print("headings:", len(entries))
for name, page in entries.items():
    print(page, name)
