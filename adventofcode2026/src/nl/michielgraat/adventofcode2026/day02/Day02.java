package nl.michielgraat.adventofcode2026.day02;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day02 extends AocSolver {

    protected Day02(final String filename) {
        super(filename);
    }

    private int getValue(final char w) {
        switch (w) {
            case 'r':
                return 1;
            case 'o':
                return 2;
            case 'y':
                return 3;
            case 'g':
                return 4;
            case 'b':
                return 5;
            case 'v':
                return 6;
            default:
                throw new IllegalArgumentException("Unrecognized waypoint '" + w + "'");
        }
    }

    private int calculateDistance(final char w1, final char w2) {
        final int val1 = getValue(w1);
        final int val2 = getValue(w2);

        return (val1 < val2) ? val2 - val1 : (6 - val1) + val2;
    }

    private int calculcateTotalDistance(final char[] waypoints) {
        int totalDistance = 0;
        char current = 'r';
        for (final char next : waypoints) {
            totalDistance += calculateDistance(current, next);
            current = next;
        }
        return totalDistance;
    }

    private char[] sortWaypoints(final String input) {
        final Map<Character, Integer> sortingMap = new HashMap<>();
        sortingMap.put('r', 1);
        sortingMap.put('v', 2);
        sortingMap.put('b', 3);
        sortingMap.put('g', 4);
        sortingMap.put('y', 5);
        sortingMap.put('o', 6);

        final List<Character> wayPoints = input.chars().mapToObj(c -> (char) c).collect(Collectors.toList());
        Collections.sort(wayPoints, Comparator.comparingInt(sortingMap::get));

        return wayPoints.stream().map(Object::toString).collect(Collectors.joining()).toCharArray();
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(calculcateTotalDistance(sortWaypoints(input.get(0))));
    }

    @Override
    protected String runPart1(final List<String> input) {
        return String.valueOf(calculcateTotalDistance(input.get(0).toCharArray()));
    }

    public static void main(final String... args) {
        new Day02("day02.txt");
    }
}
