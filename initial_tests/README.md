# Initial automated tests

These are Part 1 test fixtures. They specify the input and expected result before the implementation is completed.

## File pairing

Each test has two files:

```text
T01_exp_positive.asm
T01_exp_positive.expected.txt
```

For valid programs, compare the program's output with the expected file exactly. For invalid programs, the implementation may add a source-line number, so the test runner should check that the expected error phrase occurs in the reported error.

## Test categories

- `T01`–`T11`: valid arithmetic, logic, immediate, memory, branch, and item tests.
- `T12`–`T14`: invalid-input tests.

The `test_manifest.csv` file lists every test and the comparison method a future test runner should use.
