import argparse.ArgParser;
import emulator.Emulator;

import java.io.FileInputStream;
import java.io.IOException;

public class EmulatorMain {

    static String programFileName;

    static Emulator machine = new Emulator();

    public static void main(String[] args) {
        parseArgs(args);

        if (programFileName == null) {
            System.out.println("A program input file is required");
            return;
        }

        prepareMachine();
        while (loop()) {
        }

        System.out.printf("Final accumulator: %d\n", machine.getRegA());
    }

    private static void parseArgs(String[] args) {
        ArgParser argParser = new ArgParser();

        argParser.addArg("program", ArgParser.ParseMode.STRING);

        argParser.parse(args);

        programFileName = argParser.getStringArg("program");
    }

    private static void prepareMachine() {
        try (FileInputStream fileInputStream =
                     new FileInputStream(programFileName)) {
            machine.loadMemoryFromStream(fileInputStream);
        } catch (IOException e) {
            System.out.printf(
                    "An exception occurred during loading: %s\n",
                    e.getMessage()
            );
        }
    }

    private static boolean loop() {
        try {
            machine.nextInstruction();
        } catch (Emulator.IllegalInstructionException e) {
            System.out.println("!!! Illegal instruction, exiting");
            return false;
        }

        return true;
    }
}
