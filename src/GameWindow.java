import javax.swing.*;
import java.awt.Dimension;

/**
 * Main application window hosting the MazePanel.
 */
public class GameWindow {

    public GameWindow() {
        JFrame frame = new JFrame("Maze Runner");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 760);
        frame.setMinimumSize(new Dimension(720, 620));
        frame.setLocationRelativeTo(null);

        frame.setContentPane(new MazePanel());
        frame.setVisible(true);
    }
}