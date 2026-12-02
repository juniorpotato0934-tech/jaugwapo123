import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

// Main class. Creates the window and switches between the title screen and the game.
public class HotPotato extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel screens = new JPanel(cards);
    private TitlePanel titlePanel;
    private GamePanel gamePanel;

    public HotPotato() {
        super("Hot Potato");
        titlePanel = new TitlePanel(this);
        gamePanel = new GamePanel(this);

        screens.add(titlePanel, "title");
        screens.add(gamePanel, "game");
        add(screens);

        // make sure the keys work again after pop-ups or switching windows
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                if (gamePanel.isVisible()) gamePanel.requestFocusInWindow();
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    // called by the START button
    public void askNamesAndStart() {
        String name1 = askName(1);
        if (name1 == null) return;   // player pressed Cancel

        String name2 = askName(2);
        if (name2 == null) return;

        cards.show(screens, "game");
        gamePanel.startGame(name1, name2);
        gamePanel.requestFocusInWindow();
    }

    private String askName(int number) {
        String name = JOptionPane.showInputDialog(this,
                "Enter name of Player " + number + " (max 10 letters):",
                "Player " + number, JOptionPane.QUESTION_MESSAGE);
        if (name == null) return null;

        name = name.trim();
        if (name.isEmpty()) name = "Player " + number;
        if (name.length() > 10) name = name.substring(0, 10);
        return name;
    }

    public void showTitle() {
        cards.show(screens, "title");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new HotPotato().setVisible(true);
            }
        });
    }
}
