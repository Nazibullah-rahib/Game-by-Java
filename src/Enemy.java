import java.awt.*;
import java.util.List;

public abstract class Enemy {
    public float x, y;
    public int width, height;
    public int hp, maxHp;
    public boolean alive   = true;
    public boolean spawned = false;          // enemies only activate when player gets close
    public static final int SPAWN_RADIUS = 700;

    public boolean facingRight = false;
    protected float velX = 0, velY = 0;
    protected boolean onGround = false;
    protected int animFrame = 0;
    protected int animTimer = 0;
    protected int hitFlash  = 0;
    protected int dmg;
    protected int attackCooldown = 0;

    public Rectangle getBounds() { return new Rectangle((int)x, (int)y, width, height); }

    public void takeDamage(int d) {
        hp -= d;
        hitFlash = 14;
        if (hp <= 0) alive = false;
    }

    /** Call once per frame before update logic — returns true if enemy should run AI */
    protected boolean checkSpawn(Player player) {
        if (!spawned) {
            if (Math.abs(player.x - x) < SPAWN_RADIUS) spawned = true;
            else return false;
        }
        return alive;
    }

    protected void applyPhysics(List<Platform> platforms) {
        velY += 0.52f;
        if (velY > 18) velY = 18;

        // Move X first
        x += velX;
        for (Platform p : platforms) {
            Rectangle pb = p.getBounds();
            if (getBounds().intersects(pb)) {
                if (velX > 0) { x = pb.x - width; velX = -velX; facingRight = false; }
                else if (velX < 0) { x = pb.x + pb.width; velX = -velX; facingRight = true; }
            }
        }

        // Move Y next
        y += velY;
        onGround = false;
        for (Platform p : platforms) {
            Rectangle pb = p.getBounds();
            if (getBounds().intersects(pb)) {
                if (velY >= 0) { y = pb.y - height; velY = 0; onGround = true; }
                else           { y = pb.y + pb.height; velY = 0; }
            }
        }
    }

    protected Color flashColor(Color base) {
        if (hitFlash <= 0) return base;
        float t = hitFlash / 14f;
        int r = (int)(base.getRed()   + (255 - base.getRed())   * t);
        int g = (int)(base.getGreen() + (255 - base.getGreen()) * t);
        int b = (int)(base.getBlue()  + (255 - base.getBlue())  * t);
        return new Color(Math.min(r,255), Math.min(g,255), Math.min(b,255));
    }

    protected void drawHpBar(Graphics2D g2, int px, int py) {
        int bw = width + 12;
        // Shadow
        g2.setColor(new Color(0,0,0,120));
        g2.fillRoundRect(px-6, py-15, bw+2, 9, 4, 4);
        // Background
        g2.setColor(new Color(50,10,10));
        g2.fillRoundRect(px-6, py-15, bw, 8, 4, 4);
        // Fill
        int filled = Math.max(0, (int)((float)hp/maxHp * bw));
        Color barCol = hp > maxHp*0.6 ? new Color(60,210,70) : hp > maxHp*0.3 ? new Color(230,185,30) : new Color(230,50,50);
        g2.setColor(barCol);
        g2.fillRoundRect(px-6, py-15, filled, 8, 4, 4);
        // Shine
        g2.setColor(new Color(255,255,255,60));
        g2.fillRect(px-5, py-14, filled-2, 3);
        // Border
        g2.setColor(new Color(200,200,200,100));
        g2.drawRoundRect(px-6, py-15, bw, 8, 4, 4);
    }

    public abstract void update(Player player, List<Platform> platforms);
    public abstract void draw(Graphics2D g2, int camX);
}

// ========================= SAMURAI =========================
class SamuraiEnemy extends Enemy {
    private int swordFlash = 0;
    private float idleTimer = 0;

    public SamuraiEnemy(int x, int y) {
        this.x=x; this.y=y; width=30; height=44; hp=2; maxHp=2; dmg=15;
    }

