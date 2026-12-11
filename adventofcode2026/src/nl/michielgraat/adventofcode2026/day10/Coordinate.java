package nl.michielgraat.adventofcode2026.day10;

public record Coordinate(int x, int y) implements Comparable<Coordinate> {

    int getManhattanDistance(Coordinate other) {
        return Math.abs(this.x() - other.x()) + (this.y() - other.y());
    }

    @Override
    public int compareTo(Coordinate other) {
        return (this.x() == other.x()) ? Integer.valueOf(this.y()).compareTo(other.y())
                : Integer.valueOf(this.x()).compareTo(other.x());
    }

}
