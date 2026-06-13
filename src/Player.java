import java.awt.*;
import java.awt.event.*;
import java.util.Set;

public class Player {
    public float x, y;
    public float velX = 0, velY = 0;
    public int width = 32, height = 52;
    public int hp = 100;
    public boolean onGround = false;
    public boolean facingRight = true;
    public boolean crouching = false;
    public boolean attacking = false;
    public int attackTimer = 0;
    public static final int ATTACK_DURATION = 20;
    private int invincibleTimer = 0;
    public static final int INVINCIBLE_DURATION = 70;
    private int animFrame = 0;
    private int animTimer = 0;
    private boolean moving = false;
    private float runCycle = 0;

    public Rectangle getSwordHitbox() {
        if (!attacking) return new Rectangle(0, 0, 0, 0);
        if (facingRight) return new Rectangle((int)x + width,  (int)y + 8, 44, 24);
        else             return new Rectangle((int)x - 44,     (int)y + 8, 44, 24);
    }

    public Rectangle getBounds() {
        if (crouching) return new Rectangle((int)x + 4, (int)y + 24, width - 8, height - 24);
        return new Rectangle((int)x + 4, (int)y, width - 8, height);
    }

    public void update(Set<Integer> keys, java.util.List<Platform> platforms, int mapWidth) {
        float speed = 4.0f;
        float jumpForce = -14f;
        float gravity = 0.58f;

        boolean left  = keys.contains(KeyEvent.VK_LEFT)  || keys.contains(KeyEvent.VK_A);
        boolean right = keys.contains(KeyEvent.VK_RIGHT) || keys.contains(KeyEvent.VK_D);
        boolean jump  = keys.contains(KeyEvent.VK_SPACE);
        boolean crouch= keys.contains(KeyEvent.VK_S)     || keys.contains(KeyEvent.VK_DOWN);

        crouching = crouch && onGround;
        moving = (left || right) && !crouching;

        if (!crouching) {
            if (left)       { velX = -speed; facingRight = false; }
            else if (right) { velX =  speed; facingRight = true; }
            else            { velX *= 0.72f; }
        } else { velX *= 0.55f; }

        if (jump && onGround) { velY = jumpForce; onGround = false; }
        velY += gravity;
        if (velY > 18) velY = 18;

        // Move X first, resolve X collisions
        x += velX;
        if (x < 0) x = 0;
        if (x + width > mapWidth) x = mapWidth - width;
        for (Platform p : platforms) {
            Rectangle pb = p.getBounds();
            if (getBounds().intersects(pb)) {
                if (velX > 0) { x = pb.x - width; velX = 0; }
                else if (velX < 0) { x = pb.x + pb.width; velX = 0; }
            }
        }

        // Move Y next, resolve Y collisions
        y += velY;
        onGround = false;
        for (Platform p : platforms) {
            Rectangle pb = p.getBounds();
            if (getBounds().intersects(pb)) {
                if (velY >= 0) { y = pb.y - height; velY = 0; onGround = true; }
                else           { y = pb.y + pb.height; velY = 0; }
            }
        }

        if (attacking) { attackTimer--; if (attackTimer <= 0) attacking = false; }
        if (invincibleTimer > 0) invincibleTimer--;
        if (moving) runCycle += 0.22f;
        animTimer++;
        if (animTimer > 7) { animFrame = (animFrame + 1) % 4; animTimer = 0; }
    }

    public void attack() {
        if (!attacking) { attacking = true; attackTimer = ATTACK_DURATION; }
    }

    public void takeDamage(int dmg) {
        if (invincibleTimer > 0) return;
        hp -= dmg; if (hp < 0) hp = 0;
        invincibleTimer = INVINCIBLE_DURATION;
    }

    public boolean isInvincible() { return invincibleTimer > 0; }
    public boolean isDead()       { return hp <= 0; }

