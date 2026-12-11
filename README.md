# Undertale Assembly

CS 240 final project: a small Undertale-themed assembly language implemented as a MARS-LE custom language.

This repository contains only the files needed to inspect, build, test, and run Undertale Assembly.

## Requirements

- Java JDK 17 or newer, including `java`, `javac`, and `jar`
- Python 3 for the automated tests
- Windows, macOS, or Linux

The included `mars/mips/instructions/customlangs/UndertaleAssembly.jar` is the Java 17-compatible build. Keep this JAR in that exact folder. The compatibility details are documented in [`JAVA_COMPATIBILITY_FIX.md`](JAVA_COMPATIBILITY_FIX.md).

## Build

From this repository's root directory:

```bash
# macOS/Linux
chmod +x build_undertale.sh
./build_undertale.sh
```

```text
:: Windows
build_undertale.bat
```

The build creates `build/customlang/` and `build/runner/`, rebuilds the Undertale Assembly JAR, and compiles the headless test runner.

## Run in MARS-LE

1. Run `java -jar Mars.jar` from the repository root.
2. Open **Tools → Language Switcher**.
3. Select **Undertale Assembly**.
4. Open a file from `final_examples/`.
5. Assemble and run it.

## Run from the command line

Build first, then run:

```bash
java -cp "build/runner:Mars.jar" UndertaleRun final_examples/01_ruins_battle.asm
```

On Windows:

```text
java -cp "build\runner;Mars.jar" UndertaleRun final_examples\01_ruins_battle.asm
```

## Run the automated tests

```bash
python3 run_tests.py
```

The repository includes 14 tests. Tests T01–T11 cover normal instruction behavior. Tests T12–T14 cover invalid registers, undefined labels, and unaligned memory. The recorded result is:

```text
SUMMARY: 14 passed, 0 failed, 14 total
```

## Final demonstration programs

### `final_examples/01_ruins_battle.asm`

Input values: starting HP `3`, damage per turn `1`.

Expected output:

```text
Ruins battle begins.
3
2
1
The monster is spared.
```

This program demonstrates text output, immediate values, subtraction, a loop, a nonzero branch, and termination.

### `final_examples/02_inventory_checkpoint.asm`

Input values: `6 × 7` and item ID `1` for Butterscotch Pie.

Expected output:

```text
Inventory checkpoint.
42
You used Butterscotch Pie.
6
Checkpoint complete.
```

This program demonstrates multiplication, memory save/load, item use, addition, text output, and termination.

## Supported instructions

| Instruction | Purpose |
|---|---|
| `exp` | Add two registers |
| `hurt` | Subtract two registers |
| `lv` | Multiply two registers |
| `and`, `or`, `xor` | Bitwise operations |
| `item` | Load a signed immediate |
| `load`, `save` | Read/write aligned words in memory |
| `spare`, `talk` | Branch when a register is zero/nonzero |
| `goto` | Jump to a text label |
| `check` | Print a signed integer |
| `use` | Consume an Undertale item ID |
| `text` | Print a null-terminated data string |
| `halt` | Stop normally |

Supported directives are `.text`, `.data`, `.word`, and `.asciiz`. Registers use standard MIPS names. Words are 32-bit, memory is byte-addressable, and custom word operations use big-endian byte order.

## Repository contents

- `mars/mips/instructions/customlangs/UndertaleAssembly.java` — finished source code
- `mars/mips/instructions/customlangs/UndertaleAssembly.jar` — compiled custom language
- `Mars.jar` — MARS-LE runtime needed to run the language
- `UndertaleRun.java` — headless runner used by the tests
- `build_undertale.sh` and `build_undertale.bat` — build scripts
- `run_tests.py` — automated test runner
- `initial_tests/` — 14 normal and edge-case tests
- `test_results.txt` — test results
- `final_examples/` — two final demonstration programs and their expected/actual outputs
- `docs/UNDERTALE_ASSEMBLY_DESIGN.md` — design and encoding summary
- `MARSlicense.txt` — runtime license information

## Error handling

Invalid registers, undefined labels, unknown item IDs, unaligned memory addresses, unsupported instructions, and missing input files produce useful error messages and a nonzero result.

## Source acknowledgments

This project uses the MARS-LE educational simulator framework by John Edelman, Jun Law, and Dominic Dabish, based on MARS by Pete Sanderson and Ken Vollmar.

- https://johnaedelman.github.io/MARS-LE/
- https://dpetersanderson.github.io/
