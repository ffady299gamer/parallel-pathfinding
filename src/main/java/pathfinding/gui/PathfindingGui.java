package pathfinding.gui;

import pathfinding.algorithm.BFSPathFinder;
import pathfinding.algorithm.PathFinder;
import pathfinding.experiment.GridGenerator;
import pathfinding.model.Cell;
import pathfinding.model.Grid;
import pathfinding.model.Path;
import pathfinding.model.PathRequest;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Bonus: Swing visualization.
 *  - Click a cell            -> toggle wall
 *  - Shift + click           -> move START (green)
 *  - Ctrl  + click           -> move GOAL  (red)
 * The shortest path (blue) is recomputed after every change.
 */
public class PathfindingGui extends JPanel {
    private static final int CELL_SIZE = 20;

    private final PathFinder finder = new BFSPathFinder();
    private final JLabel status = new JLabel(" ");
    private final int rows;
    private final int cols;

    private Grid grid;
    private Cell start;
    private Cell goal;
    private Path path = Path.empty();

    public PathfindingGui(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Grid(rows, cols);
        this.start = new Cell(0, 0);
        this.goal = new Cell(rows - 1, cols - 1);
        setPreferredSize(new Dimension(cols * CELL_SIZE, rows * CELL_SIZE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e);
            }
        });
        recompute();
    }

    private void handleClick(MouseEvent e) {
        Cell clicked = new Cell(e.getY() / CELL_SIZE, e.getX() / CELL_SIZE);
        if (!grid.inBounds(clicked)) return;

        if (e.isShiftDown()) {
            start = clicked;
            grid.setBlocked(clicked.row(), clicked.col(), false);
        } else if (e.isControlDown()) {
            goal = clicked;
            grid.setBlocked(clicked.row(), clicked.col(), false);
        } else if (!clicked.equals(start) && !clicked.equals(goal)) {
            grid.setBlocked(clicked.row(), clicked.col(), !grid.isBlocked(clicked.row(), clicked.col()));
        }
        recompute();
    }

    private void recompute() {
        path = finder.findPath(new PathRequest(grid, start, goal));
        status.setText(path.exists() ? "Shortest path: " + (path.length() - 1) + " steps" : "No path exists");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                g.setColor(grid.isBlocked(r, c) ? Color.DARK_GRAY : Color.WHITE);
                g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
        g.setColor(new Color(100, 170, 255));
        for (Cell cell : path.getCells()) {
            g.fillRect(cell.col() * CELL_SIZE, cell.row() * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
        paintCell(g, start, new Color(40, 180, 70));
        paintCell(g, goal, new Color(220, 50, 50));
        g.setColor(Color.LIGHT_GRAY);
        for (int r = 0; r <= rows; r++) g.drawLine(0, r * CELL_SIZE, cols * CELL_SIZE, r * CELL_SIZE);
        for (int c = 0; c <= cols; c++) g.drawLine(c * CELL_SIZE, 0, c * CELL_SIZE, rows * CELL_SIZE);
    }

    private void paintCell(Graphics g, Cell cell, Color color) {
        g.setColor(color);
        g.fillRect(cell.col() * CELL_SIZE, cell.row() * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    public static void launch(int rows, int cols) {
        SwingUtilities.invokeLater(() -> {
            PathfindingGui panel = new PathfindingGui(rows, cols);

            JButton randomButton = new JButton("Random walls");
            randomButton.addActionListener(e -> {
                panel.grid = GridGenerator.random(rows, cols, 0.25, System.nanoTime());
                panel.grid.setBlocked(panel.start.row(), panel.start.col(), false);
                panel.grid.setBlocked(panel.goal.row(), panel.goal.col(), false);
                panel.recompute();
            });
            JButton clearButton = new JButton("Clear");
            clearButton.addActionListener(e -> {
                panel.grid.clear();
                panel.recompute();
            });

            JPanel toolbar = new JPanel();
            toolbar.add(randomButton);
            toolbar.add(clearButton);
            toolbar.add(panel.status);

            JFrame frame = new JFrame("Pathfinding - BFS shortest path");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(toolbar, BorderLayout.NORTH);
            frame.add(panel, BorderLayout.CENTER);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
