package nl.michielgraat.adventofcode2026.day05;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day05 extends AocSolver {

    protected Day05(final String filename) {
        super(filename);
    }

    private List<String> parseInstructions(final String line) {
        return List.of(line.split(" "));
    }

    public List<List<String>> getPermutations(final List<String> elements, final int n) {
        final List<List<String>> results = new ArrayList<>();
        if (elements == null || n < 0 || (n > 0 && elements.isEmpty())) {
            return results;
        }

        backtrack(elements, n, new ArrayList<>(), results);
        return results;
    }

    private void backtrack(final List<String> elements, final int n, final List<String> currentPath,
            final List<List<String>> results) {
        if (currentPath.size() == n) {
            results.add(new ArrayList<>(currentPath));
            return;
        }

        for (final String element : elements) {
            currentPath.add(element);
            backtrack(elements, n, currentPath, results);
            currentPath.remove(currentPath.size() - 1);
        }
    }

    private int calculate(final List<String> buttonPresses) {
        int result = 0;
        for (final String buttonPress : buttonPresses) {
            result = calculate(result, buttonPress);
        }
        return result;
    }

    private int calculate(int result, final String buttonPress) {
        if (buttonPress.length() == 3) {
            final int nextResult = result * 10 + (buttonPress.charAt(1) - '0');
            result = (nextResult < 10000) ? nextResult : result;
        } else if (buttonPress.charAt(1) == '*') {
            final int newResult = result * (buttonPress.charAt(2) - '0');
            result = (newResult < 10000) ? newResult : result;
        } else if (buttonPress.charAt(1) == '/') {
            result /= buttonPress.charAt(2) - '0';
        } else if (buttonPress.charAt(2) == '-') {
            final char toReplace = buttonPress.charAt(1);
            final char replacement = buttonPress.charAt(4);
            String value = String.valueOf(result);
            value = value.replace(toReplace, replacement);
            result = Integer.valueOf(value);
        } else if (buttonPress.contains("oct")) {
            final int newResult = Integer.valueOf(Integer.toOctalString(result));
            result = (newResult < 10000) ? newResult : result;
        } else if (buttonPress.contains("bksp")) {
            result /= 10;
        } else {
            throw new IllegalArgumentException("Unknown button press: " + buttonPress);
        }
        return result;
    }

    private int findAllNumbers(final List<String> buttons) {
        final Set<Integer> reachable = new HashSet<>();
        final Queue<Integer> queue = new ArrayDeque<>();

        reachable.add(0);
        queue.add(0);

        while (!queue.isEmpty()) {
            final int current = queue.poll();
            for (final String button : buttons) {
                final int next = calculate(current, button);
                if (next != current && reachable.add(next)) {
                    queue.add(next);
                }
            }
        }

        return reachable.stream().mapToInt(i -> i).sum();
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(findAllNumbers(parseInstructions(input.get(0))));
    }

    @Override
    protected String runPart1(final List<String> input) {
        final Set<Integer> numbers = new HashSet<>();
        for (int nrPresses = 1; nrPresses <= 3; nrPresses++) {
            for (final List<String> buttonPresses : getPermutations(parseInstructions(input.get(0)), nrPresses)) {
                numbers.add(calculate(buttonPresses));
            }
        }
        return String.valueOf(numbers.stream().mapToInt(n -> n).sum());
    }

    public static void main(final String... args) {
        new Day05("day05.txt");
    }
}
