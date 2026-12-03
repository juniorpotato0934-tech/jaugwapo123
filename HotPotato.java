/*
 * ============================================================================
 *  HOT POTATO  -  2 player pixel game made with Java Swing (ONE FILE)
 * ============================================================================
 *  HOW TO RUN (needs JDK 8 or newer)
 *      javac HotPotato.java
 *      java HotPotato
 *  (NetBeans / Eclipse / IntelliJ: make a project, paste this file, run it)
 *
 *  CONTROLS               Player 1 (right side)     Player 2 (left side)
 *      Move               Left / Right arrows       A / D
 *      Jump               Up arrow                  W
 *      Duck               Down arrow                S
 *      Pass (throw)       Numpad 1                  F
 *      Esc                back to the main menu
 *
 *  RULES
 *   - A random picker chooses who gets the potato first.
 *   - Every round the bomb gets a random time (5 to 30 seconds). The time is
 *     shown for 2 seconds before the round starts, then it is hidden.
 *   - Passing = throwing the potato to where you are facing.
 *     Either player can catch it or pick it up from the floor.
 *     The timer NEVER resets when somebody catches it.
 *   - Explodes in someone's hands  -> that player loses 1 bar.
 *     Explodes on the floor        -> BOTH players lose 1 bar (big explosion).
 *   - After dying you respawn with 3 seconds of immunity and the potato goes
 *     to the other player.
 *   - Each player has 3 bars. Lose all of them and the other player wins.
 *
 *  CLASSES IN THIS FILE (top to bottom)
 *      1. HotPotato  - the window. Starts the program, asks for the names.
 *      2. TitlePanel - title screen (game name, steaming potato, START button).
 *      3. Player     - one player: position, movement, lives, immunity.
 *      4. GamePanel  - the game itself: map, rules, potato, controls, drawing.
 *
 *  HOW THE DRAWING WORKS (so the game looks pixelated)
 *      Everything is drawn on a small 480x270 image, then that image is
 *      stretched 2x to fill the window. Stretching makes big square pixels.
 * ============================================================================
 */

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.swing.*;


// ============================================================================
//  CLASS 1: HotPotato  (the main class / the window)
//  Purpose: starts the program, holds the two screens (title and game) and
//           switches between them. Also asks for the player names.
// ============================================================================
public class HotPotato extends JFrame {

    CardLayout cards = new CardLayout();               // lets us show one screen at a time
    JPanel screens = new JPanel(cards);                // the box that holds both screens
    GamePanel game = new GamePanel(this);              // the game screen

