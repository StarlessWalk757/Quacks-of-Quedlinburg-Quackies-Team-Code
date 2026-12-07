import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class TitlePanel extends JPanel implements MouseListener, KeyListener {
    private final Rectangle PLAY_SPOT = new Rectangle(785, 722, 350, 178);
    private final Rectangle HELP_SPOT = new Rectangle(1688, 868, 164, 164);
    private final Rectangle EXIT_SPOT = new Rectangle(40, 45, 135, 110);
    private final Rectangle BACK_SPOT = new Rectangle(1575, 5, 145, 110);
    private final Rectangle NEXT_SPOT = new Rectangle(1740, 5, 145, 110);
    private final int FIRST_RULES_PAGE = 2;
    private final int LAST_RULES_PAGE = 26;

    private QuacksFrame frame;
    private Image backgroundImage;

    private ArrayList<Image> rules;
    private int rulesPage = 0;

    private Rectangle playButton;
    private Rectangle helpButton;

    private Rectangle exitButton;
    private Rectangle backButton;
    private Rectangle nextButton;

    private boolean showingHelp = false;
    private boolean choosingPlayers = false;
    private Rectangle[] countButtons = new Rectangle[4];
    private Rectangle cancelButton = new Rectangle();

    public TitlePanel(QuacksFrame frame) {
        this.frame = frame;

        backgroundImage = loadImage("/images/background.png");

        rules = new ArrayList<Image>();
        for (int i = FIRST_RULES_PAGE; i <= LAST_RULES_PAGE; i++) {
            Image page = loadImage("/images/" + i + ".png");
            if (page != null) {
                rules.add(page);
            }
        }

        playButton = new Rectangle();
        helpButton = new Rectangle();

        exitButton = new Rectangle();
        backButton = new Rectangle();
        nextButton = new Rectangle();

        addMouseListener(this);
        addKeyListener(this);
        setFocusable(true);
    }

    public void openPlayerPicker() {
        choosingPlayers = true;
    }

    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    private Image loadImage(String path) {
        try {
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                return ImageIO.read(url);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawScreen(g);
        if (choosingPlayers) {
            drawPlayerPicker(g);
        }
    }

    private void drawPlayerPicker(Graphics g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), getHeight());

        int w = Math.min(760, getWidth() - 40);
        int h = Math.min(330, getHeight() - 40);
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;
        g.setColor(new Color(236, 222, 190));
        g.fillRoundRect(x, y, w, h, 24, 24);
        g.setColor(new Color(110, 70, 40));
        ((Graphics2D) g).setStroke(new BasicStroke(3));
        g.drawRoundRect(x, y, w, h, 24, 24);

        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 34));
        centerText(g, "How many human players?", x + w / 2, y + 60);
        g.setFont(new Font("SansSerif", Font.PLAIN, 17));
        centerText(g, "There are always 4 cauldrons. Robots take the seats nobody uses.", x + w / 2, y + 95);
        centerText(g, "Humans take turns on this computer.", x + w / 2, y + 120);

        int bw = (w - 100) / 4;
        int bh = 110;
        for (int i = 0; i < 4; i++) {
            countButtons[i] = new Rectangle(x + 30 + i * (bw + 13), y + 145, bw, bh);
            Rectangle b = countButtons[i];
            g.setColor(Color.WHITE);
            g.fillRoundRect(b.x, b.y, b.width, b.height, 18, 18);
            g.setColor(new Color(110, 70, 40));
            ((Graphics2D) g).setStroke(new BasicStroke(2));
            g.drawRoundRect(b.x, b.y, b.width, b.height, 18, 18);
            g.setColor(new Color(60, 40, 25));
            g.setFont(new Font("Serif", Font.BOLD, 44));
            centerText(g, "" + (i + 1), b.x + b.width / 2, b.y + 55);
            g.setFont(new Font("SansSerif", Font.PLAIN, 15));
            String robots = (3 - i) == 1 ? "1 robot" : (3 - i) + " robots";
            centerText(g, (i == 0 ? "1 human" : (i + 1) + " humans") + ", " + robots, b.x + b.width / 2, b.y + 88);
        }

        cancelButton = new Rectangle(x + w / 2 - 60, y + h - 55, 120, 38);
        g.setColor(new Color(205, 195, 175));
        g.fillRoundRect(cancelButton.x, cancelButton.y, cancelButton.width, cancelButton.height, 14, 14);
        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 17));
        centerText(g, "Back", cancelButton.x + cancelButton.width / 2, cancelButton.y + 25);
        ((Graphics2D) g).setStroke(new BasicStroke(1));
    }

    private void centerText(Graphics g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }

    private void drawScreen(Graphics g) {

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        Image currentImage = showingHelp ? rules.get(rulesPage) : backgroundImage;

        if (currentImage == null) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Serif", Font.BOLD, 40));
            g.drawString("Quacks of Quedlinburg", getWidth() / 2 - 210, getHeight() / 3);
            playButton.setBounds(getWidth() / 2 - 100, getHeight() / 2, 200, 70);
            g.drawRect(playButton.x, playButton.y, playButton.width, playButton.height);
            g.drawString("PLAY", playButton.x + 50, playButton.y + 50);
            helpButton.setBounds(0, 0, 0, 0);
            return;
        }

        int imageWidth = currentImage.getWidth(null);
        int imageHeight = currentImage.getHeight(null);

        double scale = Math.min(
                getWidth() / (double) imageWidth,
                getHeight() / (double) imageHeight);

        int width = (int) (imageWidth * scale);
        int height = (int) (imageHeight * scale);

        int x = (getWidth() - width) / 2;
        int y = (getHeight() - height) / 2;

        g.drawImage(currentImage, x, y, width, height, this);

        if (showingHelp) {
            place(exitButton, EXIT_SPOT, x, y, scale);

            if (rulesPage > 0) {
                place(backButton, BACK_SPOT, x, y, scale);
            } else {
                backButton.setBounds(0, 0, 0, 0);
            }

            if (rulesPage < rules.size() - 1) {
                place(nextButton, NEXT_SPOT, x, y, scale);
            } else {
                nextButton.setBounds(0, 0, 0, 0);
            }

            g.setColor(new Color(110, 70, 40));
            g.setFont(new Font("Serif", Font.BOLD, 16));
            String pageText = "Page " + (rulesPage + 1) + " of " + rules.size();
            g.drawString(pageText, x + width - g.getFontMetrics().stringWidth(pageText) - 20, y + height - 15);
        } else {
            place(playButton, PLAY_SPOT, x, y, scale);

            if (rules.size() > 0) {
                place(helpButton, HELP_SPOT, x, y, scale);
            } else {
                helpButton.setBounds(0, 0, 0, 0);
            }
        }
    }

    private void place(Rectangle button, Rectangle spot, int x, int y, double scale) {
        button.setBounds(
                x + (int) (spot.x * scale),
                y + (int) (spot.y * scale),
                (int) (spot.width * scale),
                (int) (spot.height * scale));
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        Point p = e.getPoint();

        if (choosingPlayers) {
            for (int i = 0; i < countButtons.length; i++) {
                if (countButtons[i] != null && countButtons[i].contains(p)) {
                    frame.showSeatPicker(i + 1);
                    return;
                }
            }
            if (cancelButton.contains(p)) {
                choosingPlayers = false;
                repaint();
            }
        } else if (showingHelp) {
            if (exitButton.contains(p)) {
                showingHelp = false;
            } else if (rulesPage > 0 && backButton.contains(p)) {
                rulesPage--;
            } else if (rulesPage < rules.size() - 1 && nextButton.contains(p)) {
                rulesPage++;
            }
            repaint();
        } else if (playButton.contains(p)) {
            choosingPlayers = true;
            repaint();
        } else if (helpButton.contains(p) && rules.size() > 0) {
            showingHelp = true;
            rulesPage = 0;
            repaint();
        }
    }

    public void keyPressed(KeyEvent e) {
        if (!showingHelp) {
            return;
        }
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_RIGHT && rulesPage < rules.size() - 1) {
            rulesPage++;
        } else if (key == KeyEvent.VK_LEFT && rulesPage > 0) {
            rulesPage--;
        } else if (key == KeyEvent.VK_ESCAPE) {
            showingHelp = false;
        }
        repaint();
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }
}
