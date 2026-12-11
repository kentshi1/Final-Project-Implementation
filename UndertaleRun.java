import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;

import mars.ErrorList;
import mars.ErrorMessage;
import mars.Globals;
import mars.MIPSprogram;
import mars.ProcessingException;
import mars.assembler.SymbolTable;
import mars.mips.hardware.Memory;
import mars.mips.hardware.RegisterFile;
import mars.mips.instructions.CustomAssembly;
import mars.mips.instructions.LanguageLoader;

/**
 * Headless runner used by the Part 2 automated tests.
 *
 * It enables Undertale Assembly, assembles one source file, runs it, and
 * writes the program output or an MARS error report to standard output.
 */
public class UndertaleRun {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -cp .:Mars.jar UndertaleRun <program.asm>");
            System.exit(2);
        }

        File sourceFile = new File(args[0]);
        if (!sourceFile.isFile()) {
            System.err.println("Input file not found: " + sourceFile.getPath());
            System.exit(2);
        }

        PrintStream originalOut = System.out;
        ByteArrayOutputStream programOutput = new ByteArrayOutputStream();
        PrintStream capturedOut = new PrintStream(programOutput);
        int exitCode = 0;
        String errorReport = null;

        try {
            System.setOut(capturedOut);
            Globals.initialize(false);
            enableUndertaleAssembly();
            Globals.instructionSet.populate();

            Memory.getInstance().clear();
            RegisterFile.resetRegisters();

            MIPSprogram program = new MIPSprogram();
            Globals.program = program;
            ArrayList<String> files = new ArrayList<String>();
            files.add(sourceFile.getPath());
            ArrayList programs = program.prepareFilesForAssembly(files, sourceFile.getPath(), null);
            ErrorList warnings = program.assemble(programs, true, false);

            if (warnings != null && warnings.errorsOccurred()) {
                exitCode = 1;
                errorReport = warnings.generateErrorReport();
            } else {
                int start = program.getLocalSymbolTable().getAddressLocalOrGlobal("main");
                if (start == SymbolTable.NOT_FOUND) {
                    start = Memory.textBaseAddress;
                }
                RegisterFile.initializeProgramCounter(start);
                program.simulate(100000);
            }
        } catch (ProcessingException e) {
            exitCode = 1;
            if (e.errors() != null) {
                errorReport = e.errors().generateErrorReport();
            } else {
                errorReport = "Program terminated normally.";
            }
        } catch (Exception e) {
            exitCode = 1;
            errorReport = e.toString();
        } finally {
            capturedOut.flush();
            System.setOut(originalOut);
        }

        originalOut.print(programOutput.toString());
        if (errorReport != null && !errorReport.isEmpty() && !"Program terminated normally.".equals(errorReport)) {
            originalOut.print(errorReport);
        }
        originalOut.flush();
        System.exit(exitCode);
    }

    private static void enableUndertaleAssembly() {
        for (CustomAssembly assembly : LanguageLoader.assemblyList) {
            assembly.enabled = "Undertale Assembly".equals(assembly.getName());
        }
    }
}
