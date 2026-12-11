package nl.michielgraat.adventofcode2026.day09;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

public class Board {
    record Coordinate(int x, int y) {
    }

    private enum Direction {
        UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0);

        final int dx;
        final int dy;

        Direction(final int dx, final int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        Direction opposite() {
            switch (this) {
                case UP:
                    return DOWN;
                case DOWN:
                    return UP;
                case LEFT:
                    return RIGHT;
                default:
                    return LEFT;
            }
        }
    }

    private static final char[] SHAPES = { '|', '-', 'F', '7', 'L', 'J' };

    // The directions in which each trace connects.
    private static final Set<Direction> NO_CONNECTIONS = EnumSet.noneOf(Direction.class);
    private static final Set<Direction> VERTICAL = EnumSet.of(Direction.UP, Direction.DOWN);
    private static final Set<Direction> HORIZONTAL = EnumSet.of(Direction.LEFT, Direction.RIGHT);
    private static final Set<Direction> DOWN_RIGHT = EnumSet.of(Direction.DOWN, Direction.RIGHT);
    private static final Set<Direction> DOWN_LEFT = EnumSet.of(Direction.DOWN, Direction.LEFT);
    private static final Set<Direction> UP_RIGHT = EnumSet.of(Direction.UP, Direction.RIGHT);
    private static final Set<Direction> UP_LEFT = EnumSet.of(Direction.UP, Direction.LEFT);

    private final Queue<Coordinate> unrepaired = new ArrayDeque<>();

    private int totalLength = 0;

    private char[][] board;

    public Board(final List<String> input) {
        parseGrid(input);
    }

    public Board(final Board other) {
        board = new char[other.board.length][];
        for (int y = 0; y < board.length; y++) {
            board[y] = other.board[y].clone();
        }
        totalLength = other.totalLength;
    }

    private void parseGrid(final List<String> input) {
        board = new char[input.size()][input.get(0).length()];
        for (int y = 0; y < input.size(); y++) {
            board[y] = input.get(y).toCharArray();
            for (int x = 0; x < input.get(0).length(); x++) {
                if (board[y][x] == '.') {
                    unrepaired.add(new Coordinate(x, y));
                    totalLength++;
                } else if (board[y][x] != '#') {
                    totalLength++;
                }
            }
        }
    }

