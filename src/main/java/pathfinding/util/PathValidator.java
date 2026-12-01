package pathfinding.util;

import pathfinding.model.Cell;
import pathfinding.model.Grid;
import pathfinding.model.Path;
import pathfinding.model.PathRequest;

import java.util.List;

/** Independent correctness check: is this a legal path for the request? */
public final class PathValidator {
    private PathValidator() { }

    /**
     * A valid path: starts at start, ends at goal, never enters a wall or leaves the grid,
     * and every step moves exactly one cell up/down/left/right.
     * (An empty path is NOT valid; "unreachable" is checked separately.)
     */
    public static boolean isValid(PathRequest request, Path path) {
        if (!path.exists()) return false;
        List<Cell> cells = path.getCells();
        Grid grid = request.grid();

        if (!cells.get(0).equals(request.start())) return false;
        if (!cells.get(cells.size() - 1).equals(request.goal())) return false;

        for (int i = 0; i < cells.size(); i++) {
            Cell current = cells.get(i);
            if (!grid.isWalkable(current)) return false;
            if (i > 0) {
                Cell prev = cells.get(i - 1);
                int distance = Math.abs(current.row() - prev.row()) + Math.abs(current.col() - prev.col());
                if (distance != 1) return false;
            }
        }
        return true;
    }
}
