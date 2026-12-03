import java.io.*;

import conflang.Parser;
import tomler.Tomler;

public class Main {

    static final int MIN_ARGS = 2;

    public static void main(String[] args) {
        if (args.length < MIN_ARGS) {
            System.out.println(
                    "Specify input file name as first argument " +
                            "and the output file name as second argument");
            return;
        }

        String inFile = args[0];
        String outFile = args[1];

        Parser parser = new Parser();
        try (FileInputStream fileInputStream = new FileInputStream(inFile)) {
            parser.fromInputStream(fileInputStream);
        } catch (FileNotFoundException e) {
            System.out.println("Input file not found!");
            return;
        } catch (IOException e) {
            System.out.println("An unexpected exception occurred!");
            e.printStackTrace();
            return;
        }

        Tomler tomler = new Tomler();
        String tomlConfig = tomler.serialize(parser.getRoot());

        try (PrintStream fileOutputStream = new PrintStream(outFile)) {
            fileOutputStream.print(tomlConfig);
        } catch (IOException e) {
            System.out.println("An unexpected exception occurred!");
            e.printStackTrace();
            return;
        }

        System.out.println("Done");
    }
}