package nl.michielgraat.adventofcode2026.day03;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day03 extends AocSolver {

    protected Day03(final String filename) {
        super(filename);
    }

    private char[][] parseGrid(final List<String> input) {
        final char[][] grid = new char[input.size()][input.get(0).length()];
        for (int y = 0; y < input.size(); y++) {
            final String line = input.get(y);
            for (int x = 0; x < input.get(0).length(); x++) {
                grid[y][x] = line.charAt(x);
            }
        }
        return grid;
    }

    private boolean isCorner(final int x, final int y, final char[][] grid) {
        return x < grid[0].length && y < grid.length && grid[y][x] == '#';
    }

    private int countSquares(final char[][] grid) {
        int total = 0;
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[0].length; x++) {
                if (isCorner(x, y, grid)) {
                    for (int x2 = x + 1; x2 < grid[0].length; x2++) {
                        if (isCorner(x2, y, grid) && isCorner(x, y + (x2 - x), grid)
                                && isCorner(x2, y + (x2 - x), grid)) {
                            total++;
                        }
                    }
                }
            }
        }
        return total;
    }

    private List<Coordinate> getAllCorners(final char[][] grid) {
        final List<Coordinate> corners = new ArrayList<>();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[0].length; x++) {
                if (grid[y][x] == '#') {
                    corners.add(new Coordinate(x, y));
                }
            }
        }
        return corners;
    }

    private int getEuclidDistanceSquared(final Coordinate c1, final Coordinate c2) {
        final int dx = (c1.x() - c2.x());
        final int dy = (c1.y() - c2.y());
        return dx * dx + dy * dy;
    }

    private boolean isSquare(final Coordinate c1, final Coordinate c2, final Coordinate c3, final Coordinate c4) {
        final List<Integer> distances = new ArrayList<>();
        
        distances.add(getEuclidDistanceSquared(c1, c2));
        distances.add(getEuclidDistanceSquared(c1, c3));
        distances.add(getEuclidDistanceSquared(c1, c4));
        distances.add(getEuclidDistanceSquared(c2, c3));
        distances.add(getEuclidDistanceSquared(c2, c4));
        distances.add(getEuclidDistanceSquared(c3, c4));
        
        // Sort the distances, in this way we will get the sides first, than the
        // diagonals.
        Collections.sort(distances);

        final int dist0 = distances.get(0);
        final int dist1 = distances.get(1);
        final int dist2 = distances.get(2);
        final int dist3 = distances.get(3);
        final int dist4 = distances.get(4);
        final int dist5 = distances.get(5);
        // Check equal sides (dist0 -> dist1, dist0 -> dist2, dist0 -> dist3, fourth is
        // not necessary because of next checks), check diagonals are equals (dist4 ==
        // dist5) and check for 90-degree angle (dist4 = 2*dist0). In the case of this
        // program the non-zero side check (dist0 > 0) is not necessary because of the
        // way coordinates are treated.
        return dist0 == dist1 && dist0 == dist2 && dist0 == dist3 && dist4 == dist5
                && dist4 == 2 * dist0;
    }

    private int countRotatedSquares(final List<Coordinate> coordinates) {
        final int size = coordinates.size();
        int total = 0;
        for (int i = 0; i < size - 3; i++) {
            final Coordinate c1 = coordinates.get(i);
            for (int j = i + 1; j < size - 2; j++) {
                final Coordinate c2 = coordinates.get(j);
                final int firstDistance = getEuclidDistanceSquared(c1, c2);
                for (int k = j + 1; k < size - 1; k++) {
                    final Coordinate c3 = coordinates.get(k);
                    final int secondDistance = getEuclidDistanceSquared(c1, c3);
                    if (firstDistance == secondDistance) {
                        for (int l = k + 1; l < size; l++) {
                            final Coordinate c4 = coordinates.get(l);
                            final int thirdDistance = getEuclidDistanceSquared(c3, c4);
                            if (secondDistance == thirdDistance && isSquare(c1, c2, c3, c4)) {
                                total++;
                            }
                        }
                    }
                }
            }
        }
        return total;
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(countRotatedSquares(getAllCorners(parseGrid(input))));
    }

    @Override
    protected String runPart1(final List<String> input) {
        return String.valueOf(countSquares(parseGrid(input)));
    }

    public static void main(final String... args) {
        new Day03("day03.txt");
    }
}
