import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

public class HomePanel extends JPanel implements ActionListener {
    private GameWindow window;
    private javax.swing.Timer animTimer;
    private float cloudX = 0;
    private int[] starX, starY;
    private float titleBob = 0;

    public HomePanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(GameWindow.WIDTH, GameWindow.HEIGHT));
        setLayout(null);

        starX = new int[30];
        starY = new int[30];
        for (int i = 0; i < 30; i++) {
            starX[i] = (int)(Math.random() * GameWindow.WIDTH);
            starY[i] = (int)(Math.random() * GameWindow.HEIGHT / 2);
        }

        addButton("\u25b6  PLAY",     GameWindow.HEIGHT / 2 - 10,  new Color(60, 200, 100));
        addButton("\u2699  SETTINGS", GameWindow.HEIGHT / 2 + 65,  new Color(80, 150, 220));
        addButton("\u2716  QUIT",     GameWindow.HEIGHT / 2 + 140, new Color(220, 80, 80));

        animTimer = new javax.swing.Timer(16, e -> { cloudX += 0.3f; titleBob += 0.05f; repaint(); });
        animTimer.start();
    }

    private void addButton(String text, int y, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())       g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else                              g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(255,255,255,60));
                g2.fillRoundRect(4, 4, getWidth()-8, getHeight()/2-4, 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                              (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btn.setBounds(GameWindow.WIDTH/2 - 130, y, 260, 55);
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(this);
        btn.setActionCommand(text);
        add(btn);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        if      (cmd.contains("PLAY"))     window.startGame();
        else if (cmd.contains("SETTINGS")) window.showSettings();
        else if (cmd.contains("QUIT"))     System.exit(0);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Sky gradient
        GradientPaint sky = new GradientPaint(0, 0, new Color(20,30,80), 0, getHeight(), new Color(80,140,200));
        g2.setPaint(sky);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Stars
        g2.setColor(new Color(255,255,200,180));
        for (int i = 0; i < 30; i++) {
            int sz = (i % 3 == 0) ? 3 : 2;
            g2.fillOval(starX[i], starY[i], sz, sz);
        }

        // Clouds
        drawCloud(g2, (int)(cloudX % (getWidth()+200))-100,               80,  160, 50, new Color(255,255,255,120));
        drawCloud(g2, (int)((cloudX*0.6f+300) % (getWidth()+200))-100,   140,  120, 40, new Color(255,255,255,90));
        drawCloud(g2, (int)((cloudX*0.4f+550) % (getWidth()+200))-100,    60,  200, 60, new Color(255,255,255,100));

        // Ground
        GradientPaint ground = new GradientPaint(0,getHeight()-120,new Color(50,140,50),0,getHeight(),new Color(100,70,40));
        g2.setPaint(ground);
        g2.fillRect(0, getHeight()-120, getWidth(), 120);
        g2.setColor(new Color(40,120,40));
        g2.fillRect(0, getHeight()-120, getWidth(), 18);

        // Trees
        drawPixelTree(g2, 100, getHeight()-118);
        drawPixelTree(g2, 750, getHeight()-118);
        drawPixelTree(g2, 200, getHeight()-118);
        drawPixelTree(g2, 680, getHeight()-118);

        // Title
        int bobY = (int)(Math.sin(titleBob) * 8);
        g2.setFont(new Font("Arial", Font.BOLD, 60));
        String title = "SWORD HERO";
        FontMetrics fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(title)) / 2;
        g2.setColor(new Color(0,0,0,100));
        g2.drawString(title, tx+4, 120+bobY+4);
        GradientPaint titleGrad = new GradientPaint(tx,70+bobY,new Color(255,220,50),tx,130+bobY,new Color(220,120,20));
        g2.setPaint(titleGrad);
        g2.drawString(title, tx, 120+bobY);

        // Subtitle
        g2.setColor(new Color(200,230,255));
        g2.setFont(new Font("Arial", Font.ITALIC, 18));
        String sub = "An Epic Platformer Adventure";
        g2.drawString(sub, (getWidth()-g2.getFontMetrics().stringWidth(sub))/2, 148+bobY);

        // Controls hint
        g2.setColor(new Color(180,210,255,180));
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        String hint = "\u2190 \u2192 Move   |   SPACE Jump   |   S Crouch   |   F Attack";
        g2.drawString(hint, (getWidth()-g2.getFontMetrics().stringWidth(hint))/2, getHeight()-20);

        // High-score leaderboard panel (right side)
        drawLeaderboard(g2);
    }

    // ── Leaderboard panel ─────────────────────────────────────────────────────
    private void drawLeaderboard(Graphics2D g2) {
        List<ScoreDB.Entry> entries = ScoreDB.loadAll();

        int PW = 215, PH = 205;
        int px = getWidth() - PW - 16;
        int py = getHeight() / 2 - PH / 2 - 10;

        // Card background
        g2.setColor(new Color(5, 10, 38, 215));
        g2.fillRoundRect(px, py, PW, PH, 16, 16);

        // Gold border
        g2.setColor(new Color(255, 200, 40, 145));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(px, py, PW, PH, 16, 16);
        g2.setStroke(new BasicStroke(1));

        // Header
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.setColor(new Color(255, 215, 0));
        String header = "\uD83C\uDFC6  HIGH SCORES";
        FontMetrics hfm = g2.getFontMetrics();
        g2.drawString(header, px + PW / 2 - hfm.stringWidth(header) / 2, py + 22);

        // Divider
        g2.setColor(new Color(255, 200, 40, 80));
        g2.drawLine(px + 12, py + 30, px + PW - 12, py + 30);

        if (entries.isEmpty()) {
            g2.setColor(new Color(160, 185, 215, 180));
            g2.setFont(new Font("Arial", Font.ITALIC, 12));
            String none = "No scores yet!";
            g2.drawString(none, px + PW/2 - g2.getFontMetrics().stringWidth(none)/2, py + 62);
            g2.setFont(new Font("Arial", Font.ITALIC, 11));
            String sub2 = "Play to set the first record.";
            g2.drawString(sub2, px + PW/2 - g2.getFontMetrics().stringWidth(sub2)/2, py + 82);
        } else {
            int shown = Math.min(entries.size(), 5);
            for (int i = 0; i < shown; i++) {
                ScoreDB.Entry e = entries.get(i);
                int ry = py + 50 + i * 30;

                // Highlight row for #1
                if (i == 0) {
                    g2.setColor(new Color(255, 215, 0, 18));
                    g2.fillRoundRect(px + 8, ry - 15, PW - 16, 22, 6, 6);
                }

                // Rank
                Color rc;
                switch (i) {
                    case 0: rc = new Color(255, 215,   0); break;
                    case 1: rc = new Color(192, 192, 192); break;
                    case 2: rc = new Color(205, 127,  50); break;
                    default: rc = new Color(160, 190, 220);
                }
                g2.setColor(rc);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("#" + (i + 1), px + 12, ry);

                // Name (max 8 chars)
                String name = e.name.length() > 8 ? e.name.substring(0, 8) : e.name;
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString(name, px + 38, ry);

                // Score
                g2.setColor(new Color(255, 215, 50));
                g2.setFont(new Font("Monospaced", Font.BOLD, 11));
                g2.drawString(String.format("%06d", e.score), px + 118, ry);

                // Time
                g2.setColor(new Color(140, 185, 230, 180));
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(e.formatTime(), px + 178, ry);
            }
        }

        // Footer divider + caption
        g2.setColor(new Color(255, 200, 40, 80));
        g2.drawLine(px + 12, py + PH - 26, px + PW - 12, py + PH - 26);
        g2.setColor(new Color(160, 185, 215, 130));
        g2.setFont(new Font("Arial", Font.ITALIC, 10));
        String foot = entries.isEmpty() ? "Scores saved in scores.dat"
                                        : "Top " + Math.min(entries.size(), 5) + " of all time";
        g2.drawString(foot, px + PW/2 - g2.getFontMetrics().stringWidth(foot)/2, py + PH - 10);
    }

    private void drawCloud(Graphics2D g2, int x, int y, int w, int h, Color c) {
        g2.setColor(c);
        g2.fillOval(x, y, w, h);
        g2.fillOval(x+w/4, y-h/3, w/2, h/2);
        g2.fillOval(x+w/2, y, w/2, h);
    }

    private void drawPixelTree(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(80,50,20));  g2.fillRect(x+6,  y-30, 8,  30);
        g2.setColor(new Color(40,160,40)); g2.fillRect(x,    y-60, 20, 30);
        g2.setColor(new Color(50,180,50)); g2.fillRect(x+3,  y-75, 14, 20);
        g2.setColor(new Color(60,200,60)); g2.fillRect(x+6,  y-88, 8,  16);
    }
}
