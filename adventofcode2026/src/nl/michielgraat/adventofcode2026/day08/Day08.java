package nl.michielgraat.adventofcode2026.day08;

import java.util.List;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day08 extends AocSolver {

    protected Day08(final String filename) {
        super(filename);
    }

    private String findPassword(final String seed, final int start, final int length) {
        final StringBuilder sb = new StringBuilder();
        sb.append(seed);
        int step = 1;
        while (sb.length() < start + length) {
            final StringBuilder sb2 = new StringBuilder();
            sb2.append(sb.substring(step - 1, step - 1 + step)).reverse();
            sb.append(sb2);
            step++;
        }
        return sb.substring(start - 1, start - 1 + length).toString();
    }

    private long findStep(final String seed, final long start) {
        // Length before step n is Ln = seed.length + (n*(n-1))/2
        // Length after step n is Ln + n = seed.length + (n*(n+1))/2
        // So do a binary search to find out which step generates the index of start
        final long indexToFind = start - 1;
        long low = 1;
        long high = 1;
        // First find the upper bound
        while (seed.length() + (high * (high + 1)) / 2L < indexToFind) {
            high *= 2;
        }

        while (low < high) {
            final long mid = low + (high - low) / 2L;
            final long length = seed.length() + (mid * (mid + 1)) / 2L;
            if (length < indexToFind) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    private char findCharacter(long index, final String seed) {
        // Find the step in which the current requested character is created.
        long step = findStep(seed, index);

        // Now count backwards until we are in the seed (step == 0)
        while (step > 0) {
            // The length of the extended seed before step 'step'
            final long previousLength = seed.length() + step * (step - 1) / 2L;

            if (index <= previousLength) {
                // The character already existed before this step, so go a step back.
                step--;
            } else {
                // The character was appended in this step. Find its index.
                index = previousLength + 2 * step - index;
                step--;
            }
        }

        // We have arrived in the seed, return the character.
        return seed.charAt((int) index - 1);
    }

    private String findPassword(final long startIdx, final int passwordLength, final String seed) {
        final StringBuilder result = new StringBuilder();

        for (int i = 0; i < passwordLength; i++) {
            result.append(findCharacter(startIdx + i, seed));
        }

        return result.toString();
    }

    @Override
    protected String runPart2(final List<String> input) {
        final long start = 100000000000000L + Long.valueOf(input.get(1).split("start: ")[1]);
        final int length = Integer.valueOf(input.get(2).split("length: ")[1]);
        final String seed = input.get(0).split("Seed: ")[1];
        return findPassword(start, length, seed);
    }

    @Override
    protected String runPart1(final List<String> input) {
        return findPassword(input.get(0).split("Seed: ")[1], Integer.valueOf(input.get(1).split("start: ")[1]),
                Integer.valueOf(input.get(2).split("length: ")[1]));
    }

    public static void main(final String... args) {
        new Day08("day08.txt");
    }
}
