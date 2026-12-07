import java.util.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;

public class CauldronZoomPanel extends JPanel implements MouseListener, KeyListener, ActionListener {
    private final int DESIGN_WIDTH = 1280;
    private final int DESIGN_HEIGHT = 670;
    private final int SIDE_X = 1035;
    private final int SIDE_WIDTH = 215;
    private final String[] POT_COLOR_NAME = { "yellow", "blue", "green", "red" };

    private QuacksFrame frame;
    private QuacksPanel gamePanel;
    private Game game;
    private int seat;
    private ArrayList<CauldronView> views;
    private ArrayList<Integer> sideSeats;
    private Rectangle backButton;
    private Timer refresh;

    private double scale = 1;
    private int offsetX = 0;
    private int offsetY = 0;

    public CauldronZoomPanel(QuacksFrame frame, QuacksPanel gamePanel, Game game, int seat) {
        this.frame = frame;
        this.gamePanel = gamePanel;
        this.game = game;
        this.seat = seat;

        views = new ArrayList<CauldronView>();
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < 4; i++) {
            views.add(new CauldronView(players.get(i), "cauldron_" + POT_COLOR_NAME[i] + ".png"));
        }

        backButton = new Rectangle(SIDE_X, 15, SIDE_WIDTH, 42);
        layoutViews();

        addMouseListener(this);
        addKeyListener(this);
        setFocusable(true);

        refresh = new Timer(50, this);
        refresh.start();
    }

    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    private void layoutViews() {
        CauldronView big = views.get(seat);
        double aspect = big.getAspect();
        int maxWidth = 960;
        int maxHeight = DESIGN_HEIGHT - 70;
        int bigWidth = maxWidth;
        while (bigWidth > 200 && bigWidth * aspect + bigWidth * 40 / 330 + 11 > maxHeight) {
            bigWidth -= 5;
        }
        int bigHeight = (int) (bigWidth * aspect);
        int totalHeight = bigHeight + bigWidth * 40 / 330 + 11;
        int bigX = 20 + (SIDE_X - 40 - bigWidth) / 2;
        int bigY = (DESIGN_HEIGHT - totalHeight) / 2 + 18;
        big.setBounds(bigX, bigY, bigWidth, bigHeight);

        sideSeats = new ArrayList<Integer>();
        for (int i = 0; i < views.size(); i++) {
            if (i != seat) {
                sideSeats.add(i);
            }
        }
        int top = backButton.y + backButton.height + 20;
        int slot = (DESIGN_HEIGHT - top - 10) / Math.max(1, sideSeats.size());
        int w = SIDE_WIDTH - 20;
        while (w > 80 && !sideFits(w, slot)) {
            w -= 5;
        }
        for (int k = 0; k < sideSeats.size(); k++) {
            CauldronView v = views.get(sideSeats.get(k));
            int h = (int) (w * v.getAspect());
            int x = SIDE_X + (SIDE_WIDTH - w) / 2;
            int y = top + k * slot + 5 + arrowRoom(w);
            v.setBounds(x, y, w, h);
        }
    }

    private int arrowRoom(int w) {
        return (int) (24 * Math.min(1.0, w / 310.0));
    }

    private boolean sideFits(int w, int slot) {
        for (int k = 0; k < sideSeats.size(); k++) {
            CauldronView v = views.get(sideSeats.get(k));
            if ((int) (w * v.getAspect()) + w * 40 / 330 + 16 + arrowRoom(w) > slot) {
                return false;
            }
        }
        return true;
    }

    private void close() {
        refresh.stop();
        frame.switchTo(gamePanel);
        gamePanel.requestFocusInWindow();
    }

    private void showSeat(int newSeat) {
        seat = newSeat;
        layoutViews();
        repaint();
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

        int turn = gamePanel.activeSeat();
        for (int i = 0; i < views.size(); i++) {
            views.get(i).setMyTurn(i == turn);
        }
        views.get(seat).draw(g);
        views.get(seat).drawTurnArrow(g);

        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(SIDE_X - 10, 5, SIDE_WIDTH + 20, DESIGN_HEIGHT - 10, 18, 18);

        for (int k = 0; k < sideSeats.size(); k++) {
            views.get(sideSeats.get(k)).draw(g);
            views.get(sideSeats.get(k)).drawTurnArrow(g);
        }

        g.setColor(new Color(236, 222, 190));
        g.fillRoundRect(backButton.x, backButton.y, backButton.width, backButton.height, 14, 14);
        g.setColor(new Color(110, 70, 40));
        g.drawRoundRect(backButton.x, backButton.y, backButton.width, backButton.height, 14, 14);
        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 17));
        FontMetrics fm = g.getFontMetrics();
        String label = "Back to the Game";
        g.drawString(label, backButton.x + (backButton.width - fm.stringWidth(label)) / 2, backButton.y + 27);

        g.setColor(new Color(255, 236, 180));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        fm = g.getFontMetrics();
        String hint = "Click a small cauldron to look at it";
        g.drawString(hint, SIDE_X + (SIDE_WIDTH - fm.stringWidth(hint)) / 2, backButton.y + backButton.height + 15);

        g2.setTransform(original);
    }

    public void actionPerformed(ActionEvent e) {
        repaint();
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        int x = (int) ((e.getX() - offsetX) / scale);
        int y = (int) ((e.getY() - offsetY) / scale);

        if (backButton.contains(x, y)) {
            close();
            return;
        }
        for (int k = 0; k < sideSeats.size(); k++) {
            int s = sideSeats.get(k);
            if (views.get(s).getFrameBounds().contains(x, y)) {
                showSeat(s);
                return;
            }
        }
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            close();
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
    }
}