    @Override
    public void update(Player player, List<Platform> platforms) {
        if (!checkSpawn(player)) return;
        animTimer++; if (animTimer>9){ animFrame=(animFrame+1)%4; animTimer=0; }
        if (hitFlash>0) hitFlash--;
        if (attackCooldown>0) attackCooldown--;
        idleTimer += 0.04f;

        float dx = player.x - x;
        float dist = Math.abs(dx);

        if (dist < 400) {
            float spd = dist < 70 ? 1.0f : 2.2f;
            if (dx > 0) { velX = spd;  facingRight = true; }
            else         { velX = -spd; facingRight = false; }
        } else {
            // Idle patrol
            velX = (float)Math.sin(idleTimer) * 0.8f;
            facingRight = velX > 0;
        }
        applyPhysics(platforms);

        if (attackCooldown==0 && getBounds().intersects(player.getBounds())) {
            player.takeDamage(dmg);
            attackCooldown = 85;
            swordFlash = 18;
        }
        if (swordFlash>0) swordFlash--;
    }

    @Override
    public void draw(Graphics2D g2, int camX) {
        if (!alive) return;
        int px=(int)x-camX, py=(int)y;
        int lo = (int)(Math.sin(animFrame * Math.PI/2) * 3);

        Color skin   = flashColor(new Color(215, 172, 118));
        Color armour = flashColor(new Color(58, 42, 108));
        Color armH   = flashColor(new Color(80, 60, 145));
        Color armD   = flashColor(new Color(38, 28, 78));
        Color helC   = flashColor(new Color(48, 48, 68));
        Color helH   = flashColor(new Color(70, 70, 98));
        Color pants  = flashColor(new Color(35, 28, 78));

        // === SHADOW ===
        g2.setColor(new Color(0,0,0,35));
        g2.fillOval(px+2, py+height-3, width-4, 6);

        // === BACK LEG ===
        g2.setColor(pants);
        int blx = facingRight ? px+4 : px+18;
        g2.fillRect(blx, py+32, 9, 12-lo);
        g2.setColor(new Color(50,30,8)); // boot
        if (facingRight) g2.fillRect(blx-1, py+43-lo, 12, 5);
        else             g2.fillRect(blx-2, py+43-lo, 12, 5);

        // === BODY ===
        // Chest armour
        g2.setColor(armour);
        g2.fillRect(px+4, py+14, 22, 24);
        // Highlight
        g2.setColor(armH);
        g2.fillRect(px+5, py+15, 10, 22);
        g2.fillRect(px+5, py+15, 20, 4);
        // Shadow side
        g2.setColor(armD);
        g2.fillRect(px+20, py+15, 5, 22);
        // Armour plates / lines
        g2.setColor(new Color(30,22,60));
        g2.fillRect(px+4, py+26, 22, 2);
        g2.fillRect(px+14, py+15, 2, 22);
        // Sash/belt
        g2.setColor(new Color(180, 35, 35));
        g2.fillRect(px+4, py+36, 22, 5);
        g2.setColor(new Color(210,55,55));
        g2.fillRect(px+5, py+37, 10, 3);

        // === FRONT LEG ===
        g2.setColor(pants);
        int flx = facingRight ? px+18 : px+4;
        g2.fillRect(flx, py+32, 9, 12+lo);
        // Knee pad
        g2.setColor(new Color(55,45,100));
        g2.fillRect(flx, py+38, 9, 4);
        // Boot
        g2.setColor(new Color(50,30,8));
        if (facingRight) g2.fillRect(flx-1, py+43+lo, 12, 5);
        else             g2.fillRect(flx-2, py+43+lo, 12, 5);
        g2.setColor(new Color(35,20,5));
        if (facingRight) g2.fillRect(flx+7, py+45+lo, 5, 3);
        else             g2.fillRect(flx-2, py+45+lo, 5, 3);

        // === HEAD / NECK ===
        g2.setColor(flashColor(new Color(195,150,100)));
        g2.fillRect(px+11, py+10, 8, 5);
        g2.setColor(skin);
        g2.fillRoundRect(px+4, py, 22, 12, 4, 4);

        // === HELMET ===
        // Kabuto main bowl
        g2.setColor(helC);
        g2.fillRect(px+2, py-4, 26, 14);
        g2.fillOval(px+2, py-4, 26, 14);
        // Helmet highlight
        g2.setColor(helH);
        g2.fillRect(px+4, py-3, 12, 4);
        // Shikoro (neck guard flaps)
        g2.setColor(flashColor(new Color(42,42,62)));
        g2.fillRect(px-2, py+6, 8, 8);
        g2.fillRect(px+24, py+6, 8, 8);
        g2.setColor(helH);
        g2.fillRect(px-1, py+7, 4, 5);
        g2.fillRect(px+25, py+7, 4, 5);
        // Maedate (crest)
        g2.setColor(new Color(195, 35, 35));
        g2.fillRect(px+12, py-12, 6, 10);
        g2.setColor(new Color(220,55,55));
        g2.fillRect(px+13, py-11, 4, 8);
        // Eyeslit
        g2.setColor(new Color(20,15,35));
        g2.fillRect(px+4, py+3, 22, 4);
        // Eyes visible through slit
        g2.setColor(new Color(220,55,55));
        if (facingRight) { g2.fillRect(px+16, py+4, 5, 2); }
        else             { g2.fillRect(px+9,  py+4, 5, 2); }

        // === ARMS ===
        // Back arm
        g2.setColor(armour);
        if (facingRight) { g2.fillRect(px+2, py+14, 6, 14); g2.setColor(skin); g2.fillRect(px+2, py+27, 6, 7); }
        else             { g2.fillRect(px+22, py+14, 6, 14); g2.setColor(skin); g2.fillRect(px+22, py+27, 6, 7); }

        // Front arm
        g2.setColor(armour);
        int aoff = swordFlash>0 ? -6 : 0;
        if (facingRight) {
            g2.fillRect(px+22, py+14+aoff, 8, 14);
            g2.setColor(skin); g2.fillRect(px+22, py+27+aoff, 8, 7);
            g2.setColor(new Color(145,115,35)); g2.fillRect(px+21, py+33+aoff, 9, 4);
        } else {
            g2.fillRect(px, py+14+aoff, 8, 14);
            g2.setColor(skin); g2.fillRect(px, py+27+aoff, 8, 7);
            g2.setColor(new Color(145,115,35)); g2.fillRect(px+1, py+33+aoff, 9, 4);
        }

        // === KATANA ===
        Color bladeC = swordFlash>0 ? new Color(255,230,80) : new Color(185,205,228);
        Color bladeS = swordFlash>0 ? new Color(255,255,160) : new Color(240,250,255);
        int kaOff = swordFlash>0 ? -5 : 0;
        if (facingRight) {
            // Tsuba (guard)
            g2.setColor(new Color(185,155,30));
            g2.fillOval(px+28, py+10+kaOff, 5, 14);
            // Blade (long katana)
            g2.setColor(bladeC);
            g2.fillRect(px+32, py+12+kaOff, 38, 5);
            // Blade back edge
            g2.setColor(bladeS);
            g2.fillRect(px+32, py+12+kaOff, 36, 1);
            // Tip
            int[] tx={px+70,px+70,px+80}; int[] ty={py+12+kaOff,py+17+kaOff,py+14+kaOff};
            g2.fillPolygon(tx,ty,3);
            // Tsuka (hilt)
            g2.setColor(new Color(65,35,8));
            g2.fillRect(px+20, py+13+kaOff, 9, 8);
            for (int i=0;i<3;i++) { g2.setColor(new Color(140,100,25)); g2.fillRect(px+21,py+14+kaOff+i*2,7,1); }
        } else {
            g2.setColor(new Color(185,155,30));
            g2.fillOval(px-3, py+10+kaOff, 5, 14);
            g2.setColor(bladeC);
            g2.fillRect(px-40, py+12+kaOff, 38, 5);
            g2.setColor(bladeS);
            g2.fillRect(px-38, py+12+kaOff, 36, 1);
            int[] tx={px-40,px-40,px-50}; int[] ty={py+12+kaOff,py+17+kaOff,py+14+kaOff};
            g2.fillPolygon(tx,ty,3);
            g2.setColor(new Color(65,35,8));
            g2.fillRect(px+1, py+13+kaOff, 9, 8);
            for (int i=0;i<3;i++) { g2.setColor(new Color(140,100,25)); g2.fillRect(px+2,py+14+kaOff+i*2,7,1); }
        }

        drawHpBar(g2, px, py);
    }
}

