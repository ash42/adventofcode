package nl.michielgraat.adventofcode2026.day10;

import java.util.ArrayList;
import java.util.List;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day10 extends AocSolver {

    protected Day10(String filename) {
        super(filename);
    }

    private List<Region> getRegions(final List<String> input) {
        List<Region> regions = new ArrayList<>();
        List<String> regionLines = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            String line = input.get(i);
            if (line.isBlank() || i == input.size() - 1) {
                if (i == input.size() - 1) {
                    regionLines.add(line);
                }
                regions.add(new Region(regionLines));
                regionLines = new ArrayList<>();
            } else {
                regionLines.add(line);
            }
        }
        return regions;
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(getRegions(input).stream().mapToLong(Region::getMinInstructionsBroadcastMode).reduce(1, (a, b) -> a * b));
    }

    @Override
    protected String runPart1(final List<String> input) {
        return String.valueOf(
                getRegions(input).stream().mapToLong(Region::getMinInstructions).reduce(1, (a, b) -> a * b));
    }

    public static void main(String... args) {
        new Day10("day10.txt");
    }
}
