import javax.swing.*;
import java.awt.*;

/**
 * TetrisGame - Entry point & controller navigasi antar layar
 *
 * Menggunakan CardLayout untuk switch antara:
 *   - MainMenuPanel (menu utama)
 *   - GamePanel     (gameplay)
 *
 * Konsep OOP: Composition (memegang referensi ke panel-panel)
 */
public class TetrisGame {

    private static final String CARD_MENU = "MENU";
    private static final String CARD_GAME = "GAME";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // ---- Shared managers ----
            LeaderboardManager leaderboard = new LeaderboardManager();
            SettingsManager    settings    = new SettingsManager();

            // ---- Frame ----
            JFrame frame = new JFrame("Tetris - PBO Assignment");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            // ---- CardLayout container ----
            CardLayout cardLayout = new CardLayout();
            JPanel     container  = new JPanel(cardLayout);

            // ---- Panel-panel ----
            MainMenuPanel menuPanel = new MainMenuPanel(frame, leaderboard, settings);
            GamePanel     gamePanel = new GamePanel(settings, leaderboard);

            container.add(menuPanel, CARD_MENU);
            container.add(gamePanel, CARD_GAME);

            // ---- Navigasi: Menu -> Game ----
            menuPanel.setOnStartGame(() -> {
                cardLayout.show(container, CARD_GAME);
                gamePanel.startGame();
                gamePanel.requestFocusInWindow();
            });

            // ---- Navigasi: Game -> Menu ----
            gamePanel.setOnBackToMenu(() -> {
                cardLayout.show(container, CARD_MENU);
                menuPanel.requestFocusInWindow();
            });

            frame.add(container);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // Mulai di menu
            menuPanel.requestFocusInWindow();
        });
    }
}
