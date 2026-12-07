package nl.michielgraat.adventofcode2026.day07;

public record Coordinate (int x, int y) {
    @Override
    public String toString() {
        return this.x() + "," + this.y();
    }
}