    public HotPotato() {
        super("Hot Potato");
        screens.add(new TitlePanel(this), "title");    // screen named "title"
        screens.add(game, "game");                     // screen named "game"
        add(screens);

        // when the window is clicked again (after a pop-up), give the keyboard back to the game
        addWindowFocusListener(new WindowAdapter() {
            public void windowGainedFocus(WindowEvent e) {
                game.requestFocusInWindow();
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();                                        // size the window from the panels
        setLocationRelativeTo(null);                   // center on the screen
    }

    // Called by the START button: ask both names, then start the game.
    public void start() {
        String name1 = askName(1);
        if (name1 == null) return;                     // player pressed Cancel
        String name2 = askName(2);
        if (name2 == null) return;

        cards.show(screens, "game");                   // switch to the game screen
        game.startGame(name1, name2);
        game.requestFocusInWindow();                   // so the keys work right away
    }

    // Shows a pop-up that asks for a name. Returns null if the player cancels.
    String askName(int number) {
        String name = JOptionPane.showInputDialog(this, "Enter name of Player " + number + " (max 10 letters):");
        if (name == null) return null;
        name = name.trim();
        if (name.length() == 0) name = "Player " + number;     // empty name -> default name
        if (name.length() > 10) name = name.substring(0, 10);  // cut long names
        return name;
    }

    // Called by the game when the player goes back to the main menu.
    public void showTitle() {
        cards.show(screens, "title");
    }

    // The program starts here.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotPotato().setVisible(true));
    }
}


// ============================================================================
//  CLASS 2: TitlePanel  (the title screen)
//  Purpose: shows "HOT POTATO", a steaming pixel potato and the START button.
// ============================================================================
class TitlePanel extends JPanel {

    BufferedImage canvas = new BufferedImage(GamePanel.WIDTH, GamePanel.HEIGHT, BufferedImage.TYPE_INT_RGB);
    int clock = 0;   // counts up all the time, used to move the steam

    // The potato picture. Each letter is one 5x5 block:
    // o = outline, b = brown, h = light spot, d = dark spot, . = empty
    String[] potato = {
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

    public TitlePanel(HotPotato window) {
        setPreferredSize(new Dimension(GamePanel.WIDTH * GamePanel.SCALE, GamePanel.HEIGHT * GamePanel.SCALE));
        setLayout(null);                               // we place the button by hand

        // START button
        JButton start = new JButton("START");
        start.setBounds(380, 430, 200, 54);            // x, y, width, height (on the real window)
        start.setFont(new Font("Monospaced", Font.BOLD, 26));
        start.setBackground(new Color(235, 140, 35));
        start.setForeground(Color.WHITE);
        start.setOpaque(true);
        start.setFocusable(false);
        start.addActionListener(e -> window.start());  // ask names, then play
        add(start);

        // timer that moves the steam (runs every 60 milliseconds)
        new Timer(60, e -> { clock++; repaint(); }).start();
    }

    // Draws the whole title screen.
    protected void paintComponent(Graphics g) {
        Graphics2D c = canvas.createGraphics();
        c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        c.setColor(new Color(43, 30, 58));                       // background
        c.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);
        c.setColor(new Color(87, 54, 48));                       // table
        c.fillRect(0, 190, GamePanel.WIDTH, 80);
        GamePanel.text(c, "HOT POTATO", 240, 15, 44, new Color(255, 190, 50));

        c.setColor(new Color(200, 200, 215));                    // plate
        c.fillRect(185, 165, 110, 6);

        // steam: 3 wavy lines made of small dots, they move because of "clock"
        for (int line = 0; line < 3; line++) {
            for (int i = 0; i < 7; i++) {
                int wave = (int) (Math.sin(i * 0.8 + clock * 0.5 + line * 2) * 4);
                c.setColor(new Color(255, 255, 255, 70 + i * 25));
                c.fillRect(214 + line * 24 + wave, 70 + i * 5, 4, 4);
            }
        }

        // the potato: read the letters row by row and draw one block per letter
        for (int row = 0; row < potato.length; row++) {
            for (int col = 0; col < 16; col++) {
                char p = potato[row].charAt(col);
                if (p == '.') continue;
                if (p == 'o') c.setColor(new Color(80, 45, 25));
                else if (p == 'b') c.setColor(new Color(196, 137, 72));
                else if (p == 'h') c.setColor(new Color(235, 190, 120));
                else c.setColor(new Color(130, 85, 45));
                c.fillRect(200 + col * 5, 110 + row * 5, 5, 5);
            }
        }

        c.dispose();
        g.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);   // stretch to window size
    }
}


// ============================================================================
//  CLASS 3: Player
//  Purpose: stores everything about ONE player (position, keys held, lives,
//           immunity) and moves the player every frame (walk, jump, duck).
//  Note: speeds are "pixels per frame" because the game runs ~60 frames/second.
// ============================================================================
class Player {

    // ---- fixed sizes ----
    static final int W = 10;       // width
    static final int STAND = 18;   // height when standing
    static final int DUCK = 10;    // height when ducking

    // ---- player info ----
    int number;                    // 1 or 2
    String name;                   // the name typed by the user
    Color color;                   // shirt color
    int spawnX, spawnFacing;       // where the player appears (and which way he looks)

    // ---- movement ----
    double x, y, vy;               // x, y = top-left corner, vy = falling/jumping speed
    int h = STAND;                 // current height (changes when ducking)
    int facing;                    // 1 = looking right, -1 = looking left
    boolean onGround;              // true when standing on something
    boolean left, right, up, down; // keys currently held

    // ---- life ----
    int lives = 3;                 // health bars left
    boolean alive = true;          // false while the explosion is playing
    int immune = 0;                // frames of immunity left (180 frames = 3 seconds)

