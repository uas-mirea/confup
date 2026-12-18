package emulator;

import machine.MachineInfo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.TreeMap;

public class Emulator {

    public static class MachineException extends RuntimeException {

        public MachineException() {
            super();
        }

        public MachineException(String message) {
            super(message);
        }
    }

    public static class IllegalInstructionException extends MachineException {

        public IllegalInstructionException() {
            super("Illegal instruction");
        }
    }

    private static final int MEMORY_BLOCK_SIZE = 4096;

    private int regPc = 0;
    private int regA = 0;

    private Map<Integer, byte[]> blockMap = new TreeMap<>();

    public Emulator() {
    }

    private byte readByte(int addr) {
        if (addr >= MachineInfo.MAX_MEMORY) {
            throw new MachineException("Address out of range");
        }

        int blockNum = addr / MEMORY_BLOCK_SIZE;
        if (!blockMap.containsKey(blockNum)) {
            return 0;
        }

        return blockMap.get(blockNum)[addr % MEMORY_BLOCK_SIZE];
    }

    private void writeByte(int addr, byte value) {
        if (addr >= MachineInfo.MAX_MEMORY) {
            throw new MachineException("Address out of range");
        }

        int blockNum = addr / MEMORY_BLOCK_SIZE;
        byte[] block;
        if (!blockMap.containsKey(blockNum)) {
            block = new byte[MEMORY_BLOCK_SIZE];
            blockMap.put(blockNum, block);
        } else {
            block = blockMap.get(blockNum);
        }

        block[addr % MEMORY_BLOCK_SIZE] = value;
    }

    private byte readAndAdvancePc() {
        return readByte(regPc++);
    }

    private byte instructionCodeFromByte(byte b) {
        return (byte) (b & 0b111);
    }

    private int getBInt(byte firstByte) {
        final int INT_SIZE = 4;
        byte[] bBytes = {firstByte, 0, 0, 0};
        for (int i = 1; i < INT_SIZE; i++) {
            bBytes[i] = readAndAdvancePc();
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(bBytes);
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        return byteBuffer.getInt() >> MachineInfo.INSTRUCTION_CODE_LENGTH;
    }

    private void instructionLdaInst(byte firstByte) {
        int b = getBInt(firstByte);
        System.out.printf("LDA INST with b=%d\n", b);
        regA = b;
    }

    private void instructionLdaMem(byte firstByte) {
        regA = readByte(regA);
        System.out.printf("LDA MEM to a=%d\n", regA);
    }

    private void instructionLdm(byte firstByte) {
        final int INT_SIZE = 4;
        int b = getBInt(firstByte);
        System.out.printf("LDM with b=%d\n", b);
        for (int i = 0; i < INT_SIZE; i++) {
            byte value = (byte) ((regA >> (i * 8)) & 0xFF);
            writeByte(b + i, value);
        }
    }

    private void instructionSlm(byte firstByte) {
        int b = getBInt(firstByte);
        int shiftBy = readByte(b);
        regA = regA << shiftBy;
        System.out.printf("SLM with b=%d => a=%d\n", b, regA);
    }

    public void nextInstruction() {
        byte firstByte = readAndAdvancePc();
        byte instructionCode = instructionCodeFromByte(firstByte);

        switch (instructionCode) {
            case MachineInfo.LDA_INST_INSTRUCTION ->
                    instructionLdaInst(firstByte);
            case MachineInfo.LDA_MEM_INSTRUCTION ->
                    instructionLdaMem(firstByte);
            case MachineInfo.LDM_INSTRUCTION ->
                    instructionLdm(firstByte);
            case MachineInfo.SLM_INSTRUCTION ->
                    instructionSlm(firstByte);

            default -> {
                throw new IllegalInstructionException();
            }
        }
    }

    public void loadMemoryFromStream(InputStream inputStream)
            throws IOException {
        blockMap.clear();

        byte[] readBytes;
        int i = 0;
        for (; ; ) {
            readBytes = inputStream.readNBytes(MEMORY_BLOCK_SIZE);
            if (readBytes.length != MEMORY_BLOCK_SIZE) {
                byte[] resizedBytes = new byte[MEMORY_BLOCK_SIZE];
                System.arraycopy(readBytes, 0, resizedBytes,
                        0, readBytes.length);
                blockMap.put(i++, resizedBytes);
                break;
            }
            blockMap.put(i++, readBytes);
        }
    }

    public int getRegA() {
        return regA;
    }
}
