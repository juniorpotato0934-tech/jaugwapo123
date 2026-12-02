import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

// The game screen: game rules, controls and drawing.
public class GamePanel extends JPanel {

    // the game is drawn small then stretched, so it looks pixelated
    static final int WIDTH = 320;
    static final int HEIGHT = 180;
    static final int SCALE = 3;
    static final int GROUND_Y = 160;

    static final double IMMUNE_SECONDS = 3.0;
    static final double PICK_SECONDS = 3.0;
    static final double EXPLODE_SECONDS = 1.8;
    static final double CATCH_DELAY = 0.3;   // wait before you can throw again

    static final String[] TAUNTS = { "you suck", "get better", "bobo ampota", "ano yun???" };

    enum State { PICKING, PLAYING, EXPLODING, GAME_OVER }

    // solid objects: {x, y, width, height}
    final Rectangle ground = new Rectangle(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);
    final Rectangle[] blocks = {
        ground,
        new Rectangle(60, 144, 16, 16),    // left crate
        new Rectangle(96, 139, 34, 7),     // low plank (duck under it)
        new Rectangle(152, 128, 16, 32),   // tall crates in the middle
        new Rectangle(244, 144, 16, 16),   // right crate
        new Rectangle(8, 112, 40, 6),      // left platform
        new Rectangle(188, 112, 44, 6)     // right platform
    };

    // Player 2 (WASD) starts on the left, Player 1 (arrows) starts on the right
    Player p1 = new Player(1, new Color(70, 130, 240), 292, -1);
    Player p2 = new Player(2, new Color(230, 70, 80), 8, 1);
    Potato potato = new Potato();

    State state = State.PICKING;
    double stateTime;      // seconds spent in the current state
    Player picked;         // result of the random picker
    Player winner;         // null means draw
    String taunt = "";
    String message = "";
    double messageTime;
    double catchDelay;
    private double boomX, boomY;
    private boolean immuneAfterPick;
    private boolean pass1Held, pass2Held;

    private Random random = new Random();
    private BufferedImage canvas = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private Timer loop;
    private long lastTime;
    private int frame;

    private HotPotato window;
    private JButton againButton;
    private JButton menuButton;

