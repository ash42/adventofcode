package nl.michielgraat.adventofcode2026.day09;

import java.util.List;

import nl.michielgraat.adventofcode2026.AocSolver;

public class Day09 extends AocSolver {

    protected Day09(String filename) {
        super(filename);
    }

    @Override
    protected String runPart2(final List<String> input) {
        return String.valueOf(new Board(input).repair().get().getPrintTime());
    }

    @Override
    protected String runPart1(final List<String> input) {
        Board board = new Board(input);
        board.partiallyRepair();
        return String.valueOf(board.getPrintTime());
    }

    public static void main(String... args) {
        new Day09("day09.txt");
    }
}
