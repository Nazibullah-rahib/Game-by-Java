import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SettingsPanel extends JPanel {
    private GameWindow window;
    private JSlider volumeSlider;
    public static int volume = 80;

    public SettingsPanel(GameWindow window) {
        this.window = window;
        setLayout(null);
        setPreferredSize(new Dimension(GameWindow.WIDTH, GameWindow.HEIGHT));

        JLabel title = new JLabel("SETTINGS");
        title.setFont(new Font("Arial", Font.BOLD, 44));
        title.setForeground(new Color(255, 220, 50));
        title.setBounds(GameWindow.WIDTH/2 - 120, 60, 300, 60);
        add(title);

        JLabel volLabel = new JLabel("Volume:");
        volLabel.setFont(new Font("Arial", Font.BOLD, 20));
        volLabel.setForeground(Color.WHITE);
        volLabel.setBounds(GameWindow.WIDTH/2 - 160, 180, 120, 30);
        add(volLabel);

        volumeSlider = new JSlider(0, 100, volume);
        volumeSlider.setBounds(GameWindow.WIDTH/2 - 40, 185, 200, 30);
        volumeSlider.addChangeListener(e -> volume = volumeSlider.getValue());
        add(volumeSlider);

        JLabel ctrlLabel = new JLabel("Controls:");
        ctrlLabel.setFont(new Font("Arial", Font.BOLD, 20));
        ctrlLabel.setForeground(Color.WHITE);
        ctrlLabel.setBounds(GameWindow.WIDTH/2 - 160, 250, 200, 30);
        add(ctrlLabel);

        String[] controls = {"← / A  — Move Left", "→ / D  — Move Right",
            "SPACE  — Jump", "S / ↓  — Crouch", "F  — Sword Attack"};
        for (int i = 0; i < controls.length; i++) {
            JLabel lbl = new JLabel(controls[i]);
            lbl.setFont(new Font("Arial", Font.PLAIN, 16));
            lbl.setForeground(new Color(200, 230, 255));
            lbl.setBounds(GameWindow.WIDTH/2 - 120, 285 + i*30, 300, 25);
            add(lbl);
        }

        JButton back = makeButton("◀  BACK", new Color(80, 150, 220));
        back.setBounds(GameWindow.WIDTH/2 - 100, 445, 200, 45);
        back.addActionListener(e -> window.showHome());
        add(back);
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        GradientPaint bg = new GradientPaint(0,0,new Color(20,30,80),0,getHeight(),new Color(80,140,200));
        g2.setPaint(bg);
        g2.fillRect(0,0,getWidth(),getHeight());
        g2.setColor(new Color(255,255,255,15));
        g2.fillRoundRect(GameWindow.WIDTH/2-220, 50, 440, 430, 24, 24);
        g2.setColor(new Color(255,255,255,40));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(GameWindow.WIDTH/2-220, 50, 440, 430, 24, 24);
    }
}
