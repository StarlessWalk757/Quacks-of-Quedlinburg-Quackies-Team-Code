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

        if (showingHelp) {
            if (exitButton.contains(p)) {
                showingHelp = false;
            } else if (rulesPage > 0 && backButton.contains(p)) {
                rulesPage--;
            } else if (rulesPage < rules.size() - 1 && nextButton.contains(p)) {
                rulesPage++;
            }
            repaint();
        } else if (playButton.contains(p)) {
            frame.startGame(1);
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