    public Player(int number, Color color, int spawnX, int spawnFacing) {
        this.number = number;
        this.color = color;
        this.spawnX = spawnX;
        this.spawnFacing = spawnFacing;
        respawn();
    }

    // Puts the player back at the start position with 3 seconds of immunity.
    public void respawn() {
        x = spawnX;
        y = GamePanel.GROUND - STAND;
        vy = 0;
        h = STAND;
        facing = spawnFacing;
        alive = true;
        immune = 180;
    }

    // Releases all keys (used when a new game starts or the window loses focus).
    public void stopMoving() {
        left = right = up = down = false;
    }

    // Moves the player one frame. "blocks" are the solid things in the map.
    public void update(Rectangle[] blocks) {
        if (immune > 0) immune--;

        // --- duck / stand up (cannot stand up if something is above the head) ---
        int wantedH = down ? DUCK : STAND;
        if (wantedH != h) {
            double newY = y + h - wantedH;
            if (wantedH == DUCK || touching(blocks, x, newY, wantedH) == null) {
                y = newY;
                h = wantedH;
            }
        }

        // --- move left / right (go back if we hit something) ---
        double speed = (h == DUCK) ? 0.9 : 1.5;          // ducking is slower
        double oldX = x;
        if (left) { x -= speed; facing = -1; }
        if (right) { x += speed; facing = 1; }
        x = Math.max(0, Math.min(x, GamePanel.WIDTH - W));   // stay inside the screen
        if (touching(blocks, x, y, h) != null) x = oldX;

        // --- jump and gravity ---
        if (up && onGround && h == STAND) vy = -4.5;     // jump only when standing on something
        vy += 0.22;                                      // gravity pulls down
        y += vy;
        onGround = false;

        Rectangle b = touching(blocks, x, y, h);
        if (b != null) {
            if (vy > 0) {            // falling -> land on top of the block
                y = b.y - h;
                onGround = true;
            } else {                 // going up -> hit the head on the block
                y = b.y + b.height;
            }
            vy = 0;
        }
    }

    // Returns the block that touches the given box, or null if nothing touches it.
    Rectangle touching(Rectangle[] blocks, double bx, double by, int bh) {
        for (Rectangle b : blocks) {
            if (b.intersects(bx, by, W, bh)) return b;
        }
        return null;
    }

    // Does this player overlap a square? (used for catching the potato)
    boolean overlaps(double ox, double oy, int size) {
        return x < ox + size && ox < x + W && y < oy + size && oy < y + h;
    }
}


// ============================================================================
//  CLASS 4: GamePanel  (the game screen)
//  Purpose: the heart of the program. It has the map, the potato, the rules,
//           the keyboard controls and all the drawing.
//
//  The game runs in "states". Only ONE state is active at a time:
//      PICKING   -> random picker decides who gets the potato (3 seconds)
//      READY     -> shows who has the potato and the bomb time (2 seconds)
//      PLAYING   -> the real round. The hidden countdown is running
//      EXPLODING -> explosion animation, then the next round starts
//      GAME_OVER -> somebody lost all 3 bars. Shows the winner
//
//  Flow:  PICKING -> READY -> PLAYING -> EXPLODING -> READY (or PICKING) ...
//                                                  -> GAME_OVER
// ============================================================================
class GamePanel extends JPanel {

    // ------------------------------------------------------------------------
    //  SECTION 1: CONSTANTS  (change numbers here to tweak the game)
    // ------------------------------------------------------------------------

    // The game is drawn small (480x270) then stretched 2x so it looks pixelated.
    static final int WIDTH = 480, HEIGHT = 270, SCALE = 2;
    static final int GROUND = 240;                       // y position of the floor

    // The game states (see the list above)
    static final int PICKING = 0, PLAYING = 1, EXPLODING = 2, GAME_OVER = 3, READY = 4;

    // Statements shown to the winner
    static final String[] TAUNTS = {
        "you suck", "get better", "bobo ampota", "ano yun???",
        "easy peasy", "no challenge? pfft.", "oh ano ano???"
    };

    // ------------------------------------------------------------------------
    //  SECTION 2: THE MAP
    // ------------------------------------------------------------------------

