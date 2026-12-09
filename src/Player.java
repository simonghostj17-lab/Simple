/**
 * Tracks the player's current grid position and step count.
 */
public class Player {

    private int row;
    private int col;
    private int steps;

    public Player(int startRow, int startCol) {
        reset(startRow, startCol);
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getSteps() { return steps; }

    /**
     * Moves the player by (dRow, dCol) and increments the step counter.
     */
    public void move(int dRow, int dCol) {
        row += dRow;
        col += dCol;
        steps++;
    }

    public void reset(int startRow, int startCol) {
        this.row = startRow;
        this.col = startCol;
        this.steps = 0;
    }
}