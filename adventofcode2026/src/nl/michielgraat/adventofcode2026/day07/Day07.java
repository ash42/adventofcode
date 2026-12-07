package nl.michielgraat.adventofcode2026.day07;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day07 extends AocSolver {
    final static Pattern AT = Pattern.compile("(\\w+) is at (-?\\d+),(-?\\d+)");
    final static Pattern FROM = Pattern.compile("(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)");
    final static Pattern BETWEEN = Pattern.compile("(\\w+) is between (\\w+) and (\\w+)");

    // One linear equation: sum(coef * variable) = (rhsX, rhsY). The x and y axes
    // share the same coefficients.
    private record Equation(Map<Integer, Long> row, long rhsX, long rhsY) {
    }

    protected Day07(final String filename) {
        super(filename);
    }

    private int id(final String name, final Map<String, Integer> names) {
        return names.computeIfAbsent(name, k -> names.size());
    }

    private void parse(final List<String> lines, final Map<String, Integer> names, final List<Equation> equations) {
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty())
                continue;
            Matcher m;
            final Map<Integer, Long> row = new HashMap<>();
            if ((m = AT.matcher(line)).matches()) {
                // X = (a, b)
                row.merge(id(m.group(1), names), 1L, Long::sum);
                equations.add(new Equation(row, Long.parseLong(m.group(2)), Long.parseLong(m.group(3))));
            } else if ((m = FROM.matcher(line)).matches()) {
                // Y - X = (a, b)
                row.merge(id(m.group(1), names), 1L, Long::sum);
                row.merge(id(m.group(4), names), -1L, Long::sum);
                equations.add(new Equation(row, Long.parseLong(m.group(2)), Long.parseLong(m.group(3))));
            } else if ((m = BETWEEN.matcher(line)).matches()) {
                // 2Z - X - Y = 0
                row.merge(id(m.group(1), names), 2L, Long::sum);
                row.merge(id(m.group(2), names), -1L, Long::sum);
                row.merge(id(m.group(3), names), -1L, Long::sum);
                equations.add(new Equation(row, 0, 0));
            } else {
                throw new IllegalArgumentException("Unknown instruction " + line);
            }
        }
    }

    private long gcd(long a, long b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            final long t = a % b;
            a = b;
            b = t;
        }
        return a;
    }

    /**
     * Divides every number in the equation by their common gcd, which keeps the
     * numbers small.
     */
    private Equation normalize(final Map<Integer, Long> row, long rx, long ry) {
        row.values().removeIf(v -> v == 0);
        long g = gcd(rx, ry);
        for (final long v : row.values())
            g = gcd(g, v);
        if (g > 1) {
            final long divisor = g;
            row.replaceAll((k, v) -> v / divisor);
            rx /= g;
            ry /= g;
        }
        return new Equation(row, rx, ry);
    }

    /**
     * Fraction-free Gaussian elimination: to cancel variable k from a row, multiply
     * the row by the pivot's
     * coefficient and subtract the pivot row multiplied by the row's coefficient.
     * Math.*Exact throws instead
     * of silently overflowing, so a wrong answer cannot sneak through.
     * The target is always the LAST choice of pivot, so if it is determined, some
     * row ends up containing only it.
     */
    String solve(final String target, final Map<String, Integer> names, final List<Equation> equations) {
        final int t = names.get(target);
        final Map<Integer, Equation> pivots = new HashMap<>();
        final Comparator<Integer> order = Comparator.<Integer, Boolean>comparing(v -> v == t).thenComparing(v -> v);

        for (final Equation eq : equations) {
            Equation cur = normalize(new HashMap<>(eq.row()), eq.rhsX(), eq.rhsY());
            while (!cur.row().isEmpty()) {
                final int k = Collections.min(cur.row().keySet(), order);
                final Equation p = pivots.get(k);
                if (p == null) {
                    pivots.put(k, cur);
                    break;
                }
                final long a = cur.row().get(k); // coefficient of k in the current row
                final long b = p.row().get(k); // coefficient of k in the pivot row
                final Map<Integer, Long> row = new HashMap<>();
                for (final var e : cur.row().entrySet()) {
                    row.merge(e.getKey(), Math.multiplyExact(b, e.getValue()), Long::sum);
                }
                for (final var e : p.row().entrySet()) {
                    row.merge(e.getKey(), Math.negateExact(Math.multiplyExact(a, e.getValue())), Long::sum);
                }
                final long rx = Math.subtractExact(Math.multiplyExact(b, cur.rhsX()), Math.multiplyExact(a, p.rhsX()));
                final long ry = Math.subtractExact(Math.multiplyExact(b, cur.rhsY()), Math.multiplyExact(a, p.rhsY()));
                cur = normalize(row, rx, ry);
            }
        }

        final Equation last = pivots.get(t);
        if (last == null || last.row().size() != 1) {
            return target + " is not determined by the input";
        }
        final long c = last.row().get(t);
        if (last.rhsX() % c != 0 || last.rhsY() % c != 0) {
            return target + " has non-integer coordinates: " + last.rhsX() + "/" + c + "," + last.rhsY() + "/" + c;
        }
        return last.rhsX() / c + "," + last.rhsY() / c;
    }

    @Override
    protected String runPart2(final List<String> input) {
        final Map<String, Integer> names = new HashMap<>();
        final List<Equation> equations = new ArrayList<>();
        parse(input, names, equations);
        return solve("X", names, equations);
    }

    @Override
    protected String runPart1(final List<String> input) {
        final Map<String, Integer> names = new HashMap<>();
        final List<Equation> equations = new ArrayList<>();
        parse(input, names, equations);
        return solve("SHOVEL", names, equations);
    }

    public static void main(final String... args) {
        new Day07("day07.txt");
    }
}
