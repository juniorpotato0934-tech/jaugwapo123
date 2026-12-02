import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;

// The hot potato. It is either held by a player or flying / lying on the map.
public class Potato {

    static final int SIZE = 8;
    static final double FUSE = 7.0;           // seconds before it explodes
    static final double THROW_SPEED_X = 190;
    static final double THROW_SPEED_Y = 70;
    static final double GRAVITY = 400;

    double x, y;
    double vx, vy;
    double timer = FUSE;

    Player holder;     // null when nobody is holding it
    Player thrower;    // who threw it last
    boolean dropped;   // true if it already hit the ground or an obstacle

    // gives the potato to a player and starts a new countdown
    public void giveTo(Player p) {
        holder = p;
        thrower = null;
        dropped = false;
        timer = FUSE;
        followHolder();
    }

    public void throwIt() {
        thrower = holder;
        x = thrower.x + 1;
        y = thrower.feet - thrower.height + 1;
        vx = THROW_SPEED_X * thrower.facing;
        vy = -THROW_SPEED_Y;
        dropped = false;
        holder = null;
    }

    public void followHolder() {
        x = holder.x + (holder.facing == 1 ? 6 : -4);
        y = holder.feet - holder.height + 4;
    }

    public Rectangle2D.Double getBounds() {
        return new Rectangle2D.Double(x, y, SIZE, SIZE);
    }

    // moves the potato while nobody is holding it
    public void fly(double dt, Rectangle[] blocks) {
        x += vx * dt;
        for (Rectangle b : blocks) {
            if (getBounds().intersects(b)) {
                if (vx > 0) x = b.x - SIZE;
                else x = b.x + b.width;
                vx = -vx * 0.3;
                dropped = true;
            }
        }
        // bounce on the edges of the screen
        if (x < 0) { x = 0; vx = -vx * 0.5; }
        if (x > GamePanel.WIDTH - SIZE) { x = GamePanel.WIDTH - SIZE; vx = -vx * 0.5; }

        vy = Math.min(vy + GRAVITY * dt, 300);
        y += vy * dt;
        for (Rectangle b : blocks) {
            if (getBounds().intersects(b)) {
                if (vy > 0) {
                    y = b.y - SIZE;
                    vx *= 0.85;          // friction
                } else {
                    y = b.y + b.height;
                }
                vy = 0;
                dropped = true;
            }
        }
    }
}
