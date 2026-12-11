package nl.michielgraat.adventofcode2026.day11;

public class Range implements Comparable<Range> {
    private long low;
    private long high;

    public Range(final long low, final long high) {
        this.low = low;
        this.high = high;
    }

    public boolean canBeMerged(final Range other) {
        return this.high >= other.getLow() - 1 && other.getHigh() >= this.low - 1;
    }

    public Range merge(final Range other) {
        if (!canBeMerged(other)) {
            throw new IllegalArgumentException(this.toString() + " can not be merged with " + other.toString());
        }
        return new Range(Math.min(this.low, other.getLow()), Math.max(this.high, other.getHigh()));
    }

    public Range intersect(final Range other) {
        final long newLow = Math.max(this.low, other.getLow());
        final long newHigh = Math.min(this.high, other.getHigh());

        if (newLow > newHigh) {
            return null;
        }

        return new Range(newLow, newHigh);
    }

    public void subtract(final long operand) {
        this.low -= operand;
        this.high -= operand;
    }

    public void add(final long operand) {
        final long oldLow = this.low;
        this.low = operand - this.high;
        this.high = operand - oldLow;
    }

    public long getLow() {
        return low;
    }

    public long getHigh() {
        return high;
    }

    @Override
    public String toString() {
        return "[" + low + " - " + high + "]";
    }

    @Override
    public int compareTo(final Range other) {
        return Long.valueOf(this.low).compareTo(Long.valueOf(other.getLow()));
    }

}
