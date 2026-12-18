package machine;

public interface MachineInfo {

    int INSTRUCTION_CODE_LENGTH = 3;

    byte LDA_INST_INSTRUCTION = 3;
    byte LDA_MEM_INSTRUCTION = 2;
    byte LDM_INSTRUCTION = 6;
    byte SLM_INSTRUCTION = 7;

    int MAX_MEMORY = 1 << 29;
}
