package assembler;

import machine.MachineInfo;

import java.io.IOException;
import java.io.OutputStream;

public class Assembler {

    public static class AssemblerException extends RuntimeException {
        public AssemblerException() {
            super();
        }

        public AssemblerException(String message) {
            super(message);
        }

        public AssemblerException(String message, Throwable cause) {
            super(message, cause);
        }

        public AssemblerException(Throwable cause) {
            super(cause);
        }
    }

    private final OutputStream outputStream;
    private int position = 0;

    public Assembler(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    private int parseIntLiteral(String literal) {
        if (literal.startsWith("$")) {
            return parseHexadecimalLiteral(literal);
        } else {
            return parseDecimalLiteral(literal);
        }
    }

    private int parseHexadecimalLiteral(String literal) {
        return Integer.parseInt(literal.substring(1), 16);
    }

    private int parseDecimalLiteral(String literal) {
        return Integer.parseInt(literal, 10);
    }

    private void outByte(byte b) {
        try {
            outputStream.write(b);
            position++;
        } catch (IOException e) {
            throw new AssemblerException(e);
        }
    }

    private void outInt(int i) {
        final int INT_SIZE = 4;
        try {
            for (int j = 0; j < INT_SIZE; j++) {
                outputStream.write((i >> (j * 8)) & 0xFF);
                position++;
            }
        } catch (IOException e) {
            throw new AssemblerException(e);
        }
    }


    private void markerSec(String[] tokens) {
        expectNumArgs("#SEC", 1, tokens);

        int newPosition = parseIntLiteral(tokens[1]);
        if (newPosition < position) {
            throw new ArithmeticException(
                    "Sections must be in order and must not overlap"
            );
        }

        while (position < newPosition) {
            outByte((byte) 0);
        }
    }

    private void dataByte(String[] tokens) {
        expectNumArgs(".B", 1, tokens);

        byte b = (byte) parseIntLiteral(tokens[1]);
        outByte(b);
    }

    private void dataInt(String[] tokens) {
        expectNumArgs(".I", 1, tokens);

        int i = parseIntLiteral(tokens[1]);
        outInt(i);
    }

    private void instructionLdaInst(String[] tokens) {
        expectNumArgs("LDA INST", 1, tokens);

        int b = parseIntLiteral(tokens[1]);
        int instruction =
                (b << MachineInfo.INSTRUCTION_CODE_LENGTH) |
                        MachineInfo.LDA_INST_INSTRUCTION;
        outInt(instruction);
    }

    private void instructionLdaMem(String[] tokens) {
        expectNumArgs("LDA", 0, tokens);

        byte instruction = MachineInfo.LDA_MEM_INSTRUCTION;
        outByte(instruction);
    }

    private void instructionLdm(String[] tokens) {
        expectNumArgs("LDM", 1, tokens);

        int b = parseIntLiteral(tokens[1]);
        int instruction =
                (b << MachineInfo.INSTRUCTION_CODE_LENGTH) |
                        MachineInfo.LDM_INSTRUCTION;
        outInt(instruction);
    }

    private void instructionSlm(String[] tokens) {
        expectNumArgs("SLM", 1, tokens);

        int b = parseIntLiteral(tokens[1]);
        int instruction =
                (b << MachineInfo.INSTRUCTION_CODE_LENGTH) |
                        MachineInfo.SLM_INSTRUCTION;
        outInt(instruction);
    }

    private void distinguishLda(String[] tokens) {
        if (tokens.length == 1) {
            instructionLdaMem(tokens);
        } else {
            instructionLdaInst(tokens);
        }
    }

    private void expectNumArgs(String who, int howMuch, String[] tokens) {
        if (tokens.length != (howMuch + 1)) {
            throw new AssemblerException(
                    String.format(
                            "%s expects %d argument, got %d instead",
                            who, howMuch, tokens.length - 1
                    )
            );
        }
    }

    private void throwUnknownSymbol(String what) {
        throw new AssemblerException(
                String.format(
                        "Unknown symbol %s", what.toUpperCase()
                )
        );
    }

    public void feedLine(String line) {
        String trimmedLine = line.trim().toLowerCase();
        if (trimmedLine.isEmpty() || trimmedLine.startsWith(";")) {
            return;
        }

        String[] tokens = trimmedLine.split(" ");

        switch (tokens[0]) {
            case "#sec" -> markerSec(tokens);
            case ".b" -> dataByte(tokens);
            case ".i" -> dataInt(tokens);
            case "lda" -> distinguishLda(tokens);
            case "ldm" -> instructionLdm(tokens);
            case "slm" -> instructionSlm(tokens);

            default -> throwUnknownSymbol(tokens[0]);
        }
    }
}