// ========================= CRAB =========================
class CrabEnemy extends Enemy {
    private float walkCycle = 0;
    private int pinchTimer = 0;

    public CrabEnemy(int x, int y) {
        this.x=x; this.y=y; width=44; height=30; hp=3; maxHp=3; dmg=10;
        velX=1.2f; facingRight=true;
    }

    @Override
    public void update(Player player, List<Platform> platforms) {
        if (!checkSpawn(player)) return;
        animTimer++; if(animTimer>10){ animFrame=(animFrame+1)%4; animTimer=0; }
        if (hitFlash>0) hitFlash--;
        if (attackCooldown>0) attackCooldown--;
        if (pinchTimer>0) pinchTimer--;
        walkCycle += 0.18f;

        float dx = player.x - x;
        float dist = Math.abs(dx);
        if (dist < 280) {
            float spd = dist < 80 ? 0.8f : 2.0f;
            velX = dx > 0 ? spd : -spd;
            facingRight = dx > 0;
        }
        applyPhysics(platforms);

        if (attackCooldown==0 && getBounds().intersects(player.getBounds())) {
            player.takeDamage(dmg);
            attackCooldown = 80;
            pinchTimer = 25;
        }
    }

    @Override
    public void draw(Graphics2D g2, int camX) {
        if (!alive) return;
        int px=(int)x-camX, py=(int)y;

        Color shellOuter = flashColor(new Color(215, 70, 38));
        Color shellInner = flashColor(new Color(240, 100, 55));
        Color shellDark  = flashColor(new Color(170, 45, 22));
        Color legCol     = flashColor(new Color(195, 58, 30));
        Color eyeWhite   = flashColor(Color.WHITE);

        // === SHADOW ===
        g2.setColor(new Color(0,0,0,35));
        g2.fillOval(px+4, py+height, width-8, 6);

        // === LEGS (8 legs, animated) ===
        g2.setColor(legCol);
        for (int i=0; i<4; i++) {
            float phase = walkCycle + i * (float)(Math.PI/2);
            int legOff = (int)(Math.sin(phase) * 4);
            // Left legs
            int lx = px+6+i*6;
            g2.fillRect(lx, py+18, 3, 10+legOff);
            g2.fillRect(lx-2, py+26+legOff, 6, 3);
            // Right legs
            int rx = px+width-8-i*6;
            g2.fillRect(rx, py+18, 3, 10-legOff);
            g2.fillRect(rx-2, py+26-legOff, 6, 3);
        }

        // === MAIN SHELL ===
        g2.setColor(shellOuter);
        g2.fillOval(px+2, py+2, width-4, height-4);
        // Shell highlight (top)
        g2.setColor(shellInner);
        g2.fillOval(px+6, py+4, width-16, (height-8)/2);
        // Shell pattern ridges
        g2.setColor(shellDark);
        g2.drawArc(px+8, py+6, width-20, height-12, 20, 140);
        g2.drawArc(px+12, py+8, width-26, height-16, 20, 140);
        // Shell bottom shadow
        g2.setColor(shellDark);
        g2.fillOval(px+4, py+height/2, width-8, height/2-2);

        // Underbelly
        g2.setColor(flashColor(new Color(235, 170, 120)));
        g2.fillOval(px+8, py+height/2, width-16, height/2-4);

        // === CLAWS ===
        int pinchOff = pinchTimer > 0 ? -4 : 0;
        if (facingRight) {
            // Big right claw
            g2.setColor(shellOuter);
            g2.fillOval(px+width-2, py+2+pinchOff, 18, 14);
            g2.setColor(shellInner);
            g2.fillOval(px+width, py+3+pinchOff, 10, 7);
            // Claw pincers
            g2.setColor(shellDark);
            g2.fillRect(px+width+12, py+1+pinchOff, 8, 4);
            g2.fillRect(px+width+12, py+9+pinchOff, 8, 4);
            // Gap between pincers
            if (pinchTimer>0) {
                g2.setColor(shellOuter);
                g2.fillRect(px+width+12, py+4+pinchOff, 8, 6); // closed
            }
            // Small left claw
            g2.setColor(legCol);
            g2.fillOval(px-10, py+6, 12, 10);
            g2.setColor(shellDark);
            g2.fillRect(px-12, py+5, 4, 3);
            g2.fillRect(px-12, py+10, 4, 3);
        } else {
            g2.setColor(shellOuter);
            g2.fillOval(px-16, py+2+pinchOff, 18, 14);
            g2.setColor(shellInner);
            g2.fillOval(px-14, py+3+pinchOff, 10, 7);
            g2.setColor(shellDark);
            g2.fillRect(px-20, py+1+pinchOff, 8, 4);
            g2.fillRect(px-20, py+9+pinchOff, 8, 4);
            if (pinchTimer>0) { g2.setColor(shellOuter); g2.fillRect(px-20, py+4+pinchOff, 8, 6); }
            g2.setColor(legCol);
            g2.fillOval(px+width-2, py+6, 12, 10);
            g2.setColor(shellDark);
            g2.fillRect(px+width+8, py+5, 4, 3);
            g2.fillRect(px+width+8, py+10, 4, 3);
        }

        // === EYE STALKS ===
        g2.setColor(legCol);
        int ex1 = facingRight ? px+width-10 : px+6;
        int ex2 = facingRight ? px+width-16 : px+12;
        g2.fillRect(ex1, py-8, 4, 10);
        g2.fillRect(ex2, py-6, 4, 8);
        // Eyeballs
        g2.setColor(eyeWhite);
        g2.fillOval(ex1-2, py-12, 8, 8);
        g2.fillOval(ex2-2, py-10, 8, 8);
        g2.setColor(Color.BLACK);
        g2.fillOval(ex1+(facingRight?2:0), py-10, 4, 5);
        g2.fillOval(ex2+(facingRight?2:0), py-8,  4, 5);
        g2.setColor(Color.WHITE);
        g2.fillRect(ex1+(facingRight?3:1), py-9, 1, 1);
        g2.fillRect(ex2+(facingRight?3:1), py-7, 1, 1);

        // === HP bar (show hits remaining visually) ===
        drawHpBar(g2, px, py);

        // "3 hits" indicator on first appearance
        if (hp == maxHp && hitFlash == 0 && spawned) {
            g2.setColor(new Color(255,220,50,150));
            g2.setFont(new Font("Arial", Font.BOLD, 9));
            g2.drawString("3 HIT!", px+6, py-18);
        }
    }
}