    // Solid things players and the potato cannot pass through: x, y, width, height
    Rectangle[] blocks = {
        new Rectangle(0, GROUND, WIDTH, HEIGHT - GROUND),   // [0] ground (must stay first)
        new Rectangle(36, 224, 16, 16),                     // left crate
        new Rectangle(60, 190, 80, 6),                      // left platform
        new Rectangle(150, 222, 50, 7),                     // left plank (duck under it)
        new Rectangle(232, 208, 16, 32),                    // tall crate in the middle
        new Rectangle(280, 222, 50, 7),                     // right plank (duck under it)
        new Rectangle(340, 190, 80, 6),                     // right platform
        new Rectangle(428, 224, 16, 16)                     // right crate
    };

    // Bushes: players hide behind them. Each one is {x, bottom y}.
    int[][] bushes = { { 100, GROUND }, { 352, GROUND }, { 90, 190 }, { 362, 190 } };

    // ------------------------------------------------------------------------
    //  SECTION 3: GAME DATA (variables)
    // ------------------------------------------------------------------------

    // The two players
    Player p1 = new Player(1, new Color(70, 130, 240), 462, -1);   // arrow keys, starts on the right
    Player p2 = new Player(2, new Color(230, 70, 80), 8, 1);       // WASD, starts on the left

    // The potato
    double px, py, pvx, pvy;   // position and speed of the potato
    Player holder;             // who is holding it (null = flying or lying on the floor)
    Player thrower;            // who threw it last
    int catchWait;             // frames before the thrower may catch it again
    int fuse;                  // frames left before it explodes (hidden from the players)

    // The game status
    int state = PICKING;       // current state
    int frames;                // frames spent in the current state
    int clock;                 // always counts up (used for blinking)
    Player picked;             // result of the random picker
    Player winner;             // winner of the game (null = draw)
    String taunt = "";         // the statement shown to the winner
    String message = "";       // text shown during the explosion
    boolean bigBoom;           // true when it exploded on the floor (draw round)
    double boomX, boomY;       // where the explosion is drawn

    // Tools
    Random random = new Random();
    BufferedImage canvas = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);   // the small picture we draw on
    Timer loop = new Timer(16, e -> { update(); repaint(); });   // the game loop, runs ~60 times a second
    HotPotato window;
    JButton againButton = makeButton("PLAY AGAIN", 240);
    JButton menuButton = makeButton("MAIN MENU", 500);

    // ------------------------------------------------------------------------
    //  SECTION 4: SETUP (constructor and buttons)
    // ------------------------------------------------------------------------

