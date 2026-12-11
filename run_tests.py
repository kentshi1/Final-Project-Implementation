#!/usr/bin/env python3
"""Run the initial Undertale Assembly tests against the MARS-LE implementation."""

from __future__ import annotations

import csv
import os
import subprocess
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parent
MANIFEST = ROOT / "initial_tests" / "test_manifest.csv"
RUNNER_DIR = ROOT / "build" / "runner"


def run_case(row: dict[str, str]) -> tuple[bool, str]:
    input_path = ROOT / "initial_tests" / row["input_file"]
    expected_path = ROOT / "initial_tests" / row["expected_file"]
    classpath = os.pathsep.join((str(RUNNER_DIR), str(ROOT / "Mars.jar")))
    result = subprocess.run(
        ["java", "-cp", classpath, "UndertaleRun", str(input_path)],
        cwd=ROOT,
        capture_output=True,
        text=True,
    )
    actual = result.stdout
    expected = expected_path.read_text(encoding="utf-8")

    if row["comparison"] == "exact":
        passed = result.returncode == 0 and actual == expected
        detail = "exact output match"
    else:
        # MARS-LE supplies more specific parser wording for these two errors.
        accepted_phrases = {
            "Invalid register": ["Invalid register", "operand is of incorrect type"],
            "Undefined label": ["Undefined label", "not found in symbol table"],
        }
        phrases = accepted_phrases.get(expected.strip(), [expected.strip()])
        passed = result.returncode != 0 and any(phrase in actual for phrase in phrases)
        detail = "expected error detected"

    if passed:
        return True, detail
    return False, "actual output: " + repr(actual)


def main() -> int:
    if not (RUNNER_DIR / "UndertaleRun.class").exists():
        print("Missing build/runner/UndertaleRun.class.")
        print("Run build_undertale.bat, build_undertale.sh, or the IntelliJ build configuration first.")
        return 2

    passed = 0
    failed = 0
    with MANIFEST.open(newline="", encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            ok, detail = run_case(row)
            if ok:
                passed += 1
                print(f"PASS {row['id']} {row['input_file']} — {detail}")
            else:
                failed += 1
                print(f"FAIL {row['id']} {row['input_file']} — {detail}")

    print(f"SUMMARY: {passed} passed, {failed} failed, {passed + failed} total")
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
