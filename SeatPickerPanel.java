import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class SeatPickerPanel extends JPanel implements MouseListener, MouseMotionListener, KeyListener {
    private final int DESIGN_WIDTH = 1280;
    private final int DESIGN_HEIGHT = 670;
    private final int BOARD_WIDTH = 310;
    private final int[] SEAT_X = { 15, 15, 955, 955 };
    private final int[] SEAT_Y = { 317, 29, 29, 317 };
    private final String[] COLOR_NAME = { "yellow", "blue", "green", "red" };
    private final String[] COLOR_LABEL = { "Yellow", "Blue", "Green", "Red" };

    private QuacksFrame frame;
    private int humans;
    private int[] owner;
    private int hover = -1;
    private ArrayList<CauldronView> views;
    private Rectangle startButton;
    private Rectangle backButton;
    private Rectangle randomButton;

    private double scale = 1;
    private int offsetX = 0;
    private int offsetY = 0;

    public SeatPickerPanel(QuacksFrame frame, int humans) {
        this.frame = frame;
        this.humans = humans;
        owner = new int[4];
        views = new ArrayList<CauldronView>();
        for (int i = 0; i < 4; i++) {
            CauldronView v = new CauldronView(null, "cauldron_" + COLOR_NAME[i] + ".png");
            v.setBounds(SEAT_X[i], SEAT_Y[i], BOARD_WIDTH, (int) (BOARD_WIDTH * v.getAspect()));
            views.add(v);
        }
        startButton = new Rectangle(530, 470, 220, 52);
        randomButton = new Rectangle(530, 536, 220, 40);
        backButton = new Rectangle(530, 590, 220, 40);

        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
        setFocusable(true);
    }

    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    private int nextToPick() {
        for (int k = 1; k <= humans; k++) {
            if (seatOf(k) < 0) {
                return k;
            }
        }
        return -1;
    }

    private int seatOf(int playerNumber) {
        for (int i = 0; i < 4; i++) {
            if (owner[i] == playerNumber) {
                return i;
            }
        }
        return -1;
    }

    private String humanName(int playerNumber) {
        if (humans == 1) {
            return "You";
        }
        return "Player " + playerNumber;
    }

    private int robotNumber(int seat) {
        int count = 0;
        for (int i = 0; i <= seat; i++) {
            if (owner[i] == 0) {
                count++;
            }
        }
        return count;
    }

    private boolean ready() {
        return nextToPick() < 0;
    }

    private void clickSeat(int seat) {
        if (owner[seat] > 0) {
            owner[seat] = 0;
        } else {
            int next = nextToPick();
            if (next > 0) {
                owner[seat] = next;
            }
        }
        repaint();
    }

    private void randomSeats() {
        for (int i = 0; i < 4; i++) {
            owner[i] = 0;
        }
        for (int k = 1; k <= humans; k++) {
            int seat = (int) (Math.random() * 4);
            while (owner[seat] != 0) {
                seat = (int) (Math.random() * 4);
            }
            owner[seat] = k;
        }
        repaint();
    }

    private void startGame() {
        if (!ready()) {
            return;
        }
        ArrayList<String> names = new ArrayList<String>();
        boolean[] human = new boolean[4];
        for (int i = 0; i < 4; i++) {
            if (owner[i] > 0) {
                names.add(humanName(owner[i]));
                human[i] = true;
            } else {
                names.add("Robot " + robotNumber(i));
            }
        }
        frame.startSeatedGame(names, human);
    }

    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        BufferedImage table = QuacksPanel.loadImage("table.png", false);
        if (table != null) {
            g.drawImage(table, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(74, 52, 38));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        scale = Math.min(getWidth() / (double) DESIGN_WIDTH, getHeight() / (double) DESIGN_HEIGHT);
        offsetX = (int) ((getWidth() - DESIGN_WIDTH * scale) / 2);
        offsetY = (int) ((getHeight() - DESIGN_HEIGHT * scale) / 2);
        AffineTransform original = g2.getTransform();
        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        for (int i = 0; i < 4; i++) {
            drawSeat(g, i);
        }
        drawMiddle(g);

        g2.setTransform(original);
    }

    private void drawSeat(Graphics g, int i) {
        CauldronView v = views.get(i);
        String line1;
        String line2;
        Color box;
        Color text = Color.WHITE;
        if (owner[i] > 0) {
            line1 = humanName(owner[i]) + "  |  " + COLOR_LABEL[i] + " cauldron";
            line2 = "Click again to give this seat back";
            box = v.turnColor().darker();
        } else if (ready()) {
            line1 = "Robot " + robotNumber(i) + "  |  " + COLOR_LABEL[i] + " cauldron";
            line2 = "This seat is played by the computer";
            box = new Color(70, 64, 58);
        } else if (hover == i) {
            line1 = humanName(nextToPick()) + ": sit here?";
            line2 = "Click to take the " + COLOR_LABEL[i].toLowerCase() + " cauldron";
            box = v.turnColor().darker().darker();
        } else {
            line1 = "Open seat  |  " + COLOR_LABEL[i] + " cauldron";
            line2 = "Click to sit here";
            box = new Color(110, 90, 70);
        }
        v.drawPreview(g, line1, line2, box, text);

        if (owner[i] == 0 && ready()) {
            Rectangle f = v.getFrameBounds();
            g.setColor(new Color(0, 0, 0, 90));
            g.fillRoundRect(f.x, f.y, f.width, f.height - v.boxHeight() - 6, 20, 20);
        }

        if (owner[i] > 0) {
            Rectangle f = v.getFrameBounds();
            String tag = humanName(owner[i]);
            g.setFont(new Font("Serif", Font.BOLD, 30));
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(tag) + 36;
            int th = 46;
            int tx = f.x + (f.width - tw) / 2;
            int ty = f.y + (f.height - v.boxHeight()) / 2 - th / 2;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(tx + 3, ty + 4, tw, th, 24, 24);
            g.setColor(v.turnColor());
            g.fillRoundRect(tx, ty, tw, th, 24, 24);
            ((Graphics2D) g).setStroke(new BasicStroke(3));
            g.setColor(Color.WHITE);
            g.drawRoundRect(tx, ty, tw, th, 24, 24);
            ((Graphics2D) g).setStroke(new BasicStroke(1));
            g.setColor(i == 0 ? new Color(50, 35, 10) : Color.WHITE);
            g.drawString(tag, tx + 18, ty + 33);
        }
    }

    private void drawMiddle(Graphics g) {
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRoundRect(375, 20, 530, 630, 24, 24);

        int next = nextToPick();
        String title;
        if (next < 0) {
            title = "Everyone has a seat!";
        } else if (humans == 1) {
            title = "Pick your cauldron";
        } else {
            title = "Player " + next + ", pick your cauldron";
        }
        g.setColor(new Color(255, 236, 180));
        g.setFont(new Font("Serif", Font.BOLD, 34));
        centerText(g, title, 640, 75);

        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.setColor(new Color(236, 222, 190));
        centerText(g, "Click a cauldron to sit there. Click it again to give it back.", 640, 108);
        centerText(g, "Robots take every seat nobody picks.", 640, 130);

        g.setFont(new Font("Serif", Font.BOLD, 20));
        g.setColor(new Color(255, 236, 180));
        centerText(g, "Seats", 640, 178);
        int y = 212;
        for (int i = 0; i < 4; i++) {
            Color c = views.get(i).turnColor();
            g.setColor(c);
            g.fillOval(470, y - 15, 18, 18);
            g.setColor(Color.WHITE);
            g.drawOval(470, y - 15, 18, 18);
            String who;
            if (owner[i] > 0) {
                who = humanName(owner[i]);
            } else if (ready()) {
                who = "Robot " + robotNumber(i);
            } else {
                who = "open";
            }
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.setColor(c);
            g.drawString(COLOR_LABEL[i], 500, y);
            g.setFont(new Font("SansSerif", Font.PLAIN, 18));
            g.setColor(owner[i] > 0 ? Color.WHITE : new Color(200, 190, 170));
            g.drawString(who, 620, y);
            y += 38;
        }

        g.setFont(new Font("SansSerif", Font.ITALIC, 14));
        g.setColor(new Color(236, 222, 190));
        centerText(g, "Turns go clockwise around the table:", 640, 390);
        centerText(g, "yellow, then blue, then green, then red.", 640, 410);

        drawButton(g, startButton, "Start Game", ready(), 22);
        drawButton(g, randomButton, "Random Seats", true, 17);
        drawButton(g, backButton, "Back", true, 17);
    }

    private void drawButton(Graphics g, Rectangle b, String label, boolean enabled, int size) {
        g.setColor(enabled ? new Color(236, 222, 190) : new Color(120, 110, 95));
        g.fillRoundRect(b.x, b.y, b.width, b.height, 14, 14);
        ((Graphics2D) g).setStroke(new BasicStroke(2));
        g.setColor(new Color(110, 70, 40));
        g.drawRoundRect(b.x, b.y, b.width, b.height, 14, 14);
        ((Graphics2D) g).setStroke(new BasicStroke(1));
        g.setColor(enabled ? new Color(60, 40, 25) : new Color(70, 60, 50));
        g.setFont(new Font("Serif", Font.BOLD, size));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, b.x + (b.width - fm.stringWidth(label)) / 2, b.y + (b.height + fm.getAscent()) / 2 - 3);
    }

    private void centerText(Graphics g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }

    private int seatAt(int x, int y) {
        for (int i = 0; i < 4; i++) {
            if (views.get(i).getFrameBounds().contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        int x = (int) ((e.getX() - offsetX) / scale);
        int y = (int) ((e.getY() - offsetY) / scale);

        int seat = seatAt(x, y);
        if (seat >= 0) {
            clickSeat(seat);
        } else if (startButton.contains(x, y)) {
            startGame();
        } else if (randomButton.contains(x, y)) {
            randomSeats();
        } else if (backButton.contains(x, y)) {
            frame.showPlayerCount();
        }
    }

    public void mouseMoved(MouseEvent e) {
        int x = (int) ((e.getX() - offsetX) / scale);
        int y = (int) ((e.getY() - offsetY) / scale);
        int seat = seatAt(x, y);
        if (seat != hover) {
            hover = seat;
            repaint();
        }
    }

    public void mouseDragged(MouseEvent e) {
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            frame.showPlayerCount();
        } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            startGame();
        }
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
        if (hover != -1) {
            hover = -1;
            repaint();
        }
    }
}
