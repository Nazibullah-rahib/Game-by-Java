import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Cannon {
    public int x, y;
    public boolean firesRight; // true = fires right, false = fires left
    private int fireCooldown = 0;
    private static final int FIRE_INTERVAL = 150; // 2.5 sec at 60fps
    public List<CannonBall> balls = new ArrayList<>();
    private int wheelAnim = 0;
    private int animTimer = 0;

    public Cannon(int x, int y, boolean firesRight) {
        this.x=x; this.y=y; this.firesRight=firesRight;
        fireCooldown = 60; // small initial delay so not all fire at once
    }

    public void update(Player player) {
        animTimer++;
        if (animTimer>20) { wheelAnim=(wheelAnim+1)%4; animTimer=0; }

        fireCooldown--;
        if (fireCooldown<=0) {
            fireCooldown = FIRE_INTERVAL;
            fire();
        }
        for (CannonBall b : balls) b.update();
        balls.removeIf(b -> !b.active);
    }

    private void fire() {
        float bx = firesRight ? x+60 : x-10;
        float by = y+14;
        float speed = firesRight ? 5.5f : -5.5f;
        balls.add(new CannonBall(bx, by, speed));
    }

    public void draw(Graphics2D g2, int camX) {
        int px=x-camX, py=y;

        // Wheels
        g2.setColor(new Color(80,50,20));
        g2.fillOval(px+2,py+28,22,22);
        g2.fillOval(px+36,py+28,22,22);
        g2.setColor(new Color(60,40,15));
        g2.drawOval(px+2,py+28,22,22);
        g2.drawOval(px+36,py+28,22,22);
        // Spokes
        g2.setColor(new Color(100,65,25));
        g2.drawLine(px+13,py+28,px+13,py+50);
        g2.drawLine(px+2,py+39,px+24,py+39);
        g2.drawLine(px+47,py+28,px+47,py+50);
        g2.drawLine(px+36,py+39,px+58,py+39);

        // Body of cannon (cart)
        g2.setColor(new Color(120,70,30));
        g2.fillRect(px+5,py+20,50,18);
        g2.setColor(new Color(100,55,20));
        g2.fillRect(px+5,py+20,50,5);

        // Cannon barrel
        g2.setColor(new Color(60,60,60));
        if (firesRight) {
            g2.fillRect(px+25,py+8,38,16);
            // Barrel mouth rings
            g2.setColor(new Color(80,80,80));
            g2.fillRect(px+57,py+6,6,20);
            g2.fillRect(px+50,py+7,5,18);
            // Barrel base
            g2.setColor(new Color(40,40,40));
            g2.fillOval(px+22,py+6,18,18);
        } else {
            g2.fillRect(px-3,py+8,38,16);
            g2.setColor(new Color(80,80,80));
            g2.fillRect(px-9,py+6,6,20);
            g2.fillRect(px+5,py+7,5,18);
            g2.setColor(new Color(40,40,40));
            g2.fillOval(px+20,py+6,18,18);
        }

        // Fuse light
        g2.setColor(new Color(255,200,50));
        g2.fillOval(firesRight?px+32:px+8, py+3, 4, 4);
        if (fireCooldown < 20) {
            g2.setColor(new Color(255,100,0,180));
            g2.fillOval(firesRight?px+28:px+4, py-1, 12, 12);
        }

        // Draw balls
        for (CannonBall b : balls) b.draw(g2, camX);
    }
}

class CannonBall {
    public float x, y;
    public float velX, velY;
    public boolean active = true;
    private int trailTimer = 0;

    public CannonBall(float x, float y, float velX) {
        this.x=x; this.y=y; this.velX=velX; this.velY=0;
    }

    public void update() {
        velY += 0.18f; // slight arc
        x += velX; y += velY;
        if (x<-100 || x>8000 || y>800) active=false;
        trailTimer++;
    }

    public Rectangle getBounds() { return new Rectangle((int)x-7,(int)y-7,14,14); }

    public void draw(Graphics2D g2, int camX) {
        if (!active) return;
        int px=(int)x-camX;

        // Trail
        for (int i=1;i<=4;i++) {
            float tx = px - velX*i*0.6f;
            float ty = (int)y - velY*i*0.6f;
            g2.setColor(new Color(255,150,50, 60-i*12));
            g2.fillOval((int)tx-5, (int)ty-5, 10, 10);
        }

        // Ball
        g2.setColor(new Color(40,40,40));
        g2.fillOval(px-7,(int)y-7,14,14);
        g2.setColor(new Color(80,80,80));
        g2.fillOval(px-5,(int)y-5,5,5);
    }
}
