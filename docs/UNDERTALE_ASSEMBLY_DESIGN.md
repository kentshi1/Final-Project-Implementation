# Undertale Assembly Design Summary

## Purpose

Undertale Assembly is a small 32-bit assembly language for the CS 240 final project. It keeps familiar MIPS register names and fixed-width instruction encoding while using Undertale-inspired names for arithmetic, branching, item use, and output.

## Machine model

- 32 general-purpose 32-bit registers using MIPS names
- `$zero` is always zero
- Program counter starts at `0x00400000`
- Data segment starts at `0x10010000`
- Instructions are 32 bits and advance by four bytes
- Integer arithmetic uses two's-complement values and wraps modulo 2^32
- Memory is byte-addressable
- Words must be aligned to four-byte addresses
- Word byte order is big-endian
- Branches use signed PC-relative word offsets
- Jumps use a 26-bit word address

## Instruction formats

### R format

```text
opcode | rs | rt | rd | shamt | funct
  6       5    5    5      5       6
```

Used by `exp`, `hurt`, `lv`, `and`, `or`, `xor`, `check`, `use`, and `halt`.

### I format

```text
opcode | rs | rt | immediate
  6       5    5      16
```

Used by `item`, `load`, `save`, `spare`, and `talk`.

### J format

```text
opcode | target index
  6          26
```

Used by `goto`. The `text` instruction uses the custom language's label resolution so data labels can be printed correctly in MARS-LE.

## Instruction meanings

| Instruction | Meaning |
|---|---|
| `exp rd, rs, rt` | `rd = rs + rt` |
| `hurt rd, rs, rt` | `rd = rs - rt` |
| `lv rd, rs, rt` | `rd = rs * rt`, low 32 bits |
| `and/or/xor rd, rs, rt` | Bitwise operation |
| `item rt, immediate` | Sign-extend a 16-bit immediate |
| `load rt, offset(rs)` | Load a word from memory |
| `save rt, offset(rs)` | Store a word to memory |
| `spare rs, label` | Branch when `rs == 0` |
| `talk rs, label` | Branch when `rs != 0` |
| `goto label` | Jump to a text label |
| `check rs` | Print a signed integer and newline |
| `use rs` | Print and consume item ID 1–4 |
| `text label` | Print a null-terminated data string |
| `halt` | Stop normally |

## Items

| ID | Item |
|---:|---|
| 1 | Butterscotch Pie |
| 2 | Legendary Hero |
| 3 | Snowman Piece |
| 4 | Monster Candy |

## Directives

The implementation supports `.text`, `.data`, `.word`, and `.asciiz`. Labels can identify either instruction addresses or data addresses.

## Error behavior

The simulator reports invalid registers, undefined labels, unknown item IDs, unaligned memory addresses, unsupported instructions, and missing source files with useful messages and a nonzero result.
