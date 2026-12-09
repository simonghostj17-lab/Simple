import java.util.Random;

/**
 * Holds the 2D maze grid and generates a random solvable maze
 * using simple nested loops (Binary Tree carving, no BFS/DFS).
 */
public class Maze {

    private final int rows;
    private final int cols;
    private final Cell[][] grid;
    private final Random random;

    public Maze(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.random = new Random();
        this.grid = new Cell[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Cell(r, c);
            }
        }
        generate();
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    /**
     * Connects every cell to either its top or left neighbor at random.
     * This guarantees a path exists from any cell to (0, 0) and to the goal.
     */
    private void generate() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == 0 && c == 0) {
                    continue;
                }
                if (r == 0) {
                    Cell.removeWallBetween(grid[r][c], grid[r][c - 1]);
                } else if (c == 0) {
                    Cell.removeWallBetween(grid[r][c], grid[r - 1][c]);
                } else if (random.nextBoolean()) {
                    Cell.removeWallBetween(grid[r][c], grid[r - 1][c]);
                } else {
                    Cell.removeWallBetween(grid[r][c], grid[r][c - 1]);
                }
            }
        }
    }

    /**
     * Checks whether a move by (dRow, dCol) from (row, col) is inside bounds
     * and not blocked by a wall.
     */
    public boolean canMove(int row, int col, int dRow, int dCol) {
        int nextRow = row + dRow;
        int nextCol = col + dCol;

        if (nextRow < 0 || nextRow >= rows || nextCol < 0 || nextCol >= cols) {
            return false;
        }

        Cell current = grid[row][col];
        if (dRow == -1) return !current.hasTopWall();
        if (dRow == 1)  return !current.hasBottomWall();
        if (dCol == -1) return !current.hasLeftWall();
        if (dCol == 1)  return !current.hasRightWall();
        return false;
    }
}