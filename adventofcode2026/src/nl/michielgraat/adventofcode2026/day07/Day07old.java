package nl.michielgraat.adventofcode2026.day07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import nl.michielgraat.adventofcode2026.AocSolver;

/**
 * Part 1 based upon recursion. For part 2 I finally realized these are linear equations
 * and so I used Gaussian Elimination. I also resolved part 1 using that. This file is 
 * here to preserve the recursion version :)
 */
public class Day07old extends AocSolver {

    protected Day07old(final String filename) {
        super(filename);
    }

    private Map<String, List<String>> parseInstructions(final List<String> input) {
        final Map<String, List<String>> locationToInstruction = new TreeMap<>();
        for (final String line : input) {
            locationToInstruction.putIfAbsent(line.split(" is ")[0], new ArrayList<>());
            locationToInstruction.get(line.split(" is ")[0]).add(line.split(" is ")[1]);
        }
        return locationToInstruction;
    }

    private Coordinate parseAt(final String instruction) {
        if (!instruction.contains("at")) {
            throw new IllegalArgumentException(instruction + " does not contain at");
        }
        final int x = Integer.valueOf(instruction.substring(3).split(",")[0]);
        final int y = Integer.valueOf(instruction.substring(3).split(",")[1]);
        return new Coordinate(x, y);
    }

    private Coordinate parseFrom(final String instruction, final Coordinate relativeCoordinate) {
        if (!instruction.contains("from")) {
            throw new IllegalArgumentException(instruction + " does not contain from");
        }
        final int diffX = Integer.valueOf(instruction.split(",")[0]);
        final int diffY = Integer.valueOf(instruction.split(",")[1].split(" ")[0]);
        return new Coordinate(relativeCoordinate.x() + diffX, relativeCoordinate.y() + diffY);
    }

    private String getLocationFrom(final String instruction) {
        if (!instruction.contains("from")) {
            throw new IllegalArgumentException(instruction + " does not contain from");
        }
        return instruction.substring(instruction.indexOf("from") + 5);
    }

    private Coordinate parseBetween(final String instruction, final Coordinate c1, final Coordinate c2) {
        if (!instruction.contains("between")) {
            throw new IllegalArgumentException(instruction + " does not contain between");
        }
        final int x = (c1.x() + c2.x()) / 2;
        final int y = (c1.y() + c2.y()) / 2;
        return new Coordinate(x, y);
    }

    private String[] getLocationsBetween(final String instruction) {
        if (!instruction.contains("between")) {
            throw new IllegalArgumentException(instruction + " does not contain between");
        }
        final String l1 = instruction.split("between ")[1].split(" and ")[0];
        final String l2 = instruction.split("between ")[1].split(" and ")[1];
        return new String[] { l1, l2 };
    }

    private Coordinate getCoordinateFor(final String location, final Map<String, List<String>> locationToInstruction,
            final Map<String, Coordinate> foundCoordinates) {
        if (foundCoordinates.containsKey(location)) {
            return foundCoordinates.get(location);
        } else {
            for (final String instruction : locationToInstruction.get(location)) {
                if (instruction.startsWith("at")) {
                    final Coordinate coordinate = parseAt(instruction);
                    foundCoordinates.put(location, coordinate);
                    return coordinate;
                } else if (instruction.contains("from")) {
                    final String relativeLocation = getLocationFrom(instruction);
                    final Coordinate relativeCoordinate = getCoordinateFor(relativeLocation, locationToInstruction,
                            foundCoordinates);
                    final Coordinate coordinate = parseFrom(instruction, relativeCoordinate);
                    foundCoordinates.put(location, coordinate);
                    return coordinate;
                } else if (instruction.contains("between")) {
                    final String[] locations = getLocationsBetween(instruction);
                    final Coordinate c1 = getCoordinateFor(locations[0], locationToInstruction, foundCoordinates);
                    final Coordinate c2 = getCoordinateFor(locations[1], locationToInstruction, foundCoordinates);
                    final Coordinate coordinate = parseBetween(instruction, c1, c2);
                    foundCoordinates.put(location, coordinate);
                    return coordinate;
                } else {
                    throw new IllegalArgumentException("Unknown instruction " + instruction);
                }
            }
            return null;
        }
    }

    private Map<String, Coordinate> parseAllKnownCoordinates(final Map<String, List<String>> locationToInstructions) {
        final Map<String, Coordinate> knownCoordinates = new TreeMap<>();

        for (final Entry<String, List<String>> entry : locationToInstructions.entrySet()) {
            final String location = entry.getKey();
            for (final String instruction : entry.getValue()) {
                if (instruction.startsWith("at")) {
                    final int x = Integer.valueOf(instruction.substring(3).split(",")[0]);
                    final int y = Integer.valueOf(instruction.substring(3).split(",")[1]);
                    final Coordinate coordinate = new Coordinate(x, y);
                    knownCoordinates.put(location, coordinate);
                }
            }
        }

        return knownCoordinates;
    }

    @Override
    protected String runPart2(final List<String> input) {
        return "part 2";
    }

    @Override
    protected String runPart1(final List<String> input) {
        final Map<String, List<String>> locationToInstructions = parseInstructions(input);
        return getCoordinateFor("SHOVEL", locationToInstructions, parseAllKnownCoordinates(locationToInstructions))
                .toString();
    }

    public static void main(final String... args) {
        new Day07old("day07.txt");
    }
}
