package nl.michielgraat.adventofcode2026.day04;

import java.util.List;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day04 extends AocSolver {

    protected Day04(final String filename) {
        super(filename);
    }

    private int getMinLength(final String barcode) {
        // In stead of generating actual sequences, we are taking a sequence (starting
        // with ? in every position) of length x and see whether that fits.
        for (int currentLength = 1; currentLength < barcode.length(); currentLength++) {

            // Initialize the sequence with only random ('?') colors.
            final char[] sequence = new char[currentLength];
            for (int i = 0; i < sequence.length; i++) {
                sequence[i] = '?';
            }

            boolean found = true;

            // Now iterate over the barcode.
            for (int i = 0; i < barcode.length(); i++) {
                final int seqIdx = i % currentLength;
                final char seqColor = sequence[seqIdx];
                final char bcColor = barcode.charAt(i);

                // If sequence has a ? at this position and the barcode does not, replace the ?
                // in the sequence with the color in the barcode.
                if (seqColor == '?' && bcColor != '?') {
                    sequence[seqIdx] = bcColor;
                } else if (bcColor != '?' && seqColor != bcColor) {
                    // In this case both the barcode and the sequence have a different color, so
                    // sequence of this length will never fit.
                    found = false;
                    break;
                }
            }

            if (found) {
                return currentLength;
            }
        }

        // If we have tried all potential sequence with a length less than that of the
        // barcode, the minimum length is that of the barcode.
        return barcode.length();
    }

    @Override
    protected String runPart2(final List<String> input) {
        final StringBuilder barcode = new StringBuilder();
        input.stream().forEach(b -> barcode.append(b));
        return String.valueOf(getMinLength(barcode.toString()));
    }

    @Override
    protected String runPart1(final List<String> input) {
        return String.valueOf(input.stream().mapToInt(b -> getMinLength(b)).sum());
    }

    public static void main(final String... args) {
        new Day04("day04.txt");
    }
}
