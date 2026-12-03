import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

public class TitlePanel extends JPanel implements MouseListener {
    private QuacksFrame frame;
    private Image backgroundImage;

    private Rectangle playButton;
    private Rectangle helpButton;

    private boolean showingHelp = false;

    public TitlePanel(QuacksFrame frame) {
        this.frame = frame;

        Image backgroundImage = ImageIO.read(getClass().getResource("/images/parchment_bg.png"));

        playButton = new Rectangle();
        helpButton = new Rectangle();

        addMouseListener(this);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        int imageWidth = backgroundImage.getWidth(null);
        int imageHeight = backgroundImage.getHeight(null);

        double scale = Math.min(
            getWidth() / (double) imageWidth,
            getHeight() / (double) imageHeight
        );

        int width = (int)(imageWidth * scale);
        int height = (int)(imageHeight * scale);

        int x = (getWidth() - width) / 2;
        int y = (getHeight() - height) / 2;

        g.drawImage(backgroundImage, x, y, width, height, this);

        // Play button
        playButton.setBounds(
            x + (int)(335 * scale),
            y + (int)(309 * scale),
            (int)(150 * scale),
            (int)(75 * scale)
        );

        // Help button
        helpButton.setBounds(
            x + (int)(700 * scale),
            y + (int)(355 * scale),
            (int)(110 * scale),
            (int)(77 * scale)
        );

        if (showingHelp) {
            drawHelp(g);
        }
    }

    public void drawHelp(Graphics g) {
        g.setColor(new Color(245, 225, 175));
        g.fillRoundRect(150, 50, 516, 330, 25, 25);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Serif", Font.BOLD, 30));
        g.drawString("How to Play", 310, 100);

        g.setFont(new Font("Serif", Font.PLAIN, 18));
        g.drawString("Draw chips from your bag to fill your cauldron.", 185, 160);
        g.drawString("Watch out for white cherry bombs!", 185, 200);
        g.drawString("Too many cherry bombs will explode your pot.", 185, 240);
        g.drawString("Earn points and buy chips between rounds.", 185, 280);

        g.drawString("Click anywhere to return.", 290, 340);
    }

    public void mouseClicked(MouseEvent e) {
        if (showingHelp) {
            showingHelp = false;
            repaint();
        }
        else if (playButton.contains(e.getPoint())) {
            frame.showSetup();
        }
        else if (helpButton.contains(e.getPoint())) {
            showingHelp = true;
            repaint();
        }
    }

    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
}
