#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

rm -rf build/customlang build/runner
mkdir -p build/customlang build/runner

javac -source 17 -target 17 -encoding UTF-8 -cp Mars.jar -d build/customlang \
  mars/mips/instructions/customlangs/UndertaleAssembly.java
jar cf mars/mips/instructions/customlangs/UndertaleAssembly.jar \
  -C build/customlang .

javac -source 17 -target 17 -encoding UTF-8 -cp Mars.jar -d build/runner UndertaleRun.java
echo "Built UndertaleAssembly.jar and UndertaleRun.class."