    public void draw(Graphics2D g2, int camX) {
        int px = (int)x - camX;
        int py = (int)y;
        if (invincibleTimer > 0 && (invincibleTimer / 4) % 2 == 0) return;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (crouching) drawCrouching(g2, px, py);
        else           drawStanding(g2, px, py);
        if (attacking) drawSword(g2, px, py);
    }

    private void drawStanding(Graphics2D g2, int px, int py) {
        float legSwing = moving ? (float)Math.sin(runCycle) * 7f : 0f;

        // Shadow
        g2.setColor(new Color(0,0,0,40));
        g2.fillOval(px+4, py+height-4, width-8, 6);

        // Cape behind body
        drawCape(g2, px, py, false);

        // Back leg
        drawLeg(g2, px, py, facingRight ? px+8:px+20, py+36, -(int)legSwing, false);

        // Body armour
        g2.setColor(new Color(50, 75, 170));
        g2.fillRect(px+5, py+18, 22, 24);
        // Armour chest highlight
        g2.setColor(new Color(75, 110, 210));
        g2.fillRect(px+6, py+19, 20, 5);
        g2.fillRect(px+6, py+19, 5, 22);
        // Dark shadow side
        g2.setColor(new Color(35, 55, 140));
        g2.fillRect(px+22, py+19, 4, 22);
        // Armour centre line
        g2.setColor(new Color(40, 65, 155));
        g2.fillRect(px+15, py+19, 2, 22);
        // Rivets
        g2.setColor(new Color(185, 165, 55));
        g2.fillRect(px+8, py+22, 3, 3);
        g2.fillRect(px+21,py+22, 3, 3);
        g2.fillRect(px+8, py+34, 3, 3);
        g2.fillRect(px+21,py+34, 3, 3);
        // Belt
        g2.setColor(new Color(90, 58, 12));
        g2.fillRect(px+5, py+40, 22, 5);
        g2.setColor(new Color(195, 165, 35));
        g2.fillRect(px+13, py+40, 6, 5);
        g2.setColor(new Color(220, 195, 60));
        g2.fillRect(px+14, py+41, 4, 3);

        // Front leg
        drawLeg(g2, px, py, facingRight ? px+20:px+8, py+36, (int)legSwing, true);

        // Neck
        g2.setColor(new Color(215, 170, 115));
        g2.fillRect(px+12, py+12, 8, 7);

        // Head face
        g2.setColor(new Color(230, 185, 125));
        g2.fillRoundRect(px+4, py+1, 24, 18, 5, 5);
        // Jaw shadow
        g2.setColor(new Color(200, 158, 108));
        g2.fillRect(px+5, py+14, 22, 5);

        // Ear
        g2.setColor(new Color(215, 170, 115));
        if (facingRight) g2.fillRect(px+4, py+8, 3, 6);
        else             g2.fillRect(px+25, py+8, 3, 6);

        // Hair
        g2.setColor(new Color(65, 38, 10));
        g2.fillRect(px+4, py+1, 24, 7);
        if (facingRight) {
            g2.fillRect(px+4, py+1, 5, 14);
            g2.fillRect(px+24, py+1, 4, 10);
        } else {
            g2.fillRect(px+4, py+1, 4, 10);
            g2.fillRect(px+23, py+1, 5, 14);
        }
        // Hair highlight
        g2.setColor(new Color(100, 62, 20));
        g2.fillRect(px+9, py+2, 7, 3);

        // Eyes
        drawEyes(g2, px, py+8, facingRight);

        // Mouth
        g2.setColor(new Color(170, 90, 70));
        if (attacking) {
            // Fierce expression
            g2.fillRect(px+11, py+14, 10, 2);
            g2.setColor(new Color(65,38,10));
            if (facingRight) g2.fillRect(px+14, py+6, 8, 2);
            else             g2.fillRect(px+10, py+6, 8, 2);
        } else {
            g2.fillRect(px+13, py+14, 7, 2);
        }

        // Arms
        drawArm(g2, px, py, (float)Math.sin(runCycle)*5f);

        // Cape front
        drawCape(g2, px, py, true);

        // Shoulder pads
        g2.setColor(new Color(35, 60, 150));
        g2.fillOval(px+2,  py+17, 13, 9);
        g2.fillOval(px+17, py+17, 13, 9);
        g2.setColor(new Color(65, 100, 200));
        g2.fillOval(px+3,  py+17, 8, 5);
        g2.fillOval(px+19, py+17, 8, 5);
        // Shoulder rivets
        g2.setColor(new Color(185, 165, 55));
        g2.fillRect(px+7,  py+19, 2, 2);
        g2.fillRect(px+23, py+19, 2, 2);
    }

