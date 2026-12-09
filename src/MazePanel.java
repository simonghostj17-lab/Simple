import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Main game panel that renders the maze, player, HUD, and handles keyboard controls.
 */
public class MazePanel extends JPanel {

    private static final int PADDING = 24;
    private static final int HUD_HEIGHT = 86;

    // Color palette
    private static final Color BG_COLOR = new Color(24, 28, 43);
    private static final Color HUD_COLOR = new Color(18, 21, 33);
    private static final Color CELL_COLOR = new Color(34, 40, 62);
    private static final Color TRAIL_COLOR = new Color(48, 62, 94);
    private static final Color WALL_COLOR = new Color(99, 179, 237);
    private static final Color PLAYER_COLOR = new Color(72, 224, 138);
    private static final Color GOAL_COLOR = new Color(245, 101, 101);
    private static final Color TEXT_COLOR = new Color(242, 245, 250);
    private static final Color MUTED_TEXT = new Color(160, 174, 192);

    private Maze maze;
    private Player player;
    private boolean[][] visitedTrail;

    private int level = 1;
    private int gridSize = 8;
    private int totalScore = 0;
    private int secondsPassed = 0;
    private boolean levelWon = false;

    private final Timer gameTimer;
    private final JLabel statusLabel;

    public MazePanel() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);
        setFocusable(true);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        add(buildTopBar(), BorderLayout.NORTH);

        gameTimer = new Timer(1000, e -> {
            if (!levelWon) {
                secondsPassed++;
                updateStatusText();
            }
        });

        setupKeyBindings();
        startLevel(1, 8, false);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(10, 6));
        topBar.setBackground(HUD_COLOR);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        topBar.setPreferredSize(new Dimension(0, HUD_HEIGHT));

        JLabel title = new JLabel("MAZE RUNNER");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(PLAYER_COLOR);

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(TEXT_COLOR);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);

        buttonPanel.add(createHudButton("Easy (8x8)", e -> startLevel(1, 8, true)));
        buttonPanel.add(createHudButton("Medium (12x12)", e -> startLevel(1, 12, true)));
        buttonPanel.add(createHudButton("Hard (16x16)", e -> startLevel(1, 16, true)));
        buttonPanel.add(createHudButton("New Maze [R]", e -> startLevel(level, gridSize, false)));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(statusLabel, BorderLayout.CENTER);
        topBar.add(buttonPanel, BorderLayout.EAST);

        return topBar;
    }

    private JButton createHudButton(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setFocusable(false); // Prevents buttons from stealing keyboard focus
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(new Color(45, 55, 82));
        button.setForeground(TEXT_COLOR);
        button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        button.addActionListener(action);
        return button;
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        bindMove(im, am, KeyEvent.VK_UP, "up", -1, 0);
        bindMove(im, am, KeyEvent.VK_W, "wUp", -1, 0);
        bindMove(im, am, KeyEvent.VK_DOWN, "down", 1, 0);
        bindMove(im, am, KeyEvent.VK_S, "sDown", 1, 0);
        bindMove(im, am, KeyEvent.VK_LEFT, "left", 0, -1);
        bindMove(im, am, KeyEvent.VK_A, "aLeft", 0, -1);
        bindMove(im, am, KeyEvent.VK_RIGHT, "right", 0, 1);
        bindMove(im, am, KeyEvent.VK_D, "dRight", 0, 1);

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");
        am.put("restart", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startLevel(level, gridSize, false);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "nextLevel");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "nextLevel");
        am.put("nextLevel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (levelWon) {
                    int nextSize = Math.min(20, gridSize + 2);
                    startLevel(level + 1, nextSize, false);
                }
            }
        });
    }

    private void bindMove(InputMap im, ActionMap am, int keyCode, String name, int dRow, int dCol) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0), name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMove(dRow, dCol);
            }
        });
    }

    private void startLevel(int newLevel, int newSize, boolean resetScore) {
        gameTimer.stop();

        this.level = newLevel;
        this.gridSize = newSize;
        if (resetScore) {
            this.totalScore = 0;
        }

        this.maze = new Maze(gridSize, gridSize);
        this.player = new Player(0, 0);
        this.visitedTrail = new boolean[gridSize][gridSize];
        this.visitedTrail[0][0] = true;

        this.secondsPassed = 0;
        this.levelWon = false;

        updateStatusText();
        gameTimer.start();
        repaint();
    }

    private void handleMove(int dRow, int dCol) {
        if (levelWon) {
            return;
        }

        if (maze.canMove(player.getRow(), player.getCol(), dRow, dCol)) {
            player.move(dRow, dCol);
            visitedTrail[player.getRow()][player.getCol()] = true;

            if (player.getRow() == gridSize - 1 && player.getCol() == gridSize - 1) {
                levelWon = true;
                gameTimer.stop();
                int levelPoints = Math.max(100, (gridSize * 50) - (secondsPassed * 5) - player.getSteps());
                totalScore += levelPoints;
            }
            updateStatusText();
            repaint();
        }
    }

    private void updateStatusText() {
        int mins = secondsPassed / 60;
        int secs = secondsPassed % 60;
        statusLabel.setText(String.format(
                "Level: %d  |  Time: %02d:%02d  |  Steps: %d  |  Score: %d",
                level, mins, secs, player.getSteps(), totalScore
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int availWidth = getWidth() - (PADDING * 2);
        int availHeight = getHeight() - HUD_HEIGHT - (PADDING * 2);
        int cellSize = Math.max(8, Math.min(availWidth / gridSize, availHeight / gridSize));

        int mazeWidth = cellSize * gridSize;
        int mazeHeight = cellSize * gridSize;
        int startX = (getWidth() - mazeWidth) / 2;
        int startY = HUD_HEIGHT + (getHeight() - HUD_HEIGHT - mazeHeight) / 2;

        drawCells(g2d, startX, startY, cellSize);
        drawGoal(g2d, startX, startY, cellSize);
        drawPlayer(g2d, startX, startY, cellSize);
        drawWalls(g2d, startX, startY, cellSize);
        drawFooterHint(g2d);

        if (levelWon) {
            drawWinOverlay(g2d);
        }
    }

    private void drawCells(Graphics2D g2d, int startX, int startY, int cellSize) {
        for (int r = 0; r < gridSize; r++) {
            for (int c = 0; c < gridSize; c++) {
                int x = startX + c * cellSize;
                int y = startY + r * cellSize;
                g2d.setColor(visitedTrail[r][c] ? TRAIL_COLOR : CELL_COLOR);
                g2d.fillRect(x, y, cellSize, cellSize);
            }
        }
    }

    private void drawGoal(Graphics2D g2d, int startX, int startY, int cellSize) {
        int gap = Math.max(3, cellSize / 6);
        int x = startX + (gridSize - 1) * cellSize + gap;
        int y = startY + (gridSize - 1) * cellSize + gap;
        int size = cellSize - gap * 2;

        g2d.setColor(GOAL_COLOR);
        g2d.fillRoundRect(x, y, size, size, 10, 10);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, cellSize / 2)));
        FontMetrics fm = g2d.getFontMetrics();
        int tx = x + (size - fm.stringWidth("E")) / 2;
        int ty = y + (size + fm.getAscent() - fm.getDescent()) / 2;
        g2d.drawString("E", tx, ty);
    }

    private void drawPlayer(Graphics2D g2d, int startX, int startY, int cellSize) {
        int gap = Math.max(3, cellSize / 5);
        int x = startX + player.getCol() * cellSize + gap;
        int y = startY + player.getRow() * cellSize + gap;
        int size = cellSize - gap * 2;

        g2d.setColor(PLAYER_COLOR);
        g2d.fillOval(x, y, size, size);
    }

    private void drawWalls(Graphics2D g2d, int startX, int startY, int cellSize) {
        g2d.setColor(WALL_COLOR);
        g2d.setStroke(new BasicStroke(Math.max(2, cellSize / 14f)));

        for (int r = 0; r < gridSize; r++) {
            for (int c = 0; c < gridSize; c++) {
                Cell cell = maze.getCell(r, c);
                int x = startX + c * cellSize;
                int y = startY + r * cellSize;

                if (cell.hasTopWall())    g2d.drawLine(x, y, x + cellSize, y);
                if (cell.hasBottomWall()) g2d.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
                if (cell.hasLeftWall())   g2d.drawLine(x, y, x, y + cellSize);
                if (cell.hasRightWall())  g2d.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
            }
        }
    }

    private void drawFooterHint(Graphics2D g2d) {
        g2d.setColor(MUTED_TEXT);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String hint = "Move: Arrow Keys or W A S D   |   New Maze: R";
        int width = g2d.getFontMetrics().stringWidth(hint);
        g2d.drawString(hint, (getWidth() - width) / 2, getHeight() - 8);
    }

    private void drawWinOverlay(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 170));
        g2d.fillRect(0, HUD_HEIGHT, getWidth(), getHeight() - HUD_HEIGHT);

        int centerY = HUD_HEIGHT + (getHeight() - HUD_HEIGHT) / 2;

        g2d.setColor(PLAYER_COLOR);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 42));
        String title = "LEVEL " + level + " CLEARED!";
        int titleW = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleW) / 2, centerY - 30);

        g2d.setColor(TEXT_COLOR);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 20));
        String stats = String.format("Time: %02d:%02d   |   Steps: %d   |   Total Score: %d",
                secondsPassed / 60, secondsPassed % 60, player.getSteps(), totalScore);
        int statsW = g2d.getFontMetrics().stringWidth(stats);
        g2d.drawString(stats, (getWidth() - statsW) / 2, centerY + 15);

        g2d.setColor(MUTED_TEXT);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        String nextHint = "Press SPACE or ENTER for Next Level   |   Press R to Replay";
        int hintW = g2d.getFontMetrics().stringWidth(nextHint);
        g2d.drawString(nextHint, (getWidth() - hintW) / 2, centerY + 58);
    }
}