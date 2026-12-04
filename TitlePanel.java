
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.io.IOException;

public class TitlePanel extends JPanel implements MouseListener {
    private QuacksFrame frame;
    private Image backgroundImage;

    private Image[] rules;
    private int rulesPage = 0;

    private Rectangle playButton;
    private Rectangle helpButton;

    private Rectangle exitButton;
    private Rectangle backButton;
    private Rectangle nextButton;

    private boolean showingHelp = false;

    public TitlePanel(QuacksFrame frame) {
        this.frame = frame;

        try {
            backgroundImage = ImageIO.read(getClass().getResource("/images/background.png"));

            rules = new Image[] {
                ImageIO.read(getClass().getResource("/images/rules1.png")),
                ImageIO.read(getClass().getResource("/images/rules2.png")),
                ImageIO.read(getClass().getResource("/images/rules3.png")),
                ImageIO.read(getClass().getResource("/images/rules4.png"))
            };
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        playButton = new Rectangle();
        helpButton = new Rectangle();

        exitButton = new Rectangle();
        backButton = new Rectangle();
        nextButton = new Rectangle();

        addMouseListener(this);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Image currentImage = showingHelp ? rules[rulesPage] : backgroundImage;

        int imageWidth = currentImage.getWidth(null);
        int imageHeight = currentImage.getHeight(null);

        double scale = Math.min(
            getWidth() / (double) imageWidth,
            getHeight() / (double) imageHeight
        );

        int width = (int)(imageWidth * scale);
        int height = (int)(imageHeight * scale);

        int x = (getWidth() - width) / 2;
        int y = (getHeight() - height) / 2;

        g.drawImage(currentImage, x, y, width, height, this);

        if (showingHelp) {

            // Exit button
            exitButton.setBounds(
                x + (int)(25 * scale),
                y + (int)(34 * scale),
                (int)(60 * scale),
                (int)(50 * scale)
            );

            // Back button
            if (rulesPage > 0) {
                backButton.setBounds(
                    x + (int)(802 * scale),
                    y + (int)(9 * scale),
                    (int)(66 * scale),
                    (int)(53 * scale)
                );
            }
            else {
                backButton.setBounds(0, 0, 0, 0);
            }

            // Next button
            if (rulesPage < rules.length - 1) {
                nextButton.setBounds(
                    x + (int)(884 * scale),
                    y + (int)(9 * scale),
                    (int)(70 * scale),
                    (int)(53 * scale)
                );
            }
            else {
                nextButton.setBounds(0, 0, 0, 0);
            }
        }

        else {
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
        }
    }

    public void mouseClicked(MouseEvent e) {

        if (showingHelp) {
            if (exitButton.contains(e.getPoint())) {
                showingHelp = false;
            }
            else if (rulesPage > 0 && backButton.contains(e.getPoint())) {
                rulesPage--;
            }
            else if (rulesPage < rules.length - 1 && nextButton.contains(e.getPoint())) {
                rulesPage++;
            }

            repaint();
        }

        else if (playButton.contains(e.getPoint())) {
            frame.showSetup();
        }

        else if (helpButton.contains(e.getPoint())) {
            showingHelp = true;
            rulesPage = 0;
            repaint();
        }
    }

    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
}