    private void drawEyes(Graphics2D g2, int px, int py, boolean right) {
        if (right) {
            g2.setColor(new Color(240,240,240));
            g2.fillRect(px+14, py, 9, 6);
            g2.setColor(new Color(30, 90, 195));
            g2.fillRect(px+15, py+1, 5, 4);
            g2.setColor(Color.BLACK);
            g2.fillRect(px+16, py+2, 3, 3);
            g2.setColor(new Color(255,255,255,200));
            g2.fillRect(px+18, py+2, 1, 1);
            g2.setColor(new Color(60,35,8));
            g2.fillRect(px+14, py-2, 9, 2);
        } else {
            g2.setColor(new Color(240,240,240));
            g2.fillRect(px+9, py, 9, 6);
            g2.setColor(new Color(30, 90, 195));
            g2.fillRect(px+10, py+1, 5, 4);
            g2.setColor(Color.BLACK);
            g2.fillRect(px+11, py+2, 3, 3);
            g2.setColor(new Color(255,255,255,200));
            g2.fillRect(px+13, py+2, 1, 1);
            g2.setColor(new Color(60,35,8));
            g2.fillRect(px+9, py-2, 9, 2);
        }
    }

    private void drawLeg(Graphics2D g2, int px, int py, int lx, int ly, int angle, boolean front) {
        double rad = Math.toRadians(angle);
        int thighEndX = lx + (int)(Math.sin(rad) * 12);
        int thighEndY = ly + 12;
        int shinEndX  = thighEndX + (int)(Math.sin(-rad * 0.5) * 10);
        int shinEndY  = thighEndY + 10;

        // Thigh
        g2.setColor(front ? new Color(42,42,128) : new Color(30,30,100));
        g2.fillRect(thighEndX-5, ly, 10, 13);
        if (front) { g2.setColor(new Color(60,60,155)); g2.fillRect(thighEndX-4, ly, 4, 13); }

        // Shin
        g2.setColor(front ? new Color(32,32,110) : new Color(24,24,88));
        g2.fillRect(shinEndX-5, thighEndY, 10, 10);

        // Boot
        g2.setColor(new Color(65, 40, 10));
        if (facingRight) g2.fillRect(shinEndX-5, shinEndY, 14, 6);
        else             g2.fillRect(shinEndX-9, shinEndY, 14, 6);
        // Boot toe cap
        g2.setColor(new Color(45, 28, 7));
        if (facingRight) g2.fillRect(shinEndX+5, shinEndY+2, 4, 4);
        else             g2.fillRect(shinEndX-9, shinEndY+2, 4, 4);
        // Boot highlight
        g2.setColor(new Color(90, 60, 20));
        if (facingRight) g2.fillRect(shinEndX-4, shinEndY, 6, 2);
        else             g2.fillRect(shinEndX, shinEndY, 6, 2);
    }

