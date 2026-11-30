import glob
import xml.etree.ElementTree as ET


def percent(covered, total):
    return f"{100 * covered / total:.1f}".replace(".", ",") + " %"


def module_names():
    paths = glob.glob("modules/*/build/test-results/test/*.xml")
    paths += glob.glob("modules/*/build/reports/jacoco/test/jacocoTestReport.xml")
    return sorted({path.split("/")[1] for path in paths})


print("## Testų rezultatai")
print()
print("| Modulis | Iš viso | Success | Fail | Error | Skip |")
print("|---|---|---|---|---|---|")

totals = {"tests": 0, "success": 0, "failures": 0, "errors": 0, "skipped": 0}

for module in module_names():
    result = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}

    for path in glob.glob(f"modules/{module}/build/test-results/test/*.xml"):
        suite = ET.parse(path).getroot()
        for key in result:
            result[key] += int(suite.get(key, 0))

    result["success"] = result["tests"] - result["failures"] - result["errors"] - result["skipped"]

    for key in totals:
        totals[key] += result[key]

    print(f"| {module} | {result['tests']} | {result['success']} | {result['failures']} | {result['errors']} | {result['skipped']} |")

print(f"| **Iš viso** | **{totals['tests']}** | **{totals['success']}** | **{totals['failures']}** "
      f"| **{totals['errors']}** | **{totals['skipped']}** |")

print()
print("## Kodo padengimas testais")
print()
print("| Modulis | Kodo padengimas |")
print("|---|---|")

total_covered = 0
total_all = 0

for path in sorted(glob.glob("modules/*/build/reports/jacoco/test/jacocoTestReport.xml")):
    module = path.split("/")[1]
    counter = ET.parse(path).getroot().find("counter[@type='INSTRUCTION']")
    covered = int(counter.get("covered"))
    all_instructions = covered + int(counter.get("missed"))

    total_covered += covered
    total_all += all_instructions

    print(f"| {module} | {percent(covered, all_instructions)} |")

print(f"| **Bendras** | **{percent(total_covered, total_all)}** |")