    public GamePanel(HotPotato window) {
        this.window = window;
        setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));
        setLayout(null);
        setFocusable(true);                              // needed to receive key presses

        // buttons shown at the game over screen
        againButton.addActionListener(e -> {
            startGame(p1.name, p2.name);                 // same names, new game
            requestFocusInWindow();
        });
        menuButton.addActionListener(e -> goToMenu());
        add(againButton);
        add(menuButton);

        // keyboard: every press / release goes to key()
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { key(e.getKeyCode(), true); }
            public void keyReleased(KeyEvent e) { key(e.getKeyCode(), false); }
        });
        // clicking the game gives it the keyboard
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { requestFocusInWindow(); }
        });
        // if the window loses focus, release all keys (so nobody keeps walking)
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) { p1.stopMoving(); p2.stopMoving(); }
        });
    }

    // Makes an orange button at the given x position (hidden until game over).
    JButton makeButton(String text, int x) {
        JButton b = new JButton(text);
        b.setBounds(x, 400, 220, 50);
        b.setFont(new Font("Monospaced", Font.BOLD, 22));
        b.setBackground(new Color(235, 140, 35));
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusable(false);     // so the game keys cannot press the buttons
        b.setVisible(false);
        return b;
    }

    // ------------------------------------------------------------------------
    //  SECTION 5: STARTING A GAME / A ROUND
    // ------------------------------------------------------------------------

    // Starts a brand new game (called after the names are typed).
    public void startGame(String name1, String name2) {
        p1.name = name1;
        p2.name = name2;
        p1.lives = 3;
        p2.lives = 3;
        p1.respawn();
        p2.respawn();
        p1.stopMoving();
        p2.stopMoving();
        againButton.setVisible(false);
        menuButton.setVisible(false);
        startPicker();
        loop.start();                                    // start the game loop
    }

    // Stops the game and shows the title screen.
    void goToMenu() {
        loop.stop();
        window.showTitle();
    }

    // The random picker: chooses who gets the potato.
    void startPicker() {
        state = PICKING;
        frames = 0;
        holder = null;
        picked = random.nextBoolean() ? p1 : p2;         // 50/50 chance
    }

    // Starts a new round: "first" gets the potato and the bomb time is picked (5 to 30 seconds).
    // The READY screen shows that time for 2 seconds, then the round really starts.
    void startRound(Player first) {
        state = READY;
        frames = 0;
        holder = first;
        thrower = null;
        fuse = (5 + random.nextInt(26)) * 60;            // seconds x 60 frames per second
        holdPotato();
    }

    // Puts the potato in the holder's hand.
    void holdPotato() {
        px = holder.x + (holder.facing == 1 ? 7 : -5);
        py = holder.y + 6;
    }

    // ------------------------------------------------------------------------
    //  SECTION 6: GAME LOGIC  (update() runs about 60 times per second)
    // ------------------------------------------------------------------------

    // The main update. Decides what to do depending on the current state.
    void update() {
        clock++;
        frames++;
        if (state == PICKING && frames >= 180) startRound(picked);                 // 3 seconds passed
        else if (state == READY && frames >= 120) { state = PLAYING; frames = 0; } // 2 seconds passed
        else if (state == PLAYING) updatePlaying();
        else if (state == EXPLODING && frames >= 100) endRound();
    }

    // One frame of the real round: move players, move potato, count down the bomb.
    void updatePlaying() {
        p1.update(blocks);
        p2.update(blocks);

        if (holder != null) {
            holdPotato();                                // potato follows the holder
        } else {
            flyPotato();                                 // potato moves by itself
            if (catchWait > 0) catchWait--;
            tryCatch(p1);
            tryCatch(p2);
        }

        fuse--;                                          // the hidden countdown
        if (fuse <= 0) explode();
    }

    // Moves a thrown potato: flies, falls, bounces and slides on the floor.
    void flyPotato() {
        double oldX = px;
        px += pvx;
        if (px < 0 || px > WIDTH - 8 || hitsBlock(px, py)) {
            px = oldX;
            pvx = -pvx * 0.3;                            // bounce back a little
        }
        pvy += 0.11;                                     // gravity
        double oldY = py;
        py += pvy;
        if (hitsBlock(px, py)) {
            py = oldY;
            if (pvy > 0) pvx *= 0.8;                     // sliding on the floor slows it down
            pvy = 0;
        }
    }

    // Does an 8x8 potato at (x, y) touch any block?
    boolean hitsBlock(double x, double y) {
        for (Rectangle b : blocks) {
            if (b.intersects(x, y, 8, 8)) return true;
        }
        return false;
    }

    // Lets player p catch the potato in the air or pick it up from the floor.
    // Anybody can, but the thrower must wait a little (so he does not catch his own throw).
    void tryCatch(Player p) {
        if (holder == null && p.overlaps(px, py, 8) && (p != thrower || catchWait == 0)) {
            holder = p;                                  // note: the countdown is NOT reset
        }
    }

    // Player p passes (throws) the potato in the direction he is facing.
    void tryThrow(Player p) {
        if (state != PLAYING || holder != p) return;     // only the holder can throw
        holder = null;
        thrower = p;
        catchWait = 30;
        px = p.x + 1;
        py = p.y + 1;
        pvx = 5 * p.facing;                              // forward speed
        pvy = -1.5;                                      // small upward push
    }

    // The bomb time is over!
    void explode() {
        state = EXPLODING;
        frames = 0;
        if (holder != null) {                            // someone holds it -> only he is hit
            boomX = holder.x + 5;
            boomY = holder.y + holder.h / 2;
            bigBoom = false;
            message = (holder.immune > 0) ? holder.name + " IS IMMUNE!" : holder.name + " EXPLODED!";
            kill(holder);
        } else {                                         // nobody holds it -> both players are hit
            boomX = px + 4;
            boomY = py + 4;
            bigBoom = true;
            message = "IT EXPLODED ON THE FLOOR! DRAW!";
            kill(p1);
            kill(p2);
        }
        holder = null;
    }

    // Takes 1 bar from a player (unless he is immune).
    void kill(Player p) {
        if (p.immune > 0) return;
        p.lives--;
        p.alive = false;
    }

    // Called after the explosion animation. Decides what happens next.
    void endRound() {
        if (p1.lives == 0 || p2.lives == 0) {            // somebody lost all bars
            gameOver();
            return;
        }
        boolean dead1 = !p1.alive;
        boolean dead2 = !p2.alive;
        if (dead1) p1.respawn();                         // respawn gives 3 seconds of immunity
        if (dead2) p2.respawn();

        if (dead1 != dead2) startRound(dead1 ? p2 : p1); // only one died -> the survivor gets the potato
        else startPicker();                              // both died (or nobody died) -> random picker again
    }

    // Decides the winner and shows the game over screen.
    void gameOver() {
        state = GAME_OVER;
        if (p1.lives > 0) winner = p1;
        else if (p2.lives > 0) winner = p2;
        else winner = null;                              // both at 0 = draw
        taunt = TAUNTS[random.nextInt(TAUNTS.length)];   // random statement
        againButton.setVisible(true);
        menuButton.setVisible(true);
    }

    // ------------------------------------------------------------------------
    //  SECTION 7: KEYBOARD CONTROLS
    // ------------------------------------------------------------------------

    // Called for every key press (pressed = true) and release (pressed = false).
    void key(int k, boolean pressed) {
        // Player 1: arrow keys. Pass = numpad 1 (top row 1 also works; END = numpad 1 when NumLock is off)
        if (k == KeyEvent.VK_LEFT) p1.left = pressed;
        if (k == KeyEvent.VK_RIGHT) p1.right = pressed;
        if (k == KeyEvent.VK_UP) p1.up = pressed;
        if (k == KeyEvent.VK_DOWN) p1.down = pressed;
        if (pressed && (k == KeyEvent.VK_NUMPAD1 || k == KeyEvent.VK_1 || k == KeyEvent.VK_END)) tryThrow(p1);

        // Player 2: WASD. Pass = F
        if (k == KeyEvent.VK_A) p2.left = pressed;
        if (k == KeyEvent.VK_D) p2.right = pressed;
        if (k == KeyEvent.VK_W) p2.up = pressed;
        if (k == KeyEvent.VK_S) p2.down = pressed;
        if (pressed && k == KeyEvent.VK_F) tryThrow(p2);

        if (pressed && k == KeyEvent.VK_ESCAPE) goToMenu();
    }

    // ------------------------------------------------------------------------
    //  SECTION 8: DRAWING
    // ------------------------------------------------------------------------

    // Draws text centered at x with a black shadow. y is the top of the text.
    // (static so TitlePanel can use it too)
    static void text(Graphics2D g, String s, int x, int y, int size, Color color) {
        g.setFont(new Font("Monospaced", Font.BOLD, size));
        int left = x - g.getFontMetrics().stringWidth(s) / 2;
        g.setColor(Color.BLACK);
        g.drawString(s, left + 1, y + size + 1);         // shadow
        g.setColor(color);
        g.drawString(s, left, y + size);                 // real text
    }

    // Draws one whole frame. The order matters: later things are drawn on top.
    protected void paintComponent(Graphics g) {
        Graphics2D c = canvas.createGraphics();
        c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        drawMap(c);
        if (p1.alive) drawPlayer(c, p1);
        if (p2.alive) drawPlayer(c, p2);
        if (state == PLAYING || state == READY) drawPotato(c);
        for (int[] b : bushes) drawBush(c, b[0], b[1]);  // bushes are drawn last so players can hide behind them

        if (state == EXPLODING) drawExplosion(c);
        drawHud(c);
        if (state == PICKING) drawPicker(c);
        if (state == READY) drawReady(c);
        if (state == GAME_OVER) drawGameOver(c);

        c.dispose();
        g.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);   // stretch = pixelated look
    }

    // Sky, clouds, hills, ground and all the blocks.
    void drawMap(Graphics2D c) {
        c.setColor(new Color(110, 190, 240));            // sky
        c.fillRect(0, 0, WIDTH, HEIGHT);
        c.setColor(Color.WHITE);                         // clouds
        c.fillRect(60, 50, 40, 8);
        c.fillRect(68, 44, 24, 6);
        c.fillRect(210, 70, 40, 8);
        c.fillRect(218, 64, 24, 6);
        c.fillRect(380, 45, 40, 8);
        c.fillRect(388, 39, 24, 6);
        c.setColor(new Color(130, 200, 140));            // hills
        for (int i = 0; i < 6; i++) {
            c.fillRect(i * 90 - 20, 200, 80, 40);
            c.fillRect(i * 90 - 8, 185, 56, 15);
        }

        for (int i = 0; i < blocks.length; i++) {
            Rectangle b = blocks[i];
            if (i == 0) {                                // the ground: brown with green grass on top
                c.setColor(new Color(130, 85, 50));
                c.fillRect(b.x, b.y, b.width, b.height);
                c.setColor(new Color(70, 165, 60));
                c.fillRect(b.x, b.y, b.width, 4);
            } else {                                     // crates, planks and platforms
                c.setColor(new Color(90, 55, 30));
                c.fillRect(b.x, b.y, b.width, b.height);
                c.setColor(new Color(190, 130, 70));
                c.fillRect(b.x + 1, b.y + 1, b.width - 2, b.height - 2);
                if (b.width == 16) {                     // draw a line on the crates
                    c.setColor(new Color(140, 90, 45));
                    for (int y = b.y; y < b.y + b.height; y += 16) c.drawLine(b.x + 2, y + 2, b.x + 13, y + 13);
                }
            }
        }
    }

    // One player: head, cap, eye, body and legs. A blue box means immune.
    void drawPlayer(Graphics2D c, Player p) {
        int x = (int) p.x;
        int y = (int) p.y;
        c.setColor(new Color(245, 200, 160));            // head
        c.fillRect(x + 1, y, 8, 7);
        c.setColor(p.color.darker());                    // cap
        c.fillRect(x + 1, y, 8, 2);
        c.setColor(Color.BLACK);                         // eye (on the side he is facing)
        c.fillRect(x + (p.facing == 1 ? 6 : 2), y + 3, 2, 2);
        c.setColor(p.color);                             // body
        c.fillRect(x, y + 7, 10, p.h == Player.STAND ? 7 : 3);
        if (p.h == Player.STAND) {                       // legs (hidden when ducking)
            c.setColor(new Color(40, 40, 60));
            c.fillRect(x + 1, y + 14, 3, 4);
            c.fillRect(x + 6, y + 14, 3, 4);
        }
        if (p.immune > 0 && (state == PLAYING || state == READY)) {   // immunity box
            c.setColor(Color.CYAN);
            c.drawRect(x - 2, y - 2, Player.W + 3, p.h + 3);
        }
        text(c, "P" + p.number, x + 5, y - 11, 8, p.color);           // "P1" / "P2" above the head
    }

    // The small potato with a little steam. (No timer is drawn on purpose.)
    void drawPotato(Graphics2D c) {
        int x = (int) px;
        int y = (int) py;
        c.setColor(new Color(80, 45, 25));               // outline
        c.fillRect(x, y, 8, 8);
        c.setColor(new Color(196, 137, 72));             // brown
        c.fillRect(x + 1, y + 1, 6, 6);
        c.setColor(new Color(235, 190, 120));            // light spot
        c.fillRect(x + 2, y + 2, 2, 1);
        c.setColor(Color.WHITE);                         // tiny steam
        int s = (clock / 8) % 2;
        c.fillRect(x + 2 + s, y - 3, 1, 2);
        c.fillRect(x + 5 - s, y - 5, 1, 2);
    }

    // One bush, drawn from its bottom-left corner.
    void drawBush(Graphics2D c, int x, int bottom) {
        c.setColor(new Color(35, 120, 50));
        c.fillRect(x, bottom - 12, 28, 12);
        c.fillRect(x + 3, bottom - 19, 22, 7);
        c.fillRect(x + 8, bottom - 23, 12, 4);
        c.setColor(new Color(60, 155, 65));              // lighter leaves
        c.fillRect(x + 6, bottom - 17, 5, 3);
        c.fillRect(x + 17, bottom - 10, 5, 3);
    }

    // Explosion: 3 circles (red, orange, yellow) that grow.
    // Small for one player, HUGE (about half the screen) when it exploded on the floor.
    void drawExplosion(Graphics2D c) {
        int r = bigBoom ? Math.min(frames * 4, 130) : Math.min(frames, 25);
        Color[] colors = { new Color(255, 80, 30), new Color(255, 170, 30), new Color(255, 240, 130) };
        for (int i = 0; i < 3; i++) {
            int rr = r - i * r / 4;
            c.setColor(colors[i]);
            c.fillOval((int) boomX - rr, (int) boomY - rr, rr * 2, rr * 2);
        }
        text(c, message, WIDTH / 2, 70, 14, Color.WHITE);
    }

    // Top of the screen: names and the 3 health bars, bottom: the controls.
    void drawHud(Graphics2D c) {
        drawLives(c, p2, 45);
        drawLives(c, p1, WIDTH - 45);
        text(c, "P2: WASD + F", 100, 250, 10, Color.WHITE);
        text(c, "P1: ARROWS + NUM1", 380, 250, 10, Color.WHITE);
    }

    // Name and 3 health bars of one player, centered at cx.
    void drawLives(Graphics2D c, Player p, int cx) {
        text(c, "P" + p.number + " " + p.name, cx, 4, 10, p.color);
        for (int i = 0; i < 3; i++) {
            c.setColor(Color.BLACK);                     // bar border
            c.fillRect(cx - 27 + i * 19, 20, 17, 8);
            c.setColor(i < p.lives ? new Color(80, 220, 90) : new Color(90, 90, 90));   // green = left, gray = lost
            c.fillRect(cx - 26 + i * 19, 21, 15, 6);
        }
    }

    // A box with a white border (used by the picker, ready and game over screens).
    void drawBox(Graphics2D c, int x, int y, int w, int h) {
        c.setColor(Color.WHITE);
        c.fillRect(x, y, w, h);
        c.setColor(new Color(35, 25, 50));
        c.fillRect(x + 2, y + 2, w - 4, h - 4);
    }

    // PICKING state: flips between Player 1 and Player 2, then shows the result.
    void drawPicker(Graphics2D c) {
        drawBox(c, 130, 60, 220, 90);
        text(c, "WHO GETS THE POTATO?", 240, 72, 12, Color.WHITE);
        Player shown = picked;
        if (frames < 120) shown = ((frames / 8) % 2 == 0) ? p1 : p2;   // flips every 8 frames
        text(c, "PLAYER " + shown.number, 240, 94, 22, shown.color);
        text(c, shown.name, 240, 122, 12, shown.color);
    }

    // READY state: shows who has the potato and the bomb time. This is the ONLY
    // time the bomb time is visible. During the round it is hidden.
    void drawReady(Graphics2D c) {
        drawBox(c, 130, 60, 220, 100);
        text(c, holder.name + " HAS THE POTATO!", 240, 72, 12, holder.color);
        text(c, "BOMB TIME:", 240, 98, 12, Color.WHITE);
        text(c, (fuse / 60) + " SECONDS", 240, 114, 22, Color.ORANGE);
        text(c, "GET READY!", 240, 142, 10, Color.WHITE);
    }

    // GAME_OVER state: winner (player number + name) and a random statement.
    void drawGameOver(Graphics2D c) {
        drawBox(c, 80, 50, 320, 175);
        if (winner == null) {
            text(c, "DRAW!", 240, 80, 40, Color.ORANGE);
            text(c, "BOTH PLAYERS DIED", 240, 140, 14, Color.WHITE);
        } else {
            text(c, "PLAYER " + winner.number, 240, 65, 28, winner.color);
            text(c, winner.name + " WINS!", 240, 105, 18, Color.WHITE);
            text(c, "\"" + taunt + "\"", 240, 145, 16, Color.ORANGE);
        }
    }
}