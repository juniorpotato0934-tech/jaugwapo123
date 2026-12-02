import java.awt.Color;
import java.awt.Graphics2D;

// A small 5x7 pixel font so the text also looks pixelated.
public class PixelFont {

    // the characters, in the same order as the SHAPES below
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ\u00d10123456789!?:+\"'.,-_ ";

    // 7 rows per character, 1 means draw a pixel
    private static final String[] SHAPES = {
        "01110 10001 10001 11111 10001 10001 10001",
        "11110 10001 10001 11110 10001 10001 11110",
        "01110 10001 10000 10000 10000 10001 01110",
        "11110 10001 10001 10001 10001 10001 11110",
        "11111 10000 10000 11110 10000 10000 11111",
        "11111 10000 10000 11110 10000 10000 10000",
        "01110 10001 10000 10111 10001 10001 01110",
        "10001 10001 10001 11111 10001 10001 10001",
        "01110 00100 00100 00100 00100 00100 01110",
        "00111 00010 00010 00010 00010 10010 01100",
        "10001 10010 10100 11000 10100 10010 10001",
        "10000 10000 10000 10000 10000 10000 11111",
        "10001 11011 10101 10101 10001 10001 10001",
        "10001 11001 10101 10011 10001 10001 10001",
        "01110 10001 10001 10001 10001 10001 01110",
        "11110 10001 10001 11110 10000 10000 10000",
        "01110 10001 10001 10001 10101 10010 01101",
        "11110 10001 10001 11110 10100 10010 10001",
        "01111 10000 10000 01110 00001 00001 11110",
        "11111 00100 00100 00100 00100 00100 00100",
        "10001 10001 10001 10001 10001 10001 01110",
        "10001 10001 10001 10001 10001 01010 00100",
        "10001 10001 10001 10101 10101 10101 01010",
        "10001 10001 01010 00100 01010 10001 10001",
        "10001 10001 01010 00100 00100 00100 00100",
        "11111 00001 00010 00100 01000 10000 11111",
        "01110 00000 10001 11001 10101 10011 10001",
        "01110 10001 10011 10101 11001 10001 01110",
        "00100 01100 00100 00100 00100 00100 01110",
        "01110 10001 00001 00010 00100 01000 11111",
        "11110 00001 00001 01110 00001 00001 11110",
        "00010 00110 01010 10010 11111 00010 00010",
        "11111 10000 11110 00001 00001 10001 01110",
        "00110 01000 10000 11110 10001 10001 01110",
        "11111 00001 00010 00100 01000 01000 01000",
        "01110 10001 10001 01110 10001 10001 01110",
        "01110 10001 10001 01111 00001 00010 01100",
        "00100 00100 00100 00100 00100 00000 00100",
        "01110 10001 00001 00010 00100 00000 00100",
        "00000 00100 00000 00000 00000 00100 00000",
        "00000 00100 00100 11111 00100 00100 00000",
        "01010 01010 00000 00000 00000 00000 00000",
        "00100 00100 00000 00000 00000 00000 00000",
        "00000 00000 00000 00000 00000 00000 00100",
        "00000 00000 00000 00000 00000 00100 01000",
        "00000 00000 00000 11111 00000 00000 00000",
        "00000 00000 00000 00000 00000 00000 11111",
        "00000 00000 00000 00000 00000 00000 00000"
    };

    public static int widthOf(String text, int size) {
        return text.length() * 6 * size - size;
    }

    // draws text with a black shadow
    public static void draw(Graphics2D g, String text, int x, int y, int size, Color color) {
        drawPlain(g, text, x + 1, y + 1, size, Color.BLACK);
        drawPlain(g, text, x, y, size, color);
    }

    public static void drawCentered(Graphics2D g, String text, int centerX, int y, int size, Color color) {
        draw(g, text, centerX - widthOf(text, size) / 2, y, size, color);
    }

    private static void drawPlain(Graphics2D g, String text, int x, int y, int size, Color color) {
        g.setColor(color);
        text = text.toUpperCase(java.util.Locale.ROOT);
        for (int i = 0; i < text.length(); i++) {
            int index = CHARS.indexOf(text.charAt(i));
            if (index < 0) index = CHARS.indexOf('?');   // unknown character

            String shape = SHAPES[index];
            for (int row = 0; row < 7; row++) {
                for (int col = 0; col < 5; col++) {
                    if (shape.charAt(row * 6 + col) == '1') {
                        g.fillRect(x + i * 6 * size + col * size, y + row * size, size, size);
                    }
                }
            }
        }
    }
}