    private void drawArm(Graphics2D g2, int px, int py, float swing) {
        // Back arm
        g2.setColor(new Color(50, 75, 165));
        if (facingRight) { g2.fillRect(px+2, py+18, 7, 16); g2.setColor(new Color(215,170,115)); g2.fillRect(px+2, py+32, 7, 8); }
        else             { g2.fillRect(px+23, py+18, 7, 16); g2.setColor(new Color(215,170,115)); g2.fillRect(px+23, py+32, 7, 8); }

        // Front (sword) arm
        int aOff = attacking ? -8 : (int)(swing * 0.5f);
        g2.setColor(new Color(60, 90, 190));
        if (facingRight) {
            g2.fillRect(px+23, py+18+aOff, 8, 16);
            g2.setColor(new Color(215,170,115)); g2.fillRect(px+23, py+32+aOff, 8, 8);
            g2.setColor(new Color(155,125,55));  g2.fillRect(px+22, py+38+aOff, 10, 5);
            g2.setColor(new Color(175,145,65));  g2.fillRect(px+23, py+38+aOff, 4, 3);
        } else {
            g2.fillRect(px+1, py+18+aOff, 8, 16);
            g2.setColor(new Color(215,170,115)); g2.fillRect(px+1, py+32+aOff, 8, 8);
            g2.setColor(new Color(155,125,55));  g2.fillRect(px, py+38+aOff, 10, 5);
            g2.setColor(new Color(175,145,65));  g2.fillRect(px+5, py+38+aOff, 4, 3);
        }
    }

    private void drawCape(Graphics2D g2, int px, int py, boolean front) {
        if (front) {
            g2.setColor(new Color(185, 22, 22, 190));
            if (facingRight) { int[] cx={px+5,px+7,px+1}; int[] cy={py+20,py+44,py+48}; g2.fillPolygon(cx,cy,3); }
            else             { int[] cx={px+27,px+25,px+31}; int[] cy={py+20,py+44,py+48}; g2.fillPolygon(cx,cy,3); }
        } else {
            g2.setColor(new Color(195, 28, 28, 220));
            if (facingRight) {
                int[] cx={px+7,px+9,px-5}; int[] cy={py+18,py+46,py+52}; g2.fillPolygon(cx,cy,3);
                g2.setColor(new Color(150,18,18,180));
                int[] ix={px+7,px+8,px+0}; int[] iy={py+22,py+46,py+50}; g2.fillPolygon(ix,iy,3);
            } else {
                int[] cx={px+25,px+23,px+37}; int[] cy={py+18,py+46,py+52}; g2.fillPolygon(cx,cy,3);
                g2.setColor(new Color(150,18,18,180));
                int[] ix={px+25,px+24,px+32}; int[] iy={py+22,py+46,py+50}; g2.fillPolygon(ix,iy,3);
            }
        }
    }

    private void drawCrouching(Graphics2D g2, int px, int py) {
        int cy = py + 24;
        g2.setColor(new Color(0,0,0,40));
        g2.fillOval(px+4, py+height-4, width-8, 6);

        // Cape
        g2.setColor(new Color(195, 28, 28, 200));
        if (facingRight) g2.fillRect(px, cy+8, 8, 18);
        else             g2.fillRect(px+24, cy+8, 8, 18);

        // Legs
        g2.setColor(new Color(32,32,110));
        g2.fillRect(px+4, cy+10, 11, 12);
        g2.fillRect(px+17, cy+10, 11, 12);
        g2.setColor(new Color(65, 40, 10));
        g2.fillRect(px+2, cy+20, 13, 6);
        g2.fillRect(px+17, cy+20, 13, 6);

        // Body
        g2.setColor(new Color(50, 75, 170));
        g2.fillRect(px+4, cy, 24, 14);
        g2.setColor(new Color(75, 110, 210));
        g2.fillRect(px+5, cy+1, 22, 5);

        // Head lower
        g2.setColor(new Color(230, 185, 125));
        g2.fillRoundRect(px+4, cy-14, 24, 16, 5, 5);
        g2.setColor(new Color(65, 38, 10));
        g2.fillRect(px+4, cy-14, 24, 6);

        drawEyes(g2, px, cy-6, facingRight);

        // Arm with sword grip
        g2.setColor(new Color(60, 90, 190));
        g2.fillRect(facingRight?px+22:px+2, cy+2, 8, 10);
        g2.setColor(new Color(155,125,55));
        g2.fillRect(facingRight?px+21:px+1, cy+10, 10, 4);
    }

