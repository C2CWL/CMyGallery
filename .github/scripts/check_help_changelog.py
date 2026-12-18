"""Check the packaged CMyGallery release history, not upstream ReFra metadata."""
from datetime import date
from pathlib import Path
import re

assets = Path("app/src/main/assets/changelog")
gradle = Path("app/build.gradle.kts").read_text(encoding="utf-8")
app_code = int(re.search(r"(?m)^\s*versionCode = (\d+)\s*$", gradle)[1])
app_name = re.search(r'(?m)^\s*versionName = "([^"]+)"\s*$', gradle)[1]
notes = []
for file in assets.glob("*.md"):
    text = file.read_text(encoding="utf-8").strip()
    header = re.fullmatch(r"---\nversion: (\d+(?:\.\d+)+)\ndate: (\d{4}-\d{2}-\d{2})(?:\ntips: [^\n]+)?\n---\n(.+)", text, re.DOTALL)
    assert header, f"{file}: invalid release-note format"
    code = int(file.stem)
    assert 0 < code <= app_code, f"{file}: not a CMyGallery version code"
    assert re.search(r"[\u3400-\u9fff]", header[3]), f"{file}: missing Chinese release notes"
    notes.append((code, header[1], date.fromisoformat(header[2])))

assert notes, "No bundled CMyGallery release notes"
notes.sort()
assert len({item[1] for item in notes}) == len(notes), "Duplicate display version"
assert all(a[2] <= b[2] for a, b in zip(notes, notes[1:])), "Release notes out of date order"
latest = notes[-1]
if latest[0] == app_code:
    assert latest[1] == app_name, "Latest changelog does not match the CMyGallery app version"
print(f"Validated {len(notes)} CMyGallery release notes (latest v{latest[1]}).")
