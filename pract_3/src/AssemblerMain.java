import argparse.ArgParser;
import assembler.Assembler;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;

public class AssemblerMain {

    static String assemblyFileName;
    static String binaryFileName;

    static Assembler assembler;

    public static void main(String[] args) {
        parseArgs(args);

        if (assemblyFileName == null || binaryFileName == null) {
            System.out.println("An input and output file are required");
            return;
        }

        try {
            runAssembler();
        } catch (Assembler.AssemblerException e) {
            System.out.printf("Assembler exception: %s\n", e.getMessage());
        }

        System.out.println("Assembled program");
    }

    private static void parseArgs(String[] args) {
        ArgParser argParser = new ArgParser();

        argParser.addArg("input", ArgParser.ParseMode.STRING);
        argParser.addArg("output", ArgParser.ParseMode.STRING);

        argParser.parse(args);

        assemblyFileName = argParser.getStringArg("input");
        binaryFileName = argParser.getStringArg("output");
    }

    private static void runAssembler() {
        try (
                FileInputStream fileInputStream =
                        new FileInputStream(assemblyFileName);
                FileOutputStream fileOutputStream =
                        new FileOutputStream(binaryFileName);
                Scanner scanner = new Scanner(fileInputStream)
        ) {
            assembler = new Assembler(fileOutputStream);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                assembler.feedLine(line);
            }
        } catch (IOException e) {
            System.out.printf(
                    "An exception occurred: %s\n",
                    e.getMessage()
            );
        }
    }
}