    private void drawSword(Graphics2D g2, int px, int py) {
        int armY = crouching ? py+26 : py+22;

        // Swing arc trail
        if (attackTimer > 8) {
            g2.setColor(new Color(140, 195, 255, 45));
            if (facingRight) g2.fillArc(px+width-10, armY-22, 90, 75, -20, 65);
            else             g2.fillArc(px-80, armY-22, 90, 75, 135, 65);
        }

        if (facingRight) {
            // Hilt
            g2.setColor(new Color(75, 45, 8));
            g2.fillRect(px+width+1, armY+2, 12, 12);
            for (int i=0;i<4;i++) { g2.setColor(i%2==0?new Color(145,105,28):new Color(90,55,10)); g2.fillRect(px+width+2,armY+3+i*3,10,2); }
            // Pommel
            g2.setColor(new Color(195, 168, 38));
            g2.fillOval(px+width+1, armY+11, 8, 8);
            g2.setColor(new Color(220,200,55)); g2.fillOval(px+width+2,armY+12,4,4);
            // Crossguard
            g2.setColor(new Color(195, 168, 38));
            g2.fillRect(px+width+12, armY-5, 6, 22);
            g2.setColor(new Color(220,200,55)); g2.fillRect(px+width+13,armY-4,4,5);
            g2.setColor(new Color(160,138,28)); g2.fillRect(px+width+13,armY+12,4,5);
            // Blade
            g2.setColor(new Color(190, 212, 238));
            g2.fillRect(px+width+18, armY+2, 36, 9);
            // Blade fuller
            g2.setColor(new Color(155, 180, 215));
            g2.fillRect(px+width+18, armY+5, 34, 3);
            // Shine
            g2.setColor(new Color(255,255,255,200));
            g2.fillRect(px+width+18, armY+2, 34, 2);
            // Edge
            g2.setColor(new Color(220,235,255));
            g2.fillRect(px+width+18, armY+10, 34, 1);
            // Tip
            int[] tx={px+width+53,px+width+53,px+width+65};
            int[] ty={armY+2,armY+11,armY+6};
            g2.setColor(new Color(190,212,238)); g2.fillPolygon(tx,ty,3);
            g2.setColor(new Color(255,255,255,180)); g2.drawLine(px+width+53,armY+3,px+width+63,armY+6);
        } else {
            g2.setColor(new Color(75, 45, 8));
            g2.fillRect(px-13, armY+2, 12, 12);
            for (int i=0;i<4;i++) { g2.setColor(i%2==0?new Color(145,105,28):new Color(90,55,10)); g2.fillRect(px-12,armY+3+i*3,10,2); }
            g2.setColor(new Color(195, 168, 38));
            g2.fillOval(px-9, armY+11, 8, 8);
            g2.setColor(new Color(220,200,55)); g2.fillOval(px-8,armY+12,4,4);
            g2.setColor(new Color(195, 168, 38));
            g2.fillRect(px-18, armY-5, 6, 22);
            g2.setColor(new Color(220,200,55)); g2.fillRect(px-17,armY-4,4,5);
            g2.setColor(new Color(160,138,28)); g2.fillRect(px-17,armY+12,4,5);
            g2.setColor(new Color(190, 212, 238));
            g2.fillRect(px-54, armY+2, 36, 9);
            g2.setColor(new Color(155, 180, 215)); g2.fillRect(px-52,armY+5,34,3);
            g2.setColor(new Color(255,255,255,200)); g2.fillRect(px-52,armY+2,34,2);
            g2.setColor(new Color(220,235,255)); g2.fillRect(px-52,armY+10,34,1);
            int[] tx={px-53,px-53,px-65};
            int[] ty={armY+2,armY+11,armY+6};
            g2.setColor(new Color(190,212,238)); g2.fillPolygon(tx,ty,3);
        }
    }
}
