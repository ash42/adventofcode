package nl.michielgraat.adventofcode2026.day11;

import java.util.List;

public class Computer {
    private long accumulator;
    private final List<String> program;

    public Computer(final long accumulator, final List<String> program) {
        this.accumulator = accumulator;
        this.program = program;
    }

    private void handleNonConditional(final String instruction) {
        if (instruction.startsWith("acc")) {
            accumulator += Long.valueOf(instruction.split(" ")[2]);
        } else {
            accumulator = Long.valueOf(instruction.split(" ")[0]) - accumulator;
        }
    }

    private void handleConditional(final String instruction) {
        final String[] parts = instruction.split(" ");
        final long val = Long.valueOf(parts[6]);
        if (parts[5].equals("<")) {
            if (accumulator < val) {
                handleNonConditional(instruction);
            }
        } else if (parts[5].equals(">")) {
            if (accumulator > val) {
                handleNonConditional(instruction);
            }
        } else {
            throw new IllegalArgumentException("Unknown conditional '" + parts[5] + "'");
        }
    }

    private void handleInstruction(final String instruction) {
        final String rightPart = instruction.split("acc = ")[1];
        final int nrParts = rightPart.split(" ").length;
        if (nrParts == 3) {
            handleNonConditional(rightPart);
        } else if (nrParts == 7) {
            handleConditional(rightPart);
        } else {
            throw new IllegalArgumentException("Unknown instruction: " + instruction);
        }
    }

    public void run() {
        program.stream().forEach(l -> handleInstruction(l));
    }

    public long getAccumulator() {
        return accumulator;
    }
}
