package nl.michielgraat.adventofcode2026.day11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day11 extends AocSolver {

    protected Day11(final String filename) {
        super(filename);
    }

    private List<Range> mergeRanges(final List<Range> ranges) {
        Collections.sort(ranges);

        final List<Range> merged = new ArrayList<>();
        for (final Range current : ranges) {
            if (merged.isEmpty()) {
                merged.add(current);
                continue;
            }

            final Range previous = merged.get(merged.size() - 1);

            if (previous.canBeMerged(current)) {
                merged.set(merged.size() - 1, previous.merge(current));
            } else {
                merged.add(current);
            }
        }

        return merged;
    }

    private boolean isConditional(final String instruction) {
        return instruction.contains(" if ");
    }

    private List<Range> handleConditional(final Range range, final String[] parts) {
        final List<Range> result = new ArrayList<>();

        final boolean addition = parts[2].equals("acc");
        final long operand = Long.parseLong(addition ? parts[4] : parts[2]);
        final String comparison = parts[7];
        final long threshold = Long.parseLong(parts[8]);

        // Reverse the operation, assuming it was executed
        final Range executed = (addition) ? new Range(range.getLow() - operand, range.getHigh() - operand)
                : new Range(operand - range.getHigh(), operand - range.getLow());

        // Restrict the executed branch to values satisfying the condition
        if (comparison.equals("<")) {
            if (threshold != Long.MIN_VALUE) {
                final Range valid = executed.intersect(new Range(Long.MIN_VALUE, threshold - 1));
                if (valid != null) {
                    result.add(valid);
                }
            }

            // Instruction skipped: acc >= threshold
            final Range skipped = range.intersect(
                    new Range(threshold, Long.MAX_VALUE));
            if (skipped != null) {
                result.add(skipped);
            }
        } else {
            if (threshold != Long.MAX_VALUE) {
                final Range valid = executed.intersect(new Range(threshold + 1, Long.MAX_VALUE));
                if (valid != null) {
                    result.add(valid);
                }
            }

            // Instruction skipped: acc <= threshold
            final Range skipped = range.intersect(new Range(Long.MIN_VALUE, threshold));
            if (skipped != null) {
                result.add(skipped);
            }
        }

        return result;
    }

    private long getNrLocationIds(final List<String> input) {
        List<Range> ranges = new ArrayList<>();
        ranges.add(new Range(2026, 2026));
        for (int i = input.size() - 1; i >= 0; i--) {
            final String instruction = input.get(i);
            final String[] parts = instruction.split(" ");

            final List<Range> newRanges = new ArrayList<>();

            if (isConditional(instruction)) {
                for (final Range range : ranges) {
                    newRanges.addAll(handleConditional(range, parts));
                }
            } else {
                handleNonConditional(ranges, parts, newRanges);
            }

            ranges = mergeRanges(newRanges);
        }
        return ranges.stream()
                .mapToLong(r -> r.getHigh() - r.getLow() + 1)
                .sum();
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(getNrLocationIds(input));
    }

    private void handleNonConditional(final List<Range> ranges, final String[] parts, final List<Range> newRanges) {
        final boolean addition = parts[2].equals("acc");
        final long operand = Long.parseLong(
                addition ? parts[4] : parts[2]);

        for (final Range range : ranges) {
            final Range reversed = new Range(
                    range.getLow(), range.getHigh());

            if (addition) {
                reversed.subtract(operand);
            } else {
                reversed.add(operand);
            }

            newRanges.add(reversed);
        }
    }

    @Override
    protected String runPart1(final List<String> input) {
        final Computer computer = new Computer(2026, input);
        computer.run();
        return String.valueOf(computer.getAccumulator());
    }

    public static void main(final String... args) {
        new Day11("day11.txt");
    }
}
