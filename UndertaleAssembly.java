package mars.mips.instructions.customlangs;

import mars.*;
import mars.assembler.SymbolTable;
import mars.mips.hardware.*;
import mars.mips.instructions.*;
import mars.util.*;

/**
 * Undertale Assembly custom instruction set for CS 240 Final Project 2.
 *
 * The language keeps MIPS register names and fixed-width encodings, but gives
 * selected instructions an Undertale theme.  It is intentionally implemented
 * as a MARS-LE CustomAssembly so it can be loaded through the Language Switcher.
 */
public class UndertaleAssembly extends CustomAssembly {

    private static final int ADD = 0;
    private static final int SUBTRACT = 1;
    private static final int MULTIPLY = 2;
    private static final int BIT_AND = 3;
    private static final int BIT_OR = 4;
    private static final int BIT_XOR = 5;

    @Override
    public String getName() {
        return "Undertale Assembly";
    }

    @Override
    public String getDescription() {
        return "A 32-bit Undertale-themed assembly language for arithmetic, logic, memory, control flow, and I/O.";
    }

    @Override
    protected void populate() {
        /* The Part 1 specification uses big-endian words. */
        Globals.memory.setByteOrder(Memory.BIG_ENDIAN);

        addArithmetic("exp $t0,$t1,$t2", "EXP: add two registers", "100000", ADD);
        addArithmetic("hurt $t0,$t1,$t2", "HURT: subtract the third register from the second", "100010", SUBTRACT);
        addArithmetic("lv $t0,$t1,$t2", "LV: multiply two registers; keep the low 32 bits", "011000", MULTIPLY);
        addArithmetic("and $t0,$t1,$t2", "Bitwise AND", "100100", BIT_AND);
        addArithmetic("or $t0,$t1,$t2", "Bitwise OR", "100101", BIT_OR);
        addArithmetic("xor $t0,$t1,$t2", "Bitwise XOR", "100110", BIT_XOR);

        instructionList.add(new BasicInstruction(
                "item $t0,-100",
                "ITEM: load a signed 16-bit immediate into a register",
                BasicInstructionFormat.I_FORMAT,
                "001000 00000 fffff ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        RegisterFile.updateRegister(operands[0], signExtend16(operands[1]));
                    }
                }));

        instructionList.add(new BasicInstruction(
                "load $t0,-100($t1)",
                "LOAD: read a 32-bit word from memory",
                BasicInstructionFormat.I_FORMAT,
                "100011 ttttt fffff ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int address = effectiveAddress(statement, operands);
                        try {
                            RegisterFile.updateRegister(operands[0], Globals.memory.getWord(address));
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                    }
                }));

        instructionList.add(new BasicInstruction(
                "save $t0,-100($t1)",
                "SAVE: write a 32-bit word to memory",
                BasicInstructionFormat.I_FORMAT,
                "101011 ttttt fffff ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int address = effectiveAddress(statement, operands);
                        try {
                            Globals.memory.setWord(address, RegisterFile.getValue(operands[0]));
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                    }
                }));

        instructionList.add(new BasicInstruction(
                "spare $t0,label",
                "SPARE: branch when a register is zero",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "000100 fffff 00000 ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        if (RegisterFile.getValue(operands[0]) == 0) {
                            Globals.instructionSet.processBranch(operands[1]);
                        }
                    }
                }));

        instructionList.add(new BasicInstruction(
                "talk $t0,label",
                "TALK: branch when a register is nonzero",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "000101 fffff 00000 ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        if (RegisterFile.getValue(operands[0]) != 0) {
                            Globals.instructionSet.processBranch(operands[1]);
                        }
                    }
                }));

        instructionList.add(new BasicInstruction(
                "goto label",
                "GOTO: jump to a text label",
                BasicInstructionFormat.J_FORMAT,
                "000010 ffffffffffffffffffffffffff",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        Globals.instructionSet.processJump(
                                (RegisterFile.getProgramCounter() & 0xF0000000)
                                        | (operands[0] << 2));
                    }
                }));

        instructionList.add(new BasicInstruction(
                "check $t0",
                "CHECK: print a signed integer followed by a newline",
                BasicInstructionFormat.R_FORMAT,
                "000000 fffff 00000 00000 00000 101000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        SystemIO.printString(Integer.toString(RegisterFile.getValue(operands[0])) + "\n");
                    }
                }));

        instructionList.add(new BasicInstruction(
                "use $t0",
                "USE: consume a valid Undertale item ID",
                BasicInstructionFormat.R_FORMAT,
                "000000 fffff 00000 00000 00000 101001",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int itemId = RegisterFile.getValue(operands[0]);
                        String itemName = itemName(itemId);
                        if (itemName == null) {
                            throw new ProcessingException(statement, "Unknown item ID");
                        }
                        SystemIO.printString("You used " + itemName + ".\n");
                        RegisterFile.updateRegister(operands[0], 0);
                    }
                }));

        /*
         * MARS-LE's J_FORMAT rejects data labels because its normal J-format
         * range check is intended for text-segment labels.  Therefore text
         * uses the same opcode as the specification but an I_BRANCH_FORMAT
         * label reference.  The simulator resolves the original data label
         * directly, so full data addresses remain available at runtime.
         */
        instructionList.add(new BasicInstruction(
                "text label",
                "TEXT: print a null-terminated string at a data label",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "000011 00000 00000 ffffffffffffffff",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        String label = statement.getOriginalTokenList().get(1).getValue();
                        int address = Globals.program.getLocalSymbolTable().getAddressLocalOrGlobal(label);
                        if (address == SymbolTable.NOT_FOUND) {
                            throw new ProcessingException(statement, "Undefined label");
                        }
                        StringBuilder text = new StringBuilder();
                        try {
                            int value;
                            do {
                                value = Globals.memory.getByte(address++);
                                if (value != 0) {
                                    text.append((char) (value & 0xFF));
                                }
                            } while (value != 0);
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                        SystemIO.printString(text.toString());
                    }
                }));

        instructionList.add(new BasicInstruction(
                "halt",
                "HALT: stop execution normally",
                BasicInstructionFormat.R_FORMAT,
                "000000 00000 00000 00000 00000 101010",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        throw new ProcessingException();
                    }
                }));
    }

    private void addArithmetic(String example, String description, String funct, final int operation) {
        instructionList.add(new BasicInstruction(
                example,
                description,
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 " + funct,
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int left = RegisterFile.getValue(operands[1]);
                        int right = RegisterFile.getValue(operands[2]);
                        int result;
                        switch (operation) {
                            case ADD:
                                result = left + right;
                                break;
                            case SUBTRACT:
                                result = left - right;
                                break;
                            case MULTIPLY:
                                result = left * right;
                                break;
                            case BIT_AND:
                                result = left & right;
                                break;
                            case BIT_OR:
                                result = left | right;
                                break;
                            case BIT_XOR:
                                result = left ^ right;
                                break;
                            default:
                                throw new ProcessingException(statement, "Unknown arithmetic operation");
                        }
                        RegisterFile.updateRegister(operands[0], result);
                    }
                }));
    }

    private static int signExtend16(int value) {
        return (short) (value & 0xFFFF);
    }

    private static int effectiveAddress(ProgramStatement statement, int[] operands)
            throws ProcessingException {
        int address = RegisterFile.getValue(operands[2]) + signExtend16(operands[1]);
        if ((address & 3) != 0) {
            throw new ProcessingException(statement, "Unaligned memory address");
        }
        return address;
    }

    private static String itemName(int itemId) {
        switch (itemId) {
            case 1:
                return "Butterscotch Pie";
            case 2:
                return "Legendary Hero";
            case 3:
                return "Snowman Piece";
            case 4:
                return "Monster Candy";
            default:
                return null;
        }
    }
}
