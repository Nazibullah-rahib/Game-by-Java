import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameMap {
    public static final int MAP_WIDTH   = 16000;
    public static final int MAP_HEIGHT  = 500;
    public static final int GROUND_Y    = 370;

    // Three river crossings
    public static final int RIVER1_START = 2200;
    public static final int RIVER1_END   = 3400;
    public static final int RIVER2_START = 7000;
    public static final int RIVER2_END   = 8400;
    public static final int RIVER3_START = 12000;
    public static final int RIVER3_END   = 13500;

    public List<Platform> platforms = new ArrayList<>();
    public List<Enemy>    enemies   = new ArrayList<>();
    public List<Cannon>   cannons   = new ArrayList<>();
    public int goalX = MAP_WIDTH - 180;

    public GameMap() { buildMap(); }

    private void buildMap() {
        // ===== GROUND SECTIONS =====
        ground(0,          RIVER1_START);
        ground(RIVER1_END, RIVER2_START);
        ground(RIVER2_END, RIVER3_START);
        ground(RIVER3_END, MAP_WIDTH);

        // ===== ZONE 1: Tutorial zone (0-2200) =====
        plat(280, 310, 140, 18);
        plat(490, 270, 120, 18);
        plat(680, 310, 140, 18);
        plat(900, 255, 160, 18);
        plat(1130, 290, 130, 18);
        plat(1350, 250, 150, 18);
        plat(1600, 280, 120, 18);
        plat(1850, 310, 140, 18);
        plat(2020, 260, 120, 18);

        // ===== RIVER 1 ROCKS =====
        rock(2250, GROUND_Y-32, 85, 42);
        rock(2420, GROUND_Y-28, 80, 42);
        rock(2600, GROUND_Y-38, 75, 42);
        rock(2760, GROUND_Y-30, 85, 42);
        rock(2940, GROUND_Y-32, 80, 42);
        rock(3120, GROUND_Y-28, 88, 42);
        rock(3270, GROUND_Y-30, 80, 42);

        // ===== ZONE 2: After river 1 (3400-7000) =====
        // Lower platforms
        plat(3450, 320, 150, 18);
        plat(3680, 285, 140, 18);
        plat(3900, 310, 130, 18);
        plat(4120, 260, 160, 18);
        plat(4360, 300, 140, 18);
        plat(4580, 260, 150, 18);
        // Mid-height
        plat(4820, 230, 170, 18);
        plat(5080, 260, 140, 18);
        plat(5290, 220, 180, 18);
        plat(5540, 260, 130, 18);
        plat(5740, 300, 150, 18);
        plat(5980, 250, 160, 18);
        // High platforms
        plat(6220, 200, 200, 18);
        plat(6500, 230, 150, 18);
        plat(6720, 270, 130, 18);
        plat(6890, 300, 100, 18);

        // ===== RIVER 2 ROCKS =====
        rock(7050, GROUND_Y-35, 80, 42);
        rock(7220, GROUND_Y-30, 75, 42);
        rock(7380, GROUND_Y-40, 85, 42);
        rock(7550, GROUND_Y-30, 80, 42);
        rock(7720, GROUND_Y-35, 75, 42);
        rock(7880, GROUND_Y-30, 80, 42);
        rock(8040, GROUND_Y-38, 85, 42);
        rock(8200, GROUND_Y-28, 80, 42);

        // ===== ZONE 3: Mid-game (8400-12000) =====
        plat(8460, 320, 140, 18);
        plat(8680, 280, 150, 18);
        plat(8920, 310, 130, 18);
        plat(9150, 260, 170, 18);
        plat(9400, 230, 180, 18);
        plat(9660, 270, 150, 18);
        plat(9890, 300, 140, 18);
        plat(10120, 250, 160, 18);
        plat(10380, 210, 200, 18);
        plat(10660, 250, 140, 18);
        plat(10880, 280, 150, 18);
        plat(11120, 220, 190, 18);
        plat(11400, 260, 140, 18);
        plat(11640, 300, 150, 18);
        plat(11820, 250, 120, 18);

        // ===== RIVER 3 ROCKS (trickier spacing) =====
        rock(12050, GROUND_Y-32, 78, 42);
        rock(12210, GROUND_Y-28, 72, 42);
        rock(12370, GROUND_Y-38, 78, 42);
        rock(12530, GROUND_Y-32, 72, 42);
        rock(12700, GROUND_Y-30, 80, 42);
        rock(12860, GROUND_Y-35, 72, 42);
        rock(13030, GROUND_Y-28, 78, 42);
        rock(13200, GROUND_Y-32, 80, 42);
        rock(13360, GROUND_Y-30, 72, 42);

        // ===== ZONE 4: Final zone (13500-16000) =====
        plat(13560, 310, 150, 18);
        plat(13790, 270, 160, 18);
        plat(14030, 240, 170, 18);
        plat(14280, 300, 140, 18);
        plat(14500, 260, 150, 18);
        plat(14730, 220, 180, 18);
        plat(14990, 260, 150, 18);
        plat(15230, 290, 130, 18);
        plat(15450, 250, 160, 18);
        plat(15700, GROUND_Y-70, 200, 18);

        // ===== ENEMIES — step-by-step, sorted by x position =====
        // Zone 1: Easy intro (only samurai)
        samurai(450, GROUND_Y-44);
        samurai(820, GROUND_Y-44);
        samurai(1100, 250-44);
        samurai(1500, GROUND_Y-44);
        samurai(1900, 280-44);

        // Zone 2: Introduce crabs (~3500)
        samurai(3500, GROUND_Y-44);
        crab(3750, GROUND_Y-30);
        samurai(3950, 310-44);
        crab(4200, GROUND_Y-30);
        samurai(4450, 260-44);
        crab(4700, GROUND_Y-30);
        samurai(4950, 230-44);

        // Introduce starfish (~5000)
        starfish(5100, GROUND_Y-50);
        samurai(5300, 220-44);
        crab(5600, GROUND_Y-30);
        starfish(5850, 260-50);
        samurai(6050, GROUND_Y-44);
        crab(6350, 200-30);
        starfish(6600, GROUND_Y-50);
        samurai(6850, GROUND_Y-44);

        // Zone 3: Mix of all three — more frequent
        samurai(8500, GROUND_Y-44);
        crab(8750, GROUND_Y-30);
        starfish(9000, 260-50);
        samurai(9250, 230-44);
        crab(9500, GROUND_Y-30);
        starfish(9700, GROUND_Y-50);
        samurai(9950, 250-44);
        crab(10200, 210-30);
        starfish(10450, GROUND_Y-50);
        samurai(10700, GROUND_Y-44);
        crab(10950, GROUND_Y-30);
        starfish(11200, 220-50);
        samurai(11450, 260-44);
        crab(11700, GROUND_Y-30);
        starfish(11900, GROUND_Y-50);

        // Zone 4: Dense, final push
        samurai(13600, GROUND_Y-44);
        crab(13800, GROUND_Y-30);
        samurai(14000, 240-44);
        starfish(14200, GROUND_Y-50);
        crab(14400, GROUND_Y-30);
        samurai(14600, 220-44);
        starfish(14800, GROUND_Y-50);
        crab(15000, GROUND_Y-30);
        samurai(15200, GROUND_Y-44);
        crab(15400, 250-30);
        starfish(15600, GROUND_Y-50);
        samurai(15750, GROUND_Y-70-44); // high platform guardian

        // ===== CANNONS =====
        // Zone 1
        cannon(950,  GROUND_Y-50, true);
        cannon(1650, GROUND_Y-50, false);

        // Zone 2
        cannon(3800, GROUND_Y-50, true);
        cannon(4500, GROUND_Y-50, false);
        cannon(5200, GROUND_Y-50, true);
        cannon(5900, GROUND_Y-50, false);
        cannon(6600, GROUND_Y-50, true);

        // Zone 3
        cannon(8700, GROUND_Y-50, false);
        cannon(9400, GROUND_Y-50, true);
        cannon(10100, GROUND_Y-50, false);
        cannon(10800, GROUND_Y-50, true);
        cannon(11500, GROUND_Y-50, false);

        // Zone 4
        cannon(13700, GROUND_Y-50, true);
        cannon(14300, GROUND_Y-50, false);
        cannon(14900, GROUND_Y-50, true);
        cannon(15500, GROUND_Y-50, false);
    }

    // ===== Helpers =====
    private void ground(int x, int endX)      { platforms.add(new Platform(x, GROUND_Y, endX-x, 130, true)); }
    private void plat(int x,int y,int w,int h){ platforms.add(new Platform(x,y,w,h,false)); }
    private void rock(int x,int y,int w,int h){ Platform p=new Platform(x,y,w,h,false); p.isRock=true; platforms.add(p); }
    private void samurai(int x, int y)        { enemies.add(new SamuraiEnemy(x,y)); }
    private void crab(int x, int y)           { enemies.add(new CrabEnemy(x,y)); }
    private void starfish(int x, int y)       { enemies.add(new StarfishEnemy(x,y)); }
    private void cannon(int x,int y,boolean r){ cannons.add(new Cannon(x,y,r)); }

    // ===== Rendering =====
    public void drawBackground(Graphics2D g2, int camX, int screenW, int screenH) {
        // Determine zone for background tint
        float zoneProgress = Math.min(1f, (float)camX / (MAP_WIDTH - screenW));
        Color skyTop    = lerp(new Color(120,170,220), new Color(60,30,80), zoneProgress);
        Color skyBottom = lerp(new Color(190,215,245), new Color(120,80,140), zoneProgress);

        GradientPaint sky = new GradientPaint(0,0,skyTop,0,screenH,skyBottom);
        g2.setPaint(sky); g2.fillRect(0,0,screenW,screenH);

        // Far mountains (parallax 0.15)
        int mOff = (int)(camX * 0.15f);
        g2.setColor(lerp(new Color(155,175,155,130), new Color(90,60,110,130), zoneProgress));
        for (int i=-1; i<6; i++) {
            int mx = i*550 - mOff%550;
            drawMountain(g2, mx, 270, 320, 180);
            drawMountain(g2, mx+180, 290, 220, 150);
        }

        // Near hills (parallax 0.3)
        int hOff = (int)(camX * 0.3f);
        g2.setColor(lerp(new Color(80,140,80,150), new Color(50,35,80,150), zoneProgress));
        for (int i=-1; i<6; i++) {
            int hx = i*400 - hOff%400;
            drawMountain(g2, hx, 330, 260, 120);
        }

        // Clouds (parallax 0.4)
        long t = System.currentTimeMillis();
        g2.setColor(new Color(255,255,255,170));
        drawCloud2(g2, (int)((180 + t/65f) % (screenW+200))-100, 50);
        drawCloud2(g2, (int)((450 + t/90f) % (screenW+200))-100, 35);
        drawCloud2(g2, (int)((720 + t/55f) % (screenW+200))-100, 70);
        drawCloud2(g2, (int)((50  + t/75f) % (screenW+200))-100, 45);
        drawCloud2(g2, (int)((850 + t/85f) % (screenW+200))-100, 25);

        // Draw all three rivers
        drawRiver(g2, camX, screenH, RIVER1_START, RIVER1_END, t);
        drawRiver(g2, camX, screenH, RIVER2_START, RIVER2_END, t);
        drawRiver(g2, camX, screenH, RIVER3_START, RIVER3_END, t);
    }

    private void drawRiver(Graphics2D g2, int camX, int screenH, int rStart, int rEnd, long t) {
        int rx = rStart - camX;
        int rw = rEnd - rStart;
        if (rx + rw < 0 || rx > GameWindow.WIDTH) return;

        // Water
        GradientPaint water = new GradientPaint(rx, GROUND_Y, new Color(25,90,200), rx, screenH, new Color(8,42,145));
        g2.setPaint(water);
        g2.fillRect(rx, GROUND_Y, rw, screenH - GROUND_Y);

        // Depth shimmer at top
        g2.setColor(new Color(60,150,255,60));
        g2.fillRect(rx, GROUND_Y, rw, 12);

        // Animated wave ripples
        g2.setColor(new Color(255,255,255,55));
        for (int wx=rx; wx<rx+rw; wx+=35) {
            int waveY = GROUND_Y + 18 + (int)(Math.sin((wx*0.04 + t/25.0))*7);
            g2.fillOval(wx, waveY, 28, 7);
            int waveY2 = GROUND_Y + 35 + (int)(Math.sin((wx*0.03 + t/35.0 + 1.5))*5);
            g2.fillOval(wx+15, waveY2, 20, 5);
        }

        // Danger text
        g2.setColor(new Color(255,255,255,110));
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        String warn = "⚠ DEEP WATER — Jump the rocks!";
        g2.drawString(warn, rx + rw/2 - g2.getFontMetrics().stringWidth(warn)/2, GROUND_Y + 50);
    }

    private Color lerp(Color a, Color b, float t) {
        t = Math.max(0,Math.min(1,t));
        return new Color(
            (int)(a.getRed()  +(b.getRed()  -a.getRed())  *t),
            (int)(a.getGreen()+(b.getGreen()-a.getGreen())*t),
            (int)(a.getBlue() +(b.getBlue() -a.getBlue()) *t),
            (int)(a.getAlpha()+(b.getAlpha()-a.getAlpha())*t));
    }

    private void drawMountain(Graphics2D g2, int x, int y, int w, int h) {
        g2.fillPolygon(new int[]{x, x+w/2, x+w}, new int[]{y+h, y, y+h}, 3);
        // Snow cap
        g2.setColor(new Color(255,255,255,60));
        g2.fillPolygon(new int[]{x+w/2-18,x+w/2,x+w/2+18}, new int[]{y+30,y,y+30}, 3);
    }

    private void drawCloud2(Graphics2D g2, int x, int y) {
        g2.fillOval(x, y, 90, 38);
        g2.fillOval(x+22, y-16, 55, 32);
        g2.fillOval(x+55, y, 65, 35);
        g2.fillOval(x+10, y+8, 40, 20);
    }

    public void drawGoal(Graphics2D g2, int camX) {
        int px = goalX - camX;
        if (px > GameWindow.WIDTH + 100 || px < -200) return;

        // Glow
        g2.setColor(new Color(255,230,50,30));
        g2.fillOval(px-50, GROUND_Y-200, 160, 250);
        g2.setColor(new Color(255,230,50,20));
        g2.fillOval(px-80, GROUND_Y-220, 220, 280);

        // Pole
        g2.setColor(new Color(140,110,70));
        g2.fillRect(px+3, GROUND_Y-160, 8, 160);
        g2.setColor(new Color(170,140,90));
        g2.fillRect(px+3, GROUND_Y-160, 4, 160);

        // Flag
        g2.setColor(new Color(220,45,45));
        int[] fx={px+11,px+11,px+62}; int[] fy={GROUND_Y-160,GROUND_Y-122,GROUND_Y-141};
        g2.fillPolygon(fx,fy,3);
        // Flag stripes
        g2.setColor(new Color(255,255,255,120));
        g2.fillRect(px+11,GROUND_Y-155,51,6);
        // Goal text on flag
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial",Font.BOLD,12));
        g2.drawString("GOAL",px+16,GROUND_Y-137);

        // Base
        g2.setColor(new Color(100,75,40));
        g2.fillRect(px-8, GROUND_Y-4, 30, 10);
        g2.setColor(new Color(130,100,55));
        g2.fillRect(px-8, GROUND_Y-4, 30, 4);
    }

    /** Check if world position is inside a river (for death detection) */
    public boolean isInRiver(float wx, float wy) {
        if (wy < GROUND_Y + 5) return false;
        return (wx > RIVER1_START && wx < RIVER1_END)
            || (wx > RIVER2_START && wx < RIVER2_END)
            || (wx > RIVER3_START && wx < RIVER3_END);
    }
}
