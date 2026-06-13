import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class GamePanel extends JPanel implements KeyListener {

    // ── Core ──────────────────────────────────────────────────────────────────
    private GameWindow        window;
    private javax.swing.Timer gameLoop;
    private Player            player;
    private GameMap           map;
    private int               camX = 0;
    private Set<Integer>      keys = new HashSet<>();
    private boolean           attackPressed     = false;
    private int               hitAttackCooldown = 0;

    // ── State machine ─────────────────────────────────────────────────────────
    public enum GameState { PLAYING, NAME_ENTRY, DEAD, WIN }
    private GameState state      = GameState.PLAYING;
    private int       stateTimer = 0;

    // ── Scoring ───────────────────────────────────────────────────────────────
    private int     liveScore    = 0;   // increments every frame while PLAYING
    private int     tickCount    = 0;   // total game frames (/ 60 = seconds)
    private int     finalScore   = 0;   // frozen at game end
    private int     finalSeconds = 0;   // frozen survival seconds
    private boolean wonLevel     = false;
    private int     scoreFlash   = 0;   // frames remaining for gold border flash

    // ── DB / end-screen state ─────────────────────────────────────────────────
    private boolean            newHighScore = false;
    private List<ScoreDB.Entry> leaderboard = Collections.emptyList();

    // ── Name entry ────────────────────────────────────────────────────────────
    private StringBuilder playerName = new StringBuilder();
    private static final int MAX_NAME = 12;

    // ── Particles ─────────────────────────────────────────────────────────────
    private List<Particle> particles = new ArrayList<>();

    // ═════════════════════════════════════════════════════════════════════════
    public GamePanel(GameWindow window) {
        this.window = window;
        setFocusable(true);
        addKeyListener(this);
        gameLoop = new javax.swing.Timer(16, e -> tick());
    }

    // ── Public control ────────────────────────────────────────────────────────
    public void startGame() {
        player = new Player();
        player.x = 60;
        player.y = GameMap.GROUND_Y - player.height;
        map          = new GameMap();
        keys.clear();
        state        = GameState.PLAYING;
        stateTimer   = 0;
        liveScore    = 0;
        tickCount    = 0;
        finalScore   = 0;
        finalSeconds = 0;
        wonLevel     = false;
        scoreFlash   = 0;
        newHighScore = false;
        leaderboard  = Collections.emptyList();
        playerName   = new StringBuilder();
        particles.clear();
        camX = 0;
        gameLoop.start();
        requestFocusInWindow();
    }

    public void stopGame() { gameLoop.stop(); }

    // ── Main loop ─────────────────────────────────────────────────────────────
    private void tick() {
        if (state == GameState.PLAYING) updateGame();
        else stateTimer++;
        repaint();
    }

    // ── Game update ───────────────────────────────────────────────────────────
    private void updateGame() {
        // Score: +1 per frame = ~60 pts/sec survived
        tickCount++;
        liveScore++;
        if (tickCount % 60 == 0) scoreFlash = 20;
        if (scoreFlash > 0)      scoreFlash--;

        // Attack input
        if (keys.contains(KeyEvent.VK_F) && !attackPressed) {
            player.attack();
            attackPressed = true;
        }
        if (!keys.contains(KeyEvent.VK_F)) attackPressed = false;

        player.update(keys, map.platforms, GameMap.MAP_WIDTH);

        // Camera
        int targetCam = (int)player.x - GameWindow.WIDTH / 2 + player.width / 2;
        targetCam = Math.max(0, Math.min(targetCam, GameMap.MAP_WIDTH - GameWindow.WIDTH));
        camX += (targetCam - camX) * 0.1f;

        // River death
        if (map.isInRiver(player.x + player.width / 2f, player.y + player.height))
            player.hp = 0;

        // Sword vs enemies
        Rectangle sword = player.getSwordHitbox();
        for (Enemy e : map.enemies) {
            if (!e.alive) continue;
            e.update(player, map.platforms);
            if (player.attacking && hitAttackCooldown == 0) {
                if (e.getBounds().intersects(sword)) {
                    e.takeDamage(1);
                    spawnParticles((int)e.x - camX, (int)e.y + e.height / 2,
                                   new Color(255, 180, 50), 8);
                    hitAttackCooldown = 10;
                    if (!e.alive) {          // kill bonus
                        liveScore += 50;
                        scoreFlash  = 25;
                        spawnParticles((int)e.x - camX, (int)e.y + e.height / 2,
                                       new Color(255, 100, 20), 14);
                    }
                }
            }
        }
        if (hitAttackCooldown > 0) hitAttackCooldown--;

        // Cannon balls
        for (Cannon c : map.cannons) {
            c.update(player);
            for (CannonBall b : c.balls) {
                if (!b.active) continue;
                Rectangle bw = new Rectangle((int)b.x - 7, (int)b.y - 7, 14, 14);
                if (player.getBounds().intersects(bw)) {
                    player.takeDamage(20);
                    b.active = false;
                    spawnParticles((int)b.x - camX, (int)b.y, new Color(255, 120, 20), 8);
                }
            }
        }

        // Particles
        particles.removeIf(p -> !p.alive);
        for (Particle p : particles) p.update();

        // Death check
        if (player.isDead() || player.y > GameMap.MAP_HEIGHT + 100) {
            wonLevel = false;
            endGame();
            return;
        }

        // Win check
        if (player.x + player.width >= map.goalX) {
            liveScore += 500;   // completion bonus
            scoreFlash  = 30;
            wonLevel    = true;
            endGame();
        }
    }

    // Freeze score, pre-load leaderboard preview, show name-entry overlay
    private void endGame() {
        finalScore   = liveScore;
        finalSeconds = tickCount / 60;
        leaderboard  = ScoreDB.loadAll();
        state        = GameState.NAME_ENTRY;
        stateTimer   = 0;
    }

    // Player pressed ENTER on name-entry screen — write to DB, go to end screen
    private void commitScore() {
        String name = playerName.toString().trim();
        if (name.isEmpty()) name = "HERO";
        newHighScore = ScoreDB.saveScore(name, finalScore, finalSeconds);
        leaderboard  = ScoreDB.loadAll();
        state        = wonLevel ? GameState.WIN : GameState.DEAD;
        stateTimer   = 0;
    }

    // ── Particles ─────────────────────────────────────────────────────────────
    private void spawnParticles(int sx, int sy, Color c, int count) {
        for (int i = 0; i < count; i++)
            particles.add(new Particle(sx, sy,
                (float)(Math.random() * 8 - 4),
                (float)(Math.random() * -5 - 1), c));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  PAINT
    // ═════════════════════════════════════════════════════════════════════════
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (player == null) {
            g2.setColor(Color.BLACK); g2.fillRect(0, 0, getWidth(), getHeight()); return;
        }

        map.drawBackground(g2, camX, getWidth(), getHeight());
        for (Platform p : map.platforms) p.draw(g2, camX);
        map.drawGoal(g2, camX);
        for (Enemy e    : map.enemies)  if (e.alive) e.draw(g2, camX);
        for (Cannon c   : map.cannons)  c.draw(g2, camX);
        for (Particle p : particles)    p.draw(g2, camX);
        player.draw(g2, camX);
        drawHUD(g2);

        if      (state == GameState.NAME_ENTRY) drawNameEntry(g2);
        else if (state == GameState.DEAD)       drawDeathScreen(g2);
        else if (state == GameState.WIN)        drawWinScreen(g2);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  HUD
    // ═════════════════════════════════════════════════════════════════════════
    private void drawHUD(Graphics2D g2) {
        // HP bar
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRoundRect(14, 14, 212, 24, 10, 10);
        float r = (float)player.hp / 100f;
        Color hpC = r > 0.5f ? new Color(60,200,80) : r > 0.25f ? new Color(230,180,30) : new Color(220,50,50);
        g2.setColor(hpC);
        g2.fillRoundRect(16, 16, (int)(208 * r), 20, 8, 8);
        g2.setColor(new Color(255,255,255,120));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(14, 14, 212, 24, 10, 10);
        g2.setStroke(new BasicStroke(1));
        drawHeart(g2, 20, 16);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.drawString("HP: " + player.hp + " / 100", 42, 31);

        if (player.attacking) {
            g2.setColor(new Color(255, 220, 50, 200));
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString("⚔ ATTACKING!", 16, 58);
        }

        drawScorePanel(g2);
        drawMiniMap(g2);

        g2.setColor(new Color(255, 255, 255, 90));
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.drawString("F=Attack   SPACE=Jump   S=Crouch", 16, getHeight() - 10);
    }

    private void drawHeart(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(220, 50, 50));
        g2.fillOval(x, y, 8, 8);
        g2.fillOval(x + 8, y, 8, 8);
        g2.fillPolygon(new int[]{x, x+16, x+8}, new int[]{y+6, y+6, y+18}, 3);
    }

    // Score panel — centre top
    private void drawScorePanel(Graphics2D g2) {
        int W = 200, H = 44;
        int px = getWidth() / 2 - W / 2, py = 8;

        g2.setColor(new Color(0, 0, 0, 165));
        g2.fillRoundRect(px, py, W, H, 14, 14);

        if (scoreFlash > 0) {
            float t = scoreFlash / 25f;
            g2.setColor(new Color(255, 210, 40, (int)(80 + 160 * t)));
            g2.setStroke(new BasicStroke(2.5f));
        } else {
            g2.setColor(new Color(255, 200, 40, 80));
            g2.setStroke(new BasicStroke(1.5f));
        }
        g2.drawRoundRect(px, py, W, H, 14, 14);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(new Color(255, 215, 0));
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.drawString("\u2605", px + 10, py + 29);

        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        g2.setColor(scoreFlash > 0 ? new Color(255, 240, 100) : Color.WHITE);
        g2.drawString(String.format("%06d", liveScore), px + 32, py + 30);

        int secs = tickCount / 60;
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.setColor(new Color(180, 220, 255, 210));
        g2.drawString(String.format("%02d:%02d", secs / 60, secs % 60), px + 158, py + 29);

        int best = ScoreDB.getHighScore();
        if (best > 0) {
            g2.setColor(new Color(255, 200, 50, 110));
            g2.setFont(new Font("Arial", Font.PLAIN, 9));
            String bs = "BEST " + String.format("%06d", best);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(bs, px + W / 2 - fm.stringWidth(bs) / 2, py + H + 10);
        }
    }

    private void drawMiniMap(Graphics2D g2) {
        int mmX = getWidth()-170, mmY = 14, mmW = 155, mmH = 22;
        g2.setColor(new Color(0,0,0,140));
        g2.fillRoundRect(mmX,mmY,mmW,mmH,8,8);
        g2.setColor(new Color(255,255,255,60));
        g2.drawRoundRect(mmX,mmY,mmW,mmH,8,8);
        g2.setColor(new Color(30,100,200,180));
        int[][] rivers = {{GameMap.RIVER1_START,GameMap.RIVER1_END},
                          {GameMap.RIVER2_START,GameMap.RIVER2_END},
                          {GameMap.RIVER3_START,GameMap.RIVER3_END}};
        for (int[] rv : rivers) {
            int rS=(int)((float)rv[0]/GameMap.MAP_WIDTH*mmW);
            int rE=(int)((float)rv[1]/GameMap.MAP_WIDTH*mmW);
            g2.fillRect(mmX+rS,mmY+2,rE-rS,mmH-4);
        }
        int pp=(int)((float)player.x/GameMap.MAP_WIDTH*mmW);
        g2.setColor(new Color(60,220,80));
        g2.fillRect(mmX+pp-2,mmY+5,5,mmH-10);
        int gp=(int)((float)map.goalX/GameMap.MAP_WIDTH*mmW);
        g2.setColor(new Color(255,220,50));
        g2.fillRect(mmX+gp-2,mmY+5,4,mmH-10);
        int cvW=(int)((float)GameWindow.WIDTH/GameMap.MAP_WIDTH*mmW);
        int cvX=(int)((float)camX/GameMap.MAP_WIDTH*mmW);
        g2.setColor(new Color(255,255,255,38));
        g2.fillRect(mmX+cvX,mmY+2,cvW,mmH-4);
        g2.setColor(new Color(255,255,255,150));
        g2.setFont(new Font("Arial",Font.PLAIN,9));
        g2.drawString("MAP",mmX+mmW/2-8,mmY+mmH+12);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  NAME-ENTRY OVERLAY
    // ═════════════════════════════════════════════════════════════════════════
    private void drawNameEntry(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, Math.min(210, stateTimer * 12)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (stateTimer < 6) return;

        int cx = getWidth() / 2, cy = getHeight() / 2;
        int BW = 480, BH = 320;
        int bx = cx - BW / 2, by = cy - BH / 2;

        // Card
        g2.setColor(new Color(10, 15, 45, 245));
        g2.fillRoundRect(bx, by, BW, BH, 22, 22);
        g2.setColor(new Color(255, 200, 50, 160));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(bx, by, BW, BH, 22, 22);
        g2.setStroke(new BasicStroke(1));

        // Title
        g2.setColor(new Color(255, 215, 50));
        g2.setFont(new Font("Arial", Font.BOLD, 24));
        String title = wonLevel ? "\uD83C\uDF89  LEVEL COMPLETE!  Enter Your Name"
                                : "\u2620  YOU DIED  \u2014  Enter Your Name";
        FontMetrics tfm = g2.getFontMetrics();
        g2.drawString(title, cx - tfm.stringWidth(title) / 2, by + 44);

        // Score + time summary
        g2.setColor(new Color(180, 225, 255));
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        String summary = "Score:  " + String.format("%06d", finalScore)
                        + "     Time:  " + fmt(finalSeconds);
        FontMetrics sfm = g2.getFontMetrics();
        g2.drawString(summary, cx - sfm.stringWidth(summary) / 2, by + 74);

        // Name input box
        int fw = 320, fh = 46, fx = cx - fw / 2, fy = by + 92;
        g2.setColor(new Color(20, 30, 72));
        g2.fillRoundRect(fx, fy, fw, fh, 10, 10);
        g2.setColor(new Color(255, 200, 50, 210));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(fx, fy, fw, fh, 10, 10);
        g2.setStroke(new BasicStroke(1));

        // Blinking cursor text
        String text  = playerName.toString();
        boolean blink = (stateTimer / 15) % 2 == 0;
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        FontMetrics nfm = g2.getFontMetrics();
        String shown = text + (blink ? "|" : " ");
        g2.drawString(shown, fx + fw / 2 - nfm.stringWidth(text) / 2, fy + 32);

        // Instruction
        g2.setColor(new Color(160, 200, 255, 200));
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        String hint = "Type name  \u00b7  BACKSPACE to delete  \u00b7  ENTER to confirm";
        FontMetrics hfm = g2.getFontMetrics();
        g2.drawString(hint, cx - hfm.stringWidth(hint) / 2, fy + fh + 18);

        // Leaderboard preview (top 5)
        drawLeaderPreview(g2, cx, fy + fh + 38, BW - 30);
    }

    private void drawLeaderPreview(Graphics2D g2, int cx, int topY, int w) {
        g2.setColor(new Color(255, 200, 50, 130));
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        String lbl = "\u2014\u2014  LEADERBOARD  \u2014\u2014";
        FontMetrics lfm = g2.getFontMetrics();
        g2.drawString(lbl, cx - lfm.stringWidth(lbl) / 2, topY);

        int shown = Math.min(leaderboard.size(), 5);
        if (shown == 0) {
            g2.setColor(new Color(160, 180, 215, 160));
            g2.setFont(new Font("Arial", Font.ITALIC, 12));
            String none = "No scores yet \u2014 be the first!";
            g2.drawString(none, cx - g2.getFontMetrics().stringWidth(none) / 2, topY + 20);
            return;
        }
        for (int i = 0; i < shown; i++) {
            ScoreDB.Entry e = leaderboard.get(i);
            int ry = topY + 20 + i * 20;
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.setColor(rankColor(i, 255));
            g2.drawString("#" + (i + 1), cx - w / 2, ry);
            g2.setColor(new Color(220, 235, 255));
            g2.drawString(e.name,                          cx - w / 2 + 30, ry);
            g2.setColor(new Color(255, 215, 50));
            g2.drawString(String.format("%06d", e.score),  cx + 30,         ry);
            g2.setColor(new Color(150, 195, 255));
            g2.drawString(e.formatTime(),                  cx + 115,        ry);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DEATH SCREEN
    // ═════════════════════════════════════════════════════════════════════════
    private void drawDeathScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, Math.min(185, stateTimer * 4)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (stateTimer < 25) return;

        int alpha = Math.min(255, (stateTimer - 25) * 9);
        int cx = getWidth() / 2, cy = getHeight() / 2;

        g2.setColor(new Color(220, 50, 50, alpha));
        g2.setFont(new Font("Arial", Font.BOLD, 58));
        String t = "YOU DIED";
        g2.drawString(t, cx - g2.getFontMetrics().stringWidth(t) / 2, cy - 95);

        drawEndScoreBlock(g2, cx, cy - 68, alpha);
        drawFullLeaderboard(g2, cx, cy + 5,  alpha);

        g2.setColor(new Color(255, 255, 255, alpha));
        g2.setFont(new Font("Arial", Font.PLAIN, 17));
        String sub = "ENTER = Try Again     ESC = Menu";
        g2.drawString(sub, cx - g2.getFontMetrics().stringWidth(sub) / 2, getHeight() - 22);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  WIN SCREEN
    // ═════════════════════════════════════════════════════════════════════════
    private void drawWinScreen(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, Math.min(160, stateTimer * 4)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (stateTimer < 20) return;

        int alpha = Math.min(255, (stateTimer - 20) * 9);
        int cx = getWidth() / 2, cy = getHeight() / 2;

        g2.setColor(new Color(255, 220, 50, alpha));
        g2.setFont(new Font("Arial", Font.BOLD, 54));
        String t = "YOU WIN!  \uD83C\uDF89";
        g2.drawString(t, cx - g2.getFontMetrics().stringWidth(t) / 2, cy - 95);

        drawEndScoreBlock(g2, cx, cy - 68, alpha);
        drawFullLeaderboard(g2, cx, cy + 5,  alpha);

        g2.setColor(new Color(200, 255, 200, alpha));
        g2.setFont(new Font("Arial", Font.PLAIN, 17));
        String sub = "ENTER = Main Menu";
        g2.drawString(sub, cx - g2.getFontMetrics().stringWidth(sub) / 2, getHeight() - 22);
    }

    // Shared score + time block on both end-screens
    private void drawEndScoreBlock(Graphics2D g2, int cx, int topY, int alpha) {
        int BW = 360, BH = newHighScore ? 72 : 54;
        g2.setColor(new Color(0, 0, 0, cap(alpha - 40)));
        g2.fillRoundRect(cx - BW / 2, topY, BW, BH, 12, 12);

        int ty = topY;
        if (newHighScore) {
            g2.setColor(new Color(255, 215, 0, cap(alpha)));
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            String hs = "\u2605  NEW HIGH SCORE!  \u2605";
            g2.drawString(hs, cx - g2.getFontMetrics().stringWidth(hs) / 2, ty + 18);
            ty += 18;
        }
        g2.setColor(new Color(255, 215, 50, cap(alpha)));
        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        String sc = "Score:  " + String.format("%06d", finalScore);
        g2.drawString(sc, cx - g2.getFontMetrics().stringWidth(sc) / 2, ty + 34);

        g2.setColor(new Color(180, 220, 255, cap(alpha)));
        g2.setFont(new Font("Arial", Font.PLAIN, 14));
        String tl = "Survived:  " + fmt(finalSeconds);
        g2.drawString(tl, cx - g2.getFontMetrics().stringWidth(tl) / 2, ty + 52);
    }

    // Full 10-row leaderboard on end-screens
    private void drawFullLeaderboard(Graphics2D g2, int cx, int topY, int alpha) {
        if (leaderboard.isEmpty()) return;
        int rows = Math.min(leaderboard.size(), 10);
        int LW = 440, LH = rows * 20 + 30;
        int lx = cx - LW / 2;

        g2.setColor(new Color(0, 0, 0, cap(alpha - 50)));
        g2.fillRoundRect(lx, topY, LW, LH, 12, 12);
        g2.setColor(new Color(255, 200, 50, cap(alpha / 2)));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(lx, topY, LW, LH, 12, 12);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(new Color(255, 215, 50, cap(alpha)));
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        String hdr = "LEADERBOARD";
        g2.drawString(hdr, cx - g2.getFontMetrics().stringWidth(hdr) / 2, topY + 18);

        for (int i = 0; i < rows; i++) {
            ScoreDB.Entry e = leaderboard.get(i);
            int ry = topY + 30 + i * 20;
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.setColor(rankColor(i, cap(alpha)));
            g2.drawString(String.format("#%2d", i + 1), lx + 10, ry);
            g2.setColor(new Color(225, 238, 255, cap(alpha)));
            g2.drawString(e.name,                          lx + 50,  ry);
            g2.setColor(new Color(255, 215, 50, cap(alpha)));
            g2.drawString(String.format("%06d", e.score),  lx + 210, ry);
            g2.setColor(new Color(150, 195, 255, cap(alpha)));
            g2.drawString(e.formatTime(),                  lx + 320, ry);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  KEY HANDLING
    // ═════════════════════════════════════════════════════════════════════════
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_ESCAPE) { stopGame(); window.showHome(); return; }

        if (state == GameState.NAME_ENTRY) {
            if (code == KeyEvent.VK_BACK_SPACE && playerName.length() > 0)
                playerName.deleteCharAt(playerName.length() - 1);
            else if (code == KeyEvent.VK_ENTER)
                commitScore();
            return;   // block game keys during name entry
        }

        keys.add(code);

        if (state == GameState.DEAD && code == KeyEvent.VK_ENTER)      startGame();
        else if (state == GameState.WIN && code == KeyEvent.VK_ENTER) { stopGame(); window.showHome(); }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (state != GameState.NAME_ENTRY) return;
        char c = e.getKeyChar();
        if (!Character.isISOControl(c) && c != KeyEvent.CHAR_UNDEFINED
                && playerName.length() < MAX_NAME)
            playerName.append(Character.toUpperCase(c));
    }

    @Override
    public void keyReleased(KeyEvent e) { keys.remove(e.getKeyCode()); }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String fmt(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private int cap(int v) { return Math.max(0, Math.min(255, v)); }

    private Color rankColor(int rank, int alpha) {
        switch (rank) {
            case 0:  return new Color(255, 215,   0, cap(alpha));
            case 1:  return new Color(192, 192, 192, cap(alpha));
            case 2:  return new Color(205, 127,  50, cap(alpha));
            default: return new Color(180, 200, 230, cap(alpha));
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
class Particle {
    float x, y, velX, velY;
    Color color;
    int   life  = 35;
    boolean alive = true;

    Particle(int x, int y, float vx, float vy, Color c) {
        this.x = x; this.y = y; velX = vx; velY = vy; color = c;
    }

    void update() {
        x += velX; y += velY;
        velY += 0.22f; velX *= 0.94f;
        if (--life <= 0) alive = false;
    }

    void draw(Graphics2D g2, int camX) {
        if (!alive) return;
        int alpha = (int)(255f * life / 35f);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.fillOval((int)x - camX - 3, (int)y - 3, 7, 7);
    }
}
