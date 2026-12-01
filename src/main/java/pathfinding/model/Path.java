package pathfinding.model;

import java.util.Collections;
import java.util.List;

/** An ordered list of cells from start to goal. An empty path means "no path exists". */
public class Path {
    private final List<Cell> cells;

    public Path(List<Cell> cells) {
        this.cells = Collections.unmodifiableList(List.copyOf(cells));
    }

    public static Path empty() {
        return new Path(List.of());
    }

    public boolean exists() { return !cells.isEmpty(); }

    /** Number of cells in the path (steps = length - 1). */
    public int length() { return cells.size(); }

    public List<Cell> getCells() { return cells; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Path p && cells.equals(p.cells);
    }

    @Override
    public int hashCode() { return cells.hashCode(); }

    @Override
    public String toString() {
        return exists() ? "Path" + cells : "Path[no path]";
    }
}
