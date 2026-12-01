package pathfinding.algorithm;

import pathfinding.model.Cell;
import pathfinding.model.Grid;
import pathfinding.model.Path;
import pathfinding.model.PathRequest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Breadth-First Search on an unweighted grid.
 * BFS explores cells in rings of increasing distance, so the first time it
 * reaches the goal it has used the minimum number of steps.
 *
 * All state (queue, parent array) is LOCAL to each call, so one instance can
 * be used by many threads at the same time (thread-safe, stateless).
 */
public class BFSPathFinder implements PathFinder {
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    @Override
    public Path findPath(PathRequest request) {
        Grid grid = request.grid();
        Cell start = request.start();
        Cell goal = request.goal();

        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return Path.empty();
        }

        int rows = grid.getRows();
        int cols = grid.getCols();
        int startId = start.row() * cols + start.col();
        int goalId = goal.row() * cols + goal.col();

        int[] parent = new int[rows * cols];   // parent[id] = cell we came from, -1 = not visited
        Arrays.fill(parent, -1);
        int[] queue = new int[rows * cols];    // each cell enters the queue at most once
        int head = 0;
        int tail = 0;

        queue[tail++] = startId;
        parent[startId] = startId;

        while (head < tail) {
            int id = queue[head++];
            if (id == goalId) {
                return buildPath(parent, startId, goalId, cols);
            }
            int r = id / cols;
            int c = id % cols;
            for (int[] d : DIRECTIONS) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (!grid.isWalkable(nr, nc)) continue;
                int nid = nr * cols + nc;
                if (parent[nid] != -1) continue;   // already visited
                parent[nid] = id;
                queue[tail++] = nid;
            }
        }
        return Path.empty();                       // queue emptied: goal unreachable
    }

    /** Walks backwards goal -> start using the parent array, then reverses. */
    private Path buildPath(int[] parent, int startId, int goalId, int cols) {
        List<Cell> cells = new ArrayList<>();
        int current = goalId;
        while (current != startId) {
            cells.add(new Cell(current / cols, current % cols));
            current = parent[current];
        }
        cells.add(new Cell(startId / cols, startId % cols));
        Collections.reverse(cells);
        return new Path(cells);
    }
}
