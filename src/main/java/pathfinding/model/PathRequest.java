package pathfinding.model;

/** One independent job: find a shortest path from start to goal on a grid. */
public record PathRequest(Grid grid, Cell start, Cell goal) {
}