// ========================= STARFISH =========================
class StarfishEnemy extends Enemy {
    private float floatCycle = 0;
    private float spinAngle  = 0;

    public StarfishEnemy(int x, int y) {
        this.x=x; this.y=y; width=36; height=36; hp=2; maxHp=2; dmg=12;
        floatCycle = (float)(Math.random() * Math.PI * 2);
    }

    @Override
    public void update(Player player, List<Platform> platforms) {
        if (!checkSpawn(player)) return;
        animTimer++; if(animTimer>6){ animFrame=(animFrame+1)%8; animTimer=0; }
        if (hitFlash>0) hitFlash--;
        if (attackCooldown>0) attackCooldown--;
        floatCycle += 0.065f;
        spinAngle  += 0.025f;

        float dx = player.x - x;
        float dy = player.y - y;
        float dist = Math.abs(dx);

        if (dist < 320) {
            float spd = 1.6f;
            velX = dx > 0 ? spd : -spd;
            facingRight = dx > 0;
            if (Math.abs(dy) > 60) velY = dy > 0 ? 0.9f : -0.9f;
        } else {
            velX *= 0.85f;
        }

        applyPhysics(platforms);
        // Smooth float bob (doesn't collide, just visual bob)
        y += (float)Math.sin(floatCycle) * 0.9f;
    }

