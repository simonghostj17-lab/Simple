/**
 * Represents a single cell in the maze grid.
 * Each cell starts with all four walls closed.
 */
public class Cell {

    private final int row;
    private final int col;

    private boolean topWall = true;
    private boolean bottomWall = true;
    private boolean leftWall = true;
    private boolean rightWall = true;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public boolean hasTopWall() { return topWall; }
    public boolean hasBottomWall() { return bottomWall; }
    public boolean hasLeftWall() { return leftWall; }
    public boolean hasRightWall() { return rightWall; }

    /**
     * Opens the shared wall between two adjacent cells.
     */
    public static void removeWallBetween(Cell first, Cell second) {
        int rowDiff = first.row - second.row;
        int colDiff = first.col - second.col;

        if (rowDiff == 1) {
            first.topWall = false;
            second.bottomWall = false;
        } else if (rowDiff == -1) {
            first.bottomWall = false;
            second.topWall = false;
        } else if (colDiff == 1) {
            first.leftWall = false;
            second.rightWall = false;
        } else if (colDiff == -1) {
            first.rightWall = false;
            second.leftWall = false;
        }
    }
}