package nl.michielgraat.adventofcode2026.day10;

import java.util.List;

public record State(List<Coordinate> robots, int distance) {

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((robots == null) ? 0 : robots.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        State other = (State) obj;
        if (robots == null) {
            if (other.robots != null)
                return false;
        } else if (!robots.equals(other.robots))
            return false;
        return true;
    }
}