    @Override
    public void draw(Graphics2D g2, int camX) {
        if (!alive) return;
        int cx = (int)x - camX + width/2;
        int cy = (int)y + height/2;

        Color bodyC  = flashColor(new Color(225, 85, 130));
        Color bodyH  = flashColor(new Color(255, 130, 165));
        Color bodyD  = flashColor(new Color(185, 55, 100));
        Color tipC   = flashColor(new Color(255, 155, 185));
        Color spotC  = flashColor(new Color(255, 200, 215));

        // Glow aura
        if (hitFlash > 0) {
            g2.setColor(new Color(255,200,220,80));
            g2.fillOval(cx-22, cy-22, 44, 44);
        }

        // Rotating star body
        Graphics2D g2r = (Graphics2D)g2.create();
        g2r.translate(cx, cy);
        g2r.rotate(spinAngle);

        // Draw 5 arms
        for (int arm=0; arm<5; arm++) {
            double a = arm * Math.PI * 2 / 5 - Math.PI/2;
            int[] px5 = new int[6]; int[] py5 = new int[6];
            for (int v=0; v<6; v++) {
                double va = a + (v-3) * 0.28;
                float r = (v==0||v==5) ? 8 : (v==1||v==4) ? 10 : (v==2||v==3) ? 18 : 14;
                if (v==2||v==3) { r = 18; va = a + (v==2?-0.18:0.18); }
                else if (v==0||v==5) { r = 8; va = a + (v==0?-0.45:0.45); }
                else { r = 11; va = a + (v==1?-0.32:0.32); }
                px5[v] = (int)(Math.cos(va)*r);
                py5[v] = (int)(Math.sin(va)*r);
            }
            // Arm fill
            g2r.setColor(bodyC);
            int[] ax = { 0, px5[0], px5[1], px5[2], px5[3], px5[4], px5[5] };
            int[] ay = { 0, py5[0], py5[1], py5[2], py5[3], py5[4], py5[5] };
            g2r.fillPolygon(ax, ay, 7);

            // Arm highlight
            g2r.setColor(bodyH);
            double midA = a;
            int hx = (int)(Math.cos(midA)*10); int hy = (int)(Math.sin(midA)*10);
            g2r.fillOval(hx-3, hy-2, 6, 4);

            // Arm tip
            g2r.setColor(tipC);
            int tx = (int)(Math.cos(midA)*17); int ty2 = (int)(Math.sin(midA)*17);
            g2r.fillOval(tx-3, ty2-3, 6, 6);

            // Texture dots on arm
            g2r.setColor(spotC);
            int sx = (int)(Math.cos(midA)*9); int sy = (int)(Math.sin(midA)*9);
            g2r.fillOval(sx-1, sy-1, 3, 3);
        }

        // Centre circle
        g2r.setColor(bodyD);
        g2r.fillOval(-9, -9, 18, 18);
        g2r.setColor(bodyC);
        g2r.fillOval(-7, -7, 14, 14);
        g2r.setColor(bodyH);
        g2r.fillOval(-5, -7, 7, 5);

        g2r.dispose();

        // Eyes (fixed, not rotating)
        g2.setColor(Color.WHITE);
        g2.fillOval(cx-7, cy-4, 6, 6);
        g2.fillOval(cx+1,  cy-4, 6, 6);
        g2.setColor(Color.BLACK);
        g2.fillOval(cx-6+(facingRight?1:0), cy-3, 4, 4);
        g2.fillOval(cx+2+(facingRight?1:0), cy-3, 4, 4);
        g2.setColor(Color.WHITE);
        g2.fillRect(cx-5+(facingRight?1:0), cy-2, 1, 1);
        g2.fillRect(cx+3+(facingRight?1:0), cy-2, 1, 1);
        // Smile
        g2.setColor(new Color(185,55,100));
        g2.drawArc(cx-5, cy+1, 10, 5, 0, -180);

        drawHpBar(g2, (int)x-camX, (int)y);
    }
}
