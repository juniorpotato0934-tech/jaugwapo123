import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;

// All the pixel drawings of the game. No image files needed.
public class PixelArt {

    // o = outline, b = brown, h = highlight, d = dark spot
    static final String[] POTATO = {
        "....oooooooo....",
        "..oobbbbbbbboo..",
        ".obbhhhbbbbbbbo.",
        ".obhhbbbbbdbbbbo",
        "obhhbbbbbbbbbbbo",
        "obbbbbdbbbbbbbbo",
        "obbbbbbbbbbbdbbo",
        "obbdbbbbbbbbbbbo",
        ".obbbbbbbdbbbbo.",
        ".oobbbbbbbbbboo.",
        "...oooooooooo..."
    };

    public static void drawBigPotato(Graphics2D g, int x, int y, int size) {
        for (int row = 0; row < POTATO.length; row++) {
            for (int col = 0; col < POTATO[row].length(); col++) {
                char pixel = POTATO[row].charAt(col);
                if (pixel == '.') continue;

                if (pixel == 'o') g.setColor(new Color(80, 45, 25));
                else if (pixel == 'b') g.setColor(new Color(196, 137, 72));
                else if (pixel == 'h') g.setColor(new Color(235, 190, 120));
                else g.setColor(new Color(130, 85, 45));

                g.fillRect(x + col * size, y + row * size, size, size);
            }
        }
    }

    // three wavy lines of steam that move upward
    public static void drawSteam(Graphics2D g, int x, int y, int frame) {
        int[] wave = { 0, 1, 2, 1, 0, -1, -2, -1 };
        for (int line = 0; line < 3; line++) {
            for (int i = 0; i < 8; i++) {
                int shift = wave[(i + frame + line * 3) % wave.length];
                g.setColor(new Color(255, 255, 255, 60 + i * 22));
                g.fillRect(x + 9 + line * 13 + shift * 2, y + i * 3 - 2, 3, 3);
            }
        }
    }

    public static void drawSmallPotato(Graphics2D g, Potato p, int frame) {
        int x = (int) p.x;
        int y = (int) p.y;
        boolean flash = p.timer <= 3 && (frame / 6) % 2 == 0;

        g.setColor(new Color(80, 45, 25));
        g.fillRect(x + 1, y, 6, 8);
        g.fillRect(x, y + 1, 8, 6);
        g.setColor(flash ? new Color(255, 70, 40) : new Color(196, 137, 72));
        g.fillRect(x + 1, y + 1, 6, 6);
        g.setColor(new Color(235, 190, 120));
        g.fillRect(x + 2, y + 2, 2, 1);

        // little steam
        g.setColor(Color.WHITE);
        int s = (frame / 8) % 2;
        g.fillRect(x + 2 + s, y - 3, 1, 2);
        g.fillRect(x + 5 - s, y - 5, 1, 2);
    }

    public static void drawPlayer(Graphics2D g, Player p, int frame) {
        // blink while immune
        if (p.isImmune() && (frame / 5) % 2 == 0) {
            g.setColor(Color.CYAN);
            g.drawRect((int) p.x - 2, (int) (p.feet - p.height) - 2, Player.W + 3, p.height + 3);
            return;
        }

        int x = (int) p.x;
        int top = (int) Math.round(p.feet) - p.height;
        boolean ducking = p.height == Player.DUCK_HEIGHT;

        // head
        g.setColor(new Color(245, 200, 160));
        g.fillRect(x + 1, top, 8, ducking ? 5 : 7);
        g.setColor(p.color.darker());
        g.fillRect(x + 1, top, 8, 2);          // hair / cap
        g.setColor(Color.BLACK);
        g.fillRect(x + (p.facing == 1 ? 6 : 2), top + 3, 2, 2);   // eye

        if (ducking) {
            g.setColor(p.color);
            g.fillRect(x, top + 5, 10, 3);
            g.setColor(new Color(40, 40, 60));
            g.fillRect(x, top + 8, 10, 2);
        } else {
            g.setColor(p.color);
            g.fillRect(x, top + 7, 10, 7);
            g.setColor(new Color(40, 40, 60));
            int step = (p.walking && (frame / 6) % 2 == 0) ? 1 : 0;
            g.fillRect(x + 1 - step, top + 14, 3, 4);
            g.fillRect(x + 6 + step, top + 14, 3, 4);
        }

        PixelFont.drawCentered(g, "P" + p.number, x + 5, top - 9, 1, p.color);
    }