    public void print() {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[0].length; x++) {
                System.out.print(board[y][x]);
            }
            System.out.println();
        }
    }

    private int getTracePrintTime(final char trace) {
        switch (trace) {
            case '|':
                return 2;
            case '-':
                return 3;
            case 'F':
                return 5;
            case '7':
                return 7;
            case 'L':
                return 11;
            case 'J':
                return 13;
            default:
                return 0;
        }
    }

    public long getPrintTime() {
        long ms = 0;

        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[0].length; x++) {
                final long base = 1 + y + x * 1000;
                ms += base * getTracePrintTime(board[y][x]);
            }
        }

        return ms;
    }

    private boolean isInBounds(final int x, final int y) {
        return x >= 0 && y >= 0 && x < board[0].length && y < board.length;
    }

    private boolean hasTraceRight(final char rightTrace) {
        return rightTrace == '-' || rightTrace == '7' || rightTrace == 'J';
    }

    private boolean hasTraceLeft(final char leftTrace) {
        return leftTrace == '-' || leftTrace == 'F' || leftTrace == 'L';
    }

    private boolean hasTraceDown(final char downTrace) {
        return downTrace == '|' || downTrace == 'L' || downTrace == 'J';
    }

    private boolean hasTraceUp(final char upTrace) {
        return upTrace == '|' || upTrace == 'F' || upTrace == '7';
    }

    private char getCorrectTrace(final int x, final int y) {
        // Conditionals are to prevent searching beyond the edge of the board.
        final char left = x > 0 ? board[y][x - 1] : '.';
        final char right = x < board[0].length - 1 ? board[y][x + 1] : '.';
        final char up = y > 0 ? board[y - 1][x] : '.';
        final char down = y < board.length - 1 ? board[y + 1][x] : '.';
        if (hasTraceUp(up) && hasTraceDown(down)) {
            return '|';
        } else if (hasTraceLeft(left) && hasTraceRight(right)) {
            return '-';
        } else if (hasTraceDown(down) && hasTraceRight(right)) {
            return 'F';
        } else if (hasTraceDown(down) && hasTraceLeft(left)) {
            return '7';
        } else if (hasTraceUp(up) && hasTraceRight(right)) {
            return 'L';
        } else if (hasTraceUp(up) && hasTraceLeft(left)) {
            return 'J';
        }
        return '.';
    }

    private boolean addCorrectTrace(final int x, final int y) {
        if (!isInBounds(x, y) || board[y][x] != '.') {
            throw new IllegalArgumentException("No trace can be added to (" + x + "," + y + ")");
        }
        board[y][x] = getCorrectTrace(x, y);
        return board[y][x] != '.';
    }

    private boolean hasObstructionDown(final int x, final int y) {
        if (!isInBounds(x, y + 1)) {
            return true;
        }
        final char down = board[y + 1][x];
        return down == '#' || down == '-' || down == 'F' || down == '7';
    }

    private boolean hasObstructionUp(final int x, final int y) {
        if (!isInBounds(x, y - 1)) {
            return true;
        }
        final char up = board[y - 1][x];
        return up == '#' || up == '-' || up == 'L' || up == 'J';
    }

    private boolean hasObstructionRight(final int x, final int y) {
        if (!isInBounds(x + 1, y)) {
            return true;
        }
        final char right = board[y][x + 1];
        return right == '#' || right == '|' || right == 'F' || right == 'L';
    }

    private boolean hasObstructionLeft(final int x, final int y) {
        if (!isInBounds(x - 1, y)) {
            return true;
        }
        final char left = board[y][x - 1];
        return left == '#' || left == '|' || left == '7' || left == 'J';
    }

    private char getCorrectTraceObstruction(final int x, final int y) {
        final boolean left = hasObstructionLeft(x, y);
        final boolean right = hasObstructionRight(x, y);
        final boolean up = hasObstructionUp(x, y);
        final boolean down = hasObstructionDown(x, y);
        int nr = 0;
        nr += left ? 1 : 0;
        nr += right ? 1 : 0;
        nr += up ? 1 : 0;
        nr += down ? 1 : 0;

        // We can only place a trace if there are exactly two obstructions.
        // Less and we cannot determine which trace to place.
        // More and this is a dead end and we cannot place a trace.
        if (nr != 2) {
            return '.';
        }
        if (left && right) {
            return '|';
        } else if (left && up) {
            return 'F';
        } else if (left && down) {
            return 'L';
        } else if (right && up) {
            return '7';
        } else if (right && down) {
            return 'J';
        } else if (up && down) {
            return '-';
        }
        return '.';
    }

    private boolean handleObstructions(final int x, final int y) {
        if (!isInBounds(x, y) || board[y][x] != '.') {
            throw new IllegalArgumentException("Cannot handle obstructions for (" + x + "," + y + ")");
        }

        board[y][x] = getCorrectTraceObstruction(x, y);

        return board[y][x] != '.';
    }

    public void partiallyRepair() {
        boolean hasChanged = true;
        while (hasChanged) {
            hasChanged = false;
            for (int y = 0; y < board.length; y++) {
                for (int x = 0; x < board[0].length; x++) {
                    if (board[y][x] == '.') {
                        if (handleObstructions(x, y)) {
                            hasChanged = true;
                        } else if (addCorrectTrace(x, y)) {
                            hasChanged = true;
                        }
                    }
                }
            }
        }
    }

    private static Set<Direction> getConnections(final char tile) {
        switch (tile) {
            case '|':
                return VERTICAL;
            case '-':
                return HORIZONTAL;
            case 'F':
                return DOWN_RIGHT;
            case '7':
                return DOWN_LEFT;
            case 'L':
                return UP_RIGHT;
            case 'J':
                return UP_LEFT;
            default:
                return NO_CONNECTIONS;
        }
    }

    /**
     * All shapes a damaged trace can still have. A shape is possible if none of its
     * connections leads to the edge, an obstruction, or a trace that does not
     * connect back and it connects to every neighbouring trace that connects to
     * this tile.
     * Neighbouring damaged traces ('.') do not restrict anything yet.
     */
    private List<Character> getPotentialFixesFor(final Coordinate coordinate) {
        final Set<Direction> connects = new HashSet<>();
        final Set<Direction> noConnects = new HashSet<>();

        for (final Direction d : Direction.values()) {
            final int x = coordinate.x() + d.dx;
            final int y = coordinate.y() + d.dy;
            if (!isInBounds(x, y)) {
                noConnects.add(d);
            } else {
                final char neighbour = board[y][x];
                if (neighbour != '.') {
                    if (getConnections(neighbour).contains(d.opposite())) {
                        connects.add(d);
                    } else {
                        noConnects.add(d);
                    }
                }
            }
        }

        final List<Character> potentials = new ArrayList<>();
        for (final char shape : SHAPES) {
            final Set<Direction> connections = getConnections(shape);
            if (Collections.disjoint(connections, noConnects) && connections.containsAll(connects)) {
                potentials.add(shape);
            }
        }
        return potentials;
    }

    /**
     * Follows the traces from start. Returns the number of traces in the loop if
     * the path returns to start, or -1 if it ends at a damaged trace, obstruction
     * or edge first.
     */
    private int calculateLoopLength(final Coordinate start) {
        int length = 1;
        int x = start.x();
        int y = start.y();
        Direction cameFrom = null; // direction that points back at the previous tile

        while (true) {
            // Take the connection that does not lead back where we came from.
            // At the start (cameFrom == null) this just picks one of the two.
            Direction next = null;
            for (final Direction direction : getConnections(board[y][x])) {
                if (direction != cameFrom) {
                    next = direction;
                    break;
                }
            }

            x += next.dx;
            y += next.dy;
            if (!isInBounds(x, y)) {
                return -1;
            }
            // Fails for '.', '#' and for traces that do not connect back.
            if (!getConnections(board[y][x]).contains(next.opposite())) {
                return -1;
            }
            if (x == start.x() && y == start.y()) {
                return length;
            }
            length++;
            cameFrom = next.opposite();
        }
    }

    private boolean isCompleteLoop() {
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[0].length; x++) {
                if (board[y][x] != '#') {
                    return calculateLoopLength(new Coordinate(x, y)) == totalLength;
                }
            }
        }
        return false;
    }

    private boolean repair(final Coordinate current, final char fix) {
        board[current.y()][current.x()] = fix;
        for (final Direction direction : Direction.values()) {
            final int x = current.x() + direction.dx;
            final int y = current.y() + direction.dy;
            if (isInBounds(x, y) && board[y][x] == '.') {
                unrepaired.add(new Coordinate(x, y));
            }
        }

        final int length = calculateLoopLength(current);
        return length == -1 || length == totalLength;
    }

    private boolean repairPartially() {
        while (!unrepaired.isEmpty()) {
            final Coordinate current = unrepaired.poll();
            if (board[current.y()][current.x()] == '.') {
                final List<Character> potentials = getPotentialFixesFor(current);
                if (potentials.isEmpty()) {
                    unrepaired.clear();
                    return false;
                }
                if (potentials.size() == 1 && !repair(current, potentials.get(0))) {
                    unrepaired.clear();
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * The damaged trace with the fewest possible shapes, or null if none is left.
     */
    private Optional<Coordinate> findNextFixableTrace() {
        Optional<Coordinate> best = Optional.empty();
        int bestCount = Integer.MAX_VALUE;

        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[0].length; x++) {
                if (board[y][x] != '.') {
                    continue;
                }
                final Coordinate current = new Coordinate(x, y);
                final int count = getPotentialFixesFor(current).size();
                if (count < bestCount) {
                    best = Optional.of(current);
                    bestCount = count;
                    if (count <= 2) {
                        return best; // after repairPartially() nothing can have fewer than 2
                    }
                }
            }
        }
        return best;
    }

    public Optional<Board> repair() {
        if (!repairPartially()) {
            return Optional.empty();
        }

        final Optional<Coordinate> current = findNextFixableTrace();
        if (current.isEmpty()) {
            return isCompleteLoop() ? Optional.of(this) : Optional.empty();
        }

        for (final char trace : getPotentialFixesFor(current.get())) {
            final Board next = new Board(this);
            if (next.repair(current.get(), trace)) {
                final Optional<Board> result = next.repair();
                if (result.isPresent()) {
                    return result;
                }
            }
        }
        return Optional.empty();
    }
}
