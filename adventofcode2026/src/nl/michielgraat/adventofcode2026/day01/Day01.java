package nl.michielgraat.adventofcode2026.day01;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day01 extends AocSolver {

    protected Day01(final String filename) {
        super(filename);
    }

    private long getProduct(final List<String> input, final boolean highestFreqFirst) {
        final Map<String, Long> idToFrequency = input.stream().collect(Collectors.groupingBy(e -> e, Collectors.counting()));
        final Comparator<Long> comparator = highestFreqFirst ? Comparator.reverseOrder() : Comparator.naturalOrder();
        return idToFrequency.entrySet().stream().sorted(Map.Entry.comparingByValue(comparator)).limit(3).map(Entry::getKey).mapToLong(Long::parseLong).reduce(1L, (a,b) -> a * b);
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(getProduct(input, false));
    }

    @Override
    protected String runPart1(final List<String> input) {
        return String.valueOf(getProduct(input, true));
    }
    
    public static void main(final String... args) {
        new Day01("day01.txt");
    }
}
