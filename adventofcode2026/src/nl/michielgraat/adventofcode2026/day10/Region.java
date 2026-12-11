package nl.michielgraat.adventofcode2026.day10;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Region {

    enum Direction {
        UP, DOWN, LEFT, RIGHT
    };

    private final char[][] region;
    private final List<Map<Coordinate, Integer>> allDistances;

    public Region(final List<String> input) {
        region = new char[input.size()][input.get(0).length()];

        for (int i = 0; i < input.size(); i++) {
            region[i] = input.get(i).toCharArray();
        }
        allDistances = getDistancesToAllShelters(getLocationsFor('S'));
    }

    public void print() {
        for (int y = 0; y < region.length; y++) {
            for (int x = 0; x < region[0].length; x++) {
                System.out.print(region[y][x]);
            }
            System.out.println();
        }
    }

    private boolean isInBounds(final int x, final int y) {
        return x >= 0 && x < region[0].length && y >= 0 && y < region.length;
    }

    private boolean isValid(final int x, final int y) {
        return isInBounds(x, y) && region[y][x] != '#';
    }

    private List<Coordinate> getNeighbours(final Coordinate c) {
        final List<Coordinate> neighbours = new ArrayList<>();
        final int x = c.x();
        final int y = c.y();

        if (isValid(x + 1, y))
            neighbours.add(new Coordinate(x + 1, y));
        if (isValid(x - 1, y))
            neighbours.add(new Coordinate(x - 1, y));
        if (isValid(x, y + 1))
            neighbours.add(new Coordinate(x, y + 1));
        if (isValid(x, y - 1))
            neighbours.add(new Coordinate(x, y - 1));

        return neighbours;
    }

    private List<Coordinate> getLocationsFor(final char t) {
        // Because of the way the implementation works the first robot is always the
        // robot in the left most subregion, same holds for the left most shelter.
        final List<Coordinate> coordinates = new ArrayList<>();
        for (int y = 0; y < region.length; y++) {
            for (int x = 0; x < region[0].length; x++) {
                if (region[y][x] == t) {
                    coordinates.add(new Coordinate(x, y));
                }
            }
        }
        Collections.sort(coordinates);
        return coordinates;
    }

    private Map<Coordinate, Integer> dijkstra(final Coordinate start) {
        final PriorityQueue<Coordinate> queue = new PriorityQueue<>();
        queue.offer(start);
        final Map<Coordinate, Integer> distances = new HashMap<>();
        distances.put(start, 0);
        while (!queue.isEmpty()) {
            final Coordinate current = queue.poll();
            final int dist = distances.get(current);
            final List<Coordinate> neighbours = getNeighbours(current);
            for (final Coordinate n : neighbours) {
                if (n != start) {
                    int ndist = dist;
                    ndist++;
                    if (ndist < distances.getOrDefault(n, Integer.MAX_VALUE)) {
                        distances.put(n, ndist);
                        queue.add(n);
                    }
                }
            }
        }

        return distances;
    }

    private List<Map<Coordinate, Integer>> getDistancesToAllShelters(final List<Coordinate> shelters) {
        final List<Map<Coordinate, Integer>> distances = new ArrayList<>();
        shelters.stream().forEach(s -> distances.add(dijkstra(s)));
        return distances;
    }

    private int heuristic(final State state) {
        // A*: We use the distance of the state as g(n) and the biggest distance of a
        // robot to its corresponding shelter as h(n)
        int max = 0;
        for (int i = 0; i < state.robots().size(); i++) {
            final Map<Coordinate, Integer> distances = allDistances.get(i);
            final int distance = distances.get(state.robots().get(i));
            if (distance > max) {
                max = distance;
            }
        }
        return max;
    }

    private List<State> getNeighbours(final State state) {
        final List<Coordinate> robots = state.robots();

        final List<State> neighbours = new ArrayList<>();
        for (final Direction d : Direction.values()) {
            final List<Coordinate> dRobots = new ArrayList<>();
            for (final Coordinate robot : robots) {
                final int x = robot.x();
                final int y = robot.y();
                switch (d) {
                    case UP:
                        dRobots.add(isValid(x, y - 1) ? new Coordinate(x, y - 1) : new Coordinate(x, y));
                        break;
                    case DOWN:
                        dRobots.add(isValid(x, y + 1) ? new Coordinate(x, y + 1) : new Coordinate(x, y));
                        break;
                    case LEFT:
                        dRobots.add(isValid(x - 1, y) ? new Coordinate(x - 1, y) : new Coordinate(x, y));
                        break;
                    case RIGHT:
                        dRobots.add(isValid(x + 1, y) ? new Coordinate(x + 1, y) : new Coordinate(x, y));
                        break;
                }
            }
            neighbours.add(new State(dRobots, state.distance() + 1));
        }
        return neighbours;
    }

    private boolean complete(final State state) {
        return state.robots().stream().allMatch(r -> region[r.y()][r.x()] == 'S');
    }

    private int getMinSteps(final State start) {
        final PriorityQueue<State> queue = new PriorityQueue<>(
                Comparator.comparingInt(s -> s.distance() + heuristic(s)));
        final Map<State, Integer> visited = new HashMap<>();
        queue.add(start);
        visited.put(start, 0);
        int minDistance = Integer.MAX_VALUE;

        while (!queue.isEmpty()) {
            final State current = queue.poll();
            if (complete(current)) {
                minDistance = current.distance();
                queue.clear();
            } else {
                final List<State> neighbours = getNeighbours(current);
                for (final State neighbour : neighbours) {
                    if (visited.containsKey(neighbour)) {
                        final int distance = visited.get(neighbour);
                        if (distance > neighbour.distance()) {
                            visited.put(neighbour, neighbour.distance());
                            queue.add(neighbour);
                        }
                    } else {
                        visited.put(neighbour, neighbour.distance());
                        queue.add(neighbour);
                    }
                }
            }
        }
        return minDistance;
    }

    public int getMinInstructionsBroadcastMode() {
        final State start = new State(getLocationsFor('@'), 0);
        return getMinSteps(start);
    }

    public int getMinInstructions() {
        int min = 0;
        final List<Coordinate> robots = getLocationsFor('@');
        final List<Coordinate> shelters = getLocationsFor('S');
        for (int i = 0; i < robots.size(); i++) {
            final Coordinate robot = robots.get(i);
            final Coordinate shelter = shelters.get(i);
            min += dijkstra(robot).get(shelter);
        }
        return min;
    }
}