    public GamePanel(HotPotato window) {
        this.window = window;
        setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));
        setLayout(null);
        setFocusable(true);
        makeButtons();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode(), e.getKeyLocation(), true);
            }
            @Override
            public void keyReleased(KeyEvent e) {
                handleKey(e.getKeyCode(), e.getKeyLocation(), false);
            }
        });

        // clicking the game also gives it the keyboard
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                p1.releaseKeys();
                p2.releaseKeys();
                pass1Held = pass2Held = false;
            }
        });

        loop = new Timer(15, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                long now = System.nanoTime();
                double dt = (now - lastTime) / 1000000000.0;
                lastTime = now;
                update(Math.min(dt, 0.033));
                repaint();
            }
        });
    }

    private void makeButtons() {
        againButton = PixelArt.makeButton("PLAY AGAIN");
        againButton.setBounds(240, 400, 220, 52);
        againButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startGame(p1.name, p2.name);
                requestFocusInWindow();
            }
        });

        menuButton = PixelArt.makeButton("MAIN MENU");
        menuButton.setBounds(500, 400, 220, 52);
        menuButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                goToMenu();
            }
        });

        add(againButton);
        add(menuButton);
    }

    public void startGame(String name1, String name2) {
        p1.name = name1;
        p2.name = name2;
        p1.lives = Player.MAX_LIVES;
        p2.lives = Player.MAX_LIVES;
        p1.releaseKeys();
        p2.releaseKeys();
        pass1Held = pass2Held = false;
        p1.respawn();
        p2.respawn();
        againButton.setVisible(false);
        menuButton.setVisible(false);
        startPicking(false);
        lastTime = System.nanoTime();
        loop.start();
    }

    private void goToMenu() {
        loop.stop();
        window.showTitle();
    }

    // random picker that decides who gets the potato first
    private void startPicking(boolean giveImmunity) {
        state = State.PICKING;
        stateTime = 0;
        message = "";
        messageTime = 0;
        immuneAfterPick = giveImmunity;
        picked = random.nextBoolean() ? p1 : p2;
        potato.holder = null;
    }

    private Player other(Player p) {
        return (p == p1) ? p2 : p1;
    }

    // ---------------- game logic ----------------

    void update(double dt) {
        frame++;
        stateTime += dt;
        if (messageTime > 0) messageTime -= dt;

        if (state == State.PICKING) {
            if (stateTime >= PICK_SECONDS) {
                state = State.PLAYING;
                potato.giveTo(picked);
                catchDelay = 0;
                if (immuneAfterPick) {
                    p1.immuneTime = IMMUNE_SECONDS;
                    p2.immuneTime = IMMUNE_SECONDS;
                }
            }
        } else if (state == State.PLAYING) {
            updatePlaying(dt);
        } else if (state == State.EXPLODING) {
            if (stateTime >= EXPLODE_SECONDS) endRound();
        }
    }

    private void updatePlaying(double dt) {
        p1.update(dt, blocks);
        p2.update(dt, blocks);
        if (catchDelay > 0) catchDelay -= dt;
        potato.timer -= dt;

        if (potato.holder != null) {
            potato.followHolder();
        } else {
            potato.fly(dt, blocks);
        }

        if (potato.timer <= 0) {
            explode();
            return;
        }

        // only the other player can catch or pick up the potato
        if (potato.holder == null) {
            Player receiver = other(potato.thrower);
            if (!receiver.isImmune() && receiver.getBounds().intersects(potato.getBounds())) {
                if (potato.dropped) {
                    // picked up from the floor: the countdown does NOT reset
                    potato.holder = receiver;
                    potato.followHolder();
                    showMessage("PICKED UP! NO RESET!");
                } else {
                    potato.giveTo(receiver);
                    showMessage("NICE CATCH!");
                }
                catchDelay = CATCH_DELAY;
            }
        }
    }

    void tryThrow(Player p) {
        if (state != State.PLAYING || potato.holder != p || catchDelay > 0) return;

        if (other(p).isImmune()) {
            showMessage("P" + other(p).number + " IS IMMUNE!");
            return;
        }
        potato.throwIt();
    }

    private void explode() {
        boomX = potato.x + Potato.SIZE / 2;
        boomY = potato.y + Potato.SIZE / 2;

        if (potato.holder != null) {
            kill(potato.holder);
            showMessage(potato.holder.name + " EXPLODED!");
        } else {
            // nobody was holding it, so everyone dies
            kill(p1);
            kill(p2);
            showMessage("DRAW! EVERYBODY EXPLODED!");
        }
        messageTime = EXPLODE_SECONDS;
        potato.holder = null;
        state = State.EXPLODING;
        stateTime = 0;
    }

    private void kill(Player p) {
        if (p.isImmune()) return;
        p.lives--;
        p.alive = false;
    }

    private void endRound() {
        if (p1.lives <= 0 || p2.lives <= 0) {
            gameOver();
            return;
        }

        boolean p1Died = !p1.alive;
        boolean p2Died = !p2.alive;
        message = "";
        messageTime = 0;

        if (p1Died && p2Died) {
            p1.respawn();
            p2.respawn();
            startPicking(true);
        } else {
            Player loser = p1Died ? p1 : p2;
            loser.respawn();
            loser.immuneTime = IMMUNE_SECONDS;
            potato.giveTo(other(loser));   // survivor gets the potato
            catchDelay = 0;
            state = State.PLAYING;
            stateTime = 0;
        }
    }

    private void gameOver() {
        state = State.GAME_OVER;
        if (p1.lives <= 0 && p2.lives <= 0) {
            winner = null;
        } else {
            winner = (p1.lives > 0) ? p1 : p2;
        }
        taunt = TAUNTS[random.nextInt(TAUNTS.length)];
        againButton.setVisible(true);
        menuButton.setVisible(true);
    }

    private void showMessage(String text) {
        message = text;
        messageTime = 1.2;
    }

    // ---------------- controls ----------------

    void handleKey(int key, int location, boolean pressed) {
        // Player 1: arrow keys
        if (key == KeyEvent.VK_LEFT) p1.left = pressed;
        if (key == KeyEvent.VK_RIGHT) p1.right = pressed;
        if (key == KeyEvent.VK_UP) p1.up = pressed;
        if (key == KeyEvent.VK_DOWN) p1.down = pressed;

        // Player 2: WASD
        if (key == KeyEvent.VK_A) p2.left = pressed;
        if (key == KeyEvent.VK_D) p2.right = pressed;
        if (key == KeyEvent.VK_W) p2.up = pressed;
        if (key == KeyEvent.VK_S) p2.down = pressed;

        // Numpad 1 (also works with NumLock off, or the top row 1 for laptops)
        boolean isPass1 = key == KeyEvent.VK_NUMPAD1 || key == KeyEvent.VK_1
                || (key == KeyEvent.VK_END && location == KeyEvent.KEY_LOCATION_NUMPAD);
        if (isPass1) {
            if (pressed && !pass1Held) tryThrow(p1);
            pass1Held = pressed;
        }
        if (key == KeyEvent.VK_F) {
            if (pressed && !pass2Held) tryThrow(p2);
            pass2Held = pressed;
        }

        if (key == KeyEvent.VK_ESCAPE && pressed) goToMenu();
    }

    // ---------------- drawing ----------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D c = canvas.createGraphics();

        PixelArt.drawBackground(c);
        for (Rectangle b : blocks) {
            PixelArt.drawBlock(c, b, b == ground);
        }

        if (p1.alive) PixelArt.drawPlayer(c, p1, frame);
        if (p2.alive) PixelArt.drawPlayer(c, p2, frame);
        if (state == State.PLAYING) PixelArt.drawSmallPotato(c, potato, frame);

        // bushes are drawn last so players can hide behind them
        PixelArt.drawBush(c, 22, GROUND_Y);
        PixelArt.drawBush(c, 268, GROUND_Y);
        PixelArt.drawBush(c, 196, 112);

        if (state == State.PLAYING) drawCountdown(c);
        if (state == State.EXPLODING) PixelArt.drawExplosion(c, boomX, boomY, stateTime);

        drawHud(c);
        if (state == State.PICKING) drawPicker(c);
        if (state == State.GAME_OVER) drawGameOver(c);
        else if (messageTime > 0) {
            PixelFont.drawCentered(c, message, WIDTH / 2, 40, 1, Color.WHITE);
        }

        c.dispose();
        g.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);
    }

    private void drawCountdown(Graphics2D c) {
        int seconds = (int) Math.ceil(potato.timer);
        Color color = potato.timer <= 3 ? new Color(255, 60, 40) : Color.WHITE;

        // number above the potato
        PixelFont.drawCentered(c, "" + seconds, (int) potato.x + 4, (int) potato.y - 22, 1, color);
        // big number at the top of the screen
        PixelFont.drawCentered(c, "" + seconds, WIDTH / 2, 6, 3, color);
    }

    private void drawHud(Graphics2D c) {
        drawPlayerInfo(c, p2, 4);                  // left side
        drawPlayerInfo(c, p1, WIDTH - 4 - 66);     // right side

        PixelFont.drawCentered(c, "P2: WASD + F", 60, 169, 1, Color.WHITE);
        PixelFont.drawCentered(c, "P1: ARROWS + NUM1", 250, 169, 1, Color.WHITE);
    }

    private void drawPlayerInfo(Graphics2D c, Player p, int x) {
        PixelFont.draw(c, "P" + p.number + " " + p.name, x, 4, 1, p.color);

        // 3 health bars
        for (int i = 0; i < Player.MAX_LIVES; i++) {
            c.setColor(Color.BLACK);
            c.fillRect(x + i * 20, 14, 18, 7);
            c.setColor(i < p.lives ? new Color(80, 220, 90) : new Color(90, 90, 90));
            c.fillRect(x + i * 20 + 1, 15, 16, 5);
        }
        if (p.isImmune()) {
            PixelFont.draw(c, "IMMUNE " + (int) Math.ceil(p.immuneTime), x, 24, 1, Color.CYAN);
        }
    }

    private void drawPicker(Graphics2D c) {
        PixelArt.drawBox(c, 80, 50, 160, 66);
        PixelFont.drawCentered(c, "WHO GETS IT?", WIDTH / 2, 58, 1, Color.WHITE);

        Player showing;
        boolean done = stateTime >= PICK_SECONDS - 1.0;
        if (done) {
            showing = picked;
        } else {
            // switches between the players, slower and slower
            int step = (int) (Math.sqrt(stateTime) * 12);
            showing = (step % 2 == 0) ? p1 : p2;
        }
        PixelFont.drawCentered(c, "PLAYER " + showing.number, WIDTH / 2, 74, 2, showing.color);
        PixelFont.drawCentered(c, showing.name, WIDTH / 2, 94, 1, showing.color);
        if (done) {
            PixelFont.drawCentered(c, "GETS THE POTATO!", WIDTH / 2, 105, 1, Color.ORANGE);
        }
    }

    private void drawGameOver(Graphics2D c) {
        PixelArt.drawBox(c, 40, 36, 240, 122);
        if (winner == null) {
            PixelFont.drawCentered(c, "DRAW!", WIDTH / 2, 52, 4, Color.ORANGE);
            PixelFont.drawCentered(c, "BOTH PLAYERS EXPLODED", WIDTH / 2, 98, 1, Color.WHITE);
        } else {
            PixelFont.drawCentered(c, "PLAYER " + winner.number, WIDTH / 2, 46, 3, winner.color);
            PixelFont.drawCentered(c, winner.name + " WINS!", WIDTH / 2, 76, 2, Color.WHITE);
            PixelFont.drawCentered(c, "\"" + taunt + "\"", WIDTH / 2, 104, 2, Color.ORANGE);
        }
    }
}
