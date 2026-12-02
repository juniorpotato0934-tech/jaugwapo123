import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

// Title screen: game name, steaming potato and the START button.
public class TitlePanel extends JPanel {

    private BufferedImage canvas = new BufferedImage(GamePanel.WIDTH, GamePanel.HEIGHT,
            BufferedImage.TYPE_INT_RGB);
    private int frame = 0;   // used to animate the steam

    public TitlePanel(final HotPotato window) {
        setPreferredSize(new Dimension(GamePanel.WIDTH * GamePanel.SCALE,
                GamePanel.HEIGHT * GamePanel.SCALE));
        setLayout(null);

        JButton startButton = PixelArt.makeButton("START");
        startButton.setBounds(380, 440, 200, 56);
        startButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                window.askNamesAndStart();
            }
        });
        add(startButton);

        new Timer(120, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame++;
                repaint();
            }
        }).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D c = canvas.createGraphics();

        c.setColor(new Color(43, 30, 58));
        c.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
        c.setColor(new Color(87, 54, 48));
        c.fillRect(0, 138, GamePanel.WIDTH, 42);

        PixelFont.drawCentered(c, "HOT POTATO", GamePanel.WIDTH / 2, 14, 4, new Color(255, 190, 50));

        // plate under the potato
        c.setColor(new Color(200, 200, 215));
        c.fillRect(124, 128, 72, 5);
        c.setColor(new Color(140, 140, 160));
        c.fillRect(134, 133, 52, 3);

        PixelArt.drawSteam(c, 136, 56, frame);
        PixelArt.drawBigPotato(c, 136, 80, 3);

        c.dispose();
        g.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);
    }
}
