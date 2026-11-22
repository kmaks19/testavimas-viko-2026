import glob
import xml.etree.ElementTree as ET


def percent(covered, total):
    return f"{100 * covered / total:.1f}".replace(".", ",") + " %"


total_covered = 0
total_all = 0

print("## Kodo padengimas testais")
print()
print("| Modulis | Kodo padengimas |")
print("|---|---|")

for path in sorted(glob.glob("modules/*/build/reports/jacoco/test/jacocoTestReport.xml")):
    module = path.split("/")[1]
    counter = ET.parse(path).getroot().find("counter[@type='INSTRUCTION']")
    covered = int(counter.get("covered"))
    all_instructions = covered + int(counter.get("missed"))

    total_covered += covered
    total_all += all_instructions

    print(f"| {module} | {percent(covered, all_instructions)} |")

print(f"| **Bendras** | **{percent(total_covered, total_all)}** |")
