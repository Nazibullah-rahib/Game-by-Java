import java.awt.*;

public class Platform {
    public int x, y, width, height;
    public boolean isGround;
    public boolean isRock; // floating rock over river

    public Platform(int x, int y, int width, int height, boolean isGround) {
        this.x = x; this.y = y; this.width = width; this.height = height;
        this.isGround = isGround;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2, int camX) {
        int px = x - camX;
        if (px + width < -50 || px > GameWindow.WIDTH + 50) return;

        if (isRock) {
            drawRock(g2, px);
        } else if (isGround) {
            drawGround(g2, px);
        } else {
            drawPlatform(g2, px);
        }
    }

    private void drawGround(Graphics2D g2, int px) {
        // Grass top
        g2.setColor(new Color(60, 160, 60));
        g2.fillRect(px, y, width, 14);
        g2.setColor(new Color(80, 190, 70));
        for (int i = 0; i < width; i += 8) {
            g2.fillRect(px+i, y, 4, 6);
        }
        // Dirt
        g2.setColor(new Color(120, 80, 40));
        g2.fillRect(px, y + 14, width, height - 14);
        // Dirt texture
        g2.setColor(new Color(100, 65, 30));
        for (int i = 0; i < width; i += 20) {
            for (int j = 0; j < height-14; j += 20) {
                g2.fillRect(px+i+2, y+14+j+2, 10, 8);
            }
        }
        // Rocky border
        g2.setColor(new Color(80, 80, 100));
        g2.fillRect(px, y + height - 6, width, 6);
    }

    private void drawPlatform(Graphics2D g2, int px) {
        // Rocky platform (like in screenshot)
        g2.setColor(new Color(80, 90, 110));
        g2.fillRect(px, y, width, height);
        // Grass on top
        g2.setColor(new Color(60, 160, 60));
        g2.fillRect(px, y, width, 10);
        g2.setColor(new Color(80, 190, 70));
        for (int i = 0; i < width; i += 8) {
            g2.fillRect(px+i, y, 4, 5);
        }
        // Stone texture
        g2.setColor(new Color(60, 70, 90));
        for (int i = 0; i < width; i += 18) {
            g2.fillRect(px+i+1, y+12, 15, 10);
            g2.fillRect(px+i+9, y+24, 15, 10);
        }
        // Spikes on top (decoration)
        g2.setColor(new Color(90, 100, 120));
        g2.drawRect(px, y, width-1, height-1);
    }

    private void drawRock(Graphics2D g2, int px) {
        g2.setColor(new Color(100, 110, 130));
        g2.fillOval(px, y, width, height);
        g2.setColor(new Color(80, 90, 110));
        g2.fillOval(px+2, y+height/2, width-4, height/2);
        g2.setColor(new Color(130, 140, 160));
        g2.fillOval(px+5, y+4, width/3, height/4);
        // Top grass
        g2.setColor(new Color(60, 160, 60));
        g2.fillRect(px+4, y, width-8, 10);
        g2.setColor(new Color(80, 190, 70));
        for (int i = 0; i < width-8; i += 7) g2.fillRect(px+4+i, y, 4, 5);
    }
}
