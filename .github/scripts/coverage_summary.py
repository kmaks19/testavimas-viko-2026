import glob
import xml.etree.ElementTree as ET

KINDS = ["INSTRUCTION", "LINE", "BRANCH"]
total = {kind: [0, 0] for kind in KINDS}


def percent(missed, covered):
    all_items = missed + covered
    if not all_items:
        return "-"
    return f"{100 * covered / all_items:.1f}".replace(".", ",") + " %"


print("## Kodo padengimas testais (JaCoCo)")
print()
print("| Modulis | Instrukcijų padengimas | Eilučių padengimas | Šakų (if/else) padengimas |")
print("|---|---|---|---|")

for path in sorted(glob.glob("modules/*/build/reports/jacoco/test/jacocoTestReport.xml")):
    module = path.split("/")[1]
    root = ET.parse(path).getroot()
    cells = []

    for kind in KINDS:
        counter = root.find(f"counter[@type='{kind}']")
        missed = int(counter.get("missed")) if counter is not None else 0
        covered = int(counter.get("covered")) if counter is not None else 0
        total[kind][0] += missed
        total[kind][1] += covered
        cells.append(percent(missed, covered))

    print(f"| {module} | " + " | ".join(cells) + " |")

print("| **Iš viso** | " + " | ".join(f"**{percent(*total[kind])}**" for kind in KINDS) + " |")