    public static void drawBackground(Graphics2D g) {
        g.setColor(new Color(110, 190, 240));
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        g.setColor(Color.WHITE);                // clouds
        int[][] clouds = { { 40, 48 }, { 130, 66 }, { 250, 44 } };
        for (int[] c : clouds) {
            g.fillRect(c[0], c[1], 30, 6);
            g.fillRect(c[0] + 6, c[1] - 4, 16, 4);
        }

        g.setColor(new Color(130, 200, 140));   // hills
        for (int i = 0; i < 5; i++) {
            int x = i * 80 - 20;
            g.fillRect(x, 142, 70, 18);
            g.fillRect(x + 10, 132, 50, 10);
            g.fillRect(x + 22, 124, 26, 8);
        }
    }

    public static void drawBlock(Graphics2D g, Rectangle b, boolean isGround) {
        if (isGround) {
            g.setColor(new Color(130, 85, 50));
            g.fillRect(b.x, b.y, b.width, b.height);
            g.setColor(new Color(70, 165, 60));
            g.fillRect(b.x, b.y, b.width, 4);
            return;
        }
        g.setColor(new Color(90, 55, 30));
        g.fillRect(b.x, b.y, b.width, b.height);

        if (b.height < 10) {                    // plank / platform
            g.setColor(new Color(180, 120, 65));
            g.fillRect(b.x + 1, b.y + 1, b.width - 2, b.height - 2);
        } else {                                // stacked 16x16 crates
            for (int y = b.y; y < b.y + b.height; y += 16) {
                g.setColor(new Color(200, 145, 80));
                g.fillRect(b.x + 1, y + 1, 14, 14);
                g.setColor(new Color(140, 90, 45));
                for (int i = 3; i < 13; i++) g.fillRect(b.x + i, y + i, 2, 2);
            }
        }
    }

    public static void drawBush(Graphics2D g, int x, int bottom) {
        g.setColor(new Color(35, 120, 50));
        g.fillRect(x, bottom - 12, 28, 12);
        g.fillRect(x + 3, bottom - 19, 22, 7);
        g.fillRect(x + 8, bottom - 23, 12, 4);
        g.setColor(new Color(60, 155, 65));
        g.fillRect(x + 6, bottom - 17, 5, 3);
        g.fillRect(x + 17, bottom - 10, 5, 3);
        g.fillRect(x + 4, bottom - 7, 4, 3);
    }

    public static void drawExplosion(Graphics2D g, double x, double y, double time) {
        if (time > 0.9) return;
        int r = (int) (8 + time * 70);
        Color[] colors = { new Color(255, 80, 30), new Color(255, 170, 30), new Color(255, 240, 130) };
        for (int i = 0; i < 3; i++) {
            int s = r - i * r / 4;
            g.setColor(colors[i]);
            g.fillRect((int) x - s / 2, (int) y - s / 4, s, s / 2);
            g.fillRect((int) x - s / 4, (int) y - s / 2, s / 2, s);
        }
    }

    public static void drawBox(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, w, h);
        g.setColor(new Color(35, 25, 50));
        g.fillRect(x + 2, y + 2, w - 4, h - 4);
    }

    public static JButton makeButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(getModel().isRollover() ? new Color(255, 190, 50) : new Color(235, 140, 35));
                g.fillRect(0, 0, getWidth(), getHeight());
                PixelFont.drawCentered((Graphics2D) g, getText(), getWidth() / 2,
                        (getHeight() - 21) / 2, 3, Color.WHITE);
            }
        };
        button.setBorder(BorderFactory.createLineBorder(new Color(80, 45, 25), 4));
        button.setFocusable(false);   // so game keys cannot press the button
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
