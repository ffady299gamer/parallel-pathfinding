package pathfinding.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The map: a 2D grid where each cell is either walkable or blocked.
 * After construction it is only READ by the path finders, so many threads
 * can share one Grid safely without locks.
 */
public class Grid {
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final int rows;
    private final int cols;
    private final boolean[][] blocked;

    public Grid(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Grid size must be positive");
        }
        this.rows = rows;
        this.cols = cols;
        this.blocked = new boolean[rows][cols];
    }

    public int getRows() { return rows; }

    public int getCols() { return cols; }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public boolean inBounds(Cell c) {
        return inBounds(c.row(), c.col());
    }

    public void setBlocked(int row, int col, boolean value) {
        if (!inBounds(row, col)) {
            throw new IndexOutOfBoundsException("Cell (" + row + "," + col + ") is outside the grid");
        }
        blocked[row][col] = value;
    }

    public boolean isBlocked(int row, int col) {
        return !inBounds(row, col) || blocked[row][col];
    }

    public boolean isWalkable(int row, int col) {
        return inBounds(row, col) && !blocked[row][col];
    }

    public boolean isWalkable(Cell c) {
        return isWalkable(c.row(), c.col());
    }

    /** Removes every wall. */
    public void clear() {
        for (boolean[] line : blocked) {
            java.util.Arrays.fill(line, false);
        }
    }

    public int walkableCount() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!blocked[r][c]) count++;
            }
        }
        return count;
    }

    /** Walkable neighbours (up, down, left, right). */
    public List<Cell> neighbors(Cell c) {
        List<Cell> result = new ArrayList<>(4);
        for (int[] d : DIRECTIONS) {
            int nr = c.row() + d[0];
            int nc = c.col() + d[1];
            if (isWalkable(nr, nc)) {
                result.add(new Cell(nr, nc));
            }
        }
        return result;
    }
}
