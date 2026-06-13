import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    public static final int WIDTH = 900;
    public static final int HEIGHT = 500;

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GamePanel gamePanel;
    private HomePanel homePanel;
    private SettingsPanel settingsPanel;

    public GameWindow() {
        setTitle("Sword Hero");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        homePanel = new HomePanel(this);
        settingsPanel = new SettingsPanel(this);
        gamePanel = new GamePanel(this);

        mainPanel.add(homePanel, "HOME");
        mainPanel.add(settingsPanel, "SETTINGS");
        mainPanel.add(gamePanel, "GAME");

        add(mainPanel);
        showHome();
    }

    public void showHome() {
        cardLayout.show(mainPanel, "HOME");
        if (gamePanel != null) gamePanel.stopGame();
    }

    public void showSettings() {
        cardLayout.show(mainPanel, "SETTINGS");
    }

    public void startGame() {
        gamePanel.startGame();
        cardLayout.show(mainPanel, "GAME");
        gamePanel.requestFocusInWindow();
    }

    public GamePanel getGamePanel() { return gamePanel; }
}
