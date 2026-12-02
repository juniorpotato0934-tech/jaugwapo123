import java.awt.Color;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;

// One player: position, movement, lives and immunity.
public class Player {

    static final int W = 10;
    static final int STAND_HEIGHT = 18;
    static final int DUCK_HEIGHT = 10;
    static final double SPEED = 80;
    static final double JUMP_SPEED = 200;
    static final double GRAVITY = 500;
    static final int MAX_LIVES = 3;

    int number;
    String name;
    Color color;

    double x;        // left side
    double feet;     // bottom of the player
    double vy;
    int height = STAND_HEIGHT;
    int facing;      // 1 = right, -1 = left
    boolean onGround;
    boolean walking;

    int lives = MAX_LIVES;
    boolean alive = true;
    double immuneTime = 0;

    // which movement keys are being held
    boolean left, right, up, down;

    private double spawnX;
    private int spawnFacing;

    public Player(int number, Color color, double spawnX, int spawnFacing) {
        this.number = number;
        this.color = color;
        this.spawnX = spawnX;
        this.spawnFacing = spawnFacing;
        respawn();
    }

    public void respawn() {
        x = spawnX;
        feet = GamePanel.GROUND_Y;
        vy = 0;
        height = STAND_HEIGHT;
        facing = spawnFacing;
        onGround = true;
        walking = false;
        alive = true;
        immuneTime = 0;
    }

    public void releaseKeys() {
        left = right = up = down = false;
    }

    public boolean isImmune() {
        return immuneTime > 0;
    }

    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x, feet - height, W, height);
    }

    public void update(double dt, Rectangle[] blocks) {
        if (immuneTime > 0) immuneTime -= dt;

        // ducking (cannot stand up if something is above the head)
        if (down) {
            height = DUCK_HEIGHT;
        } else if (height == DUCK_HEIGHT && !hits(blocks, x, feet - STAND_HEIGHT, STAND_HEIGHT)) {
            height = STAND_HEIGHT;
        }

        // left and right
        double speed = (height == DUCK_HEIGHT) ? SPEED * 0.6 : SPEED;
        double vx = 0;
        if (left) { vx -= speed; facing = -1; }
        if (right) { vx += speed; facing = 1; }
        walking = vx != 0;

        x += vx * dt;
        for (Rectangle b : blocks) {
            if (getBounds().intersects(b)) {
                if (vx > 0) x = b.x - W;
                else if (vx < 0) x = b.x + b.width;
            }
        }
        if (x < 0) x = 0;
        if (x > GamePanel.WIDTH - W) x = GamePanel.WIDTH - W;

        // jumping and gravity
        if (up && onGround && height == STAND_HEIGHT) {
            vy = -JUMP_SPEED;
        }
        vy = Math.min(vy + GRAVITY * dt, 300);
        feet += vy * dt;
        onGround = false;

        for (Rectangle b : blocks) {
            if (getBounds().intersects(b)) {
                if (vy > 0) {            // landed on top
                    feet = b.y;
                    onGround = true;
                } else {                 // bumped head
                    feet = b.y + b.height + height;
                }
                vy = 0;
            }
        }
    }

    private boolean hits(Rectangle[] blocks, double bx, double by, int h) {
        for (Rectangle b : blocks) {
            if (b.intersects(bx, by, W, h)) return true;
        }
        return false;
    }
}
