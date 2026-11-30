import java.util.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class QuacksPanel extends JPanel implements MouseListener, ActionListener {
    private final int AI_MIN_DELAY = 1000;
    private final int AI_MAX_DELAY = 3000;
    private final int AI_TICK = 100;
    private final int BREWING = 0, BUYING = 1, GAME_OVER = 2;
    private final int LOG_LINES = 4;

    private final int POT_RADIUS = 112;
    private final int[] POT_X = { 170, 170, 1110, 1110 };
    private final int[] POT_Y = { 455, 160, 160, 455 };
    private final String[] POT_COLOR_NAME = { "yellow", "blue", "green", "red" };
    private final Color[] POT_COLOR = {
            new Color(232, 186, 40), new Color(60, 140, 200),
            new Color(80, 160, 90), new Color(200, 70, 60)
    };

    private QuacksFrame frame;
    private Game game;
    private int phase;
    private long[] nextAIMove;
    private Timer aiTimer;
    private Token lastDrawn;
    private Queue<String> log;
    private HashMap<String, BufferedImage> images;

    private Rectangle bannerSpot, fortuneSpot, boardSpot, logSpot;
    private Rectangle drawButton, stopButton, flaskButton;
    private Rectangle booksButton, dropletButton, refillButton, doneButton;
    private Rectangle newGameButton;

    public QuacksPanel(QuacksFrame frame, Game game) {
        this.frame = frame;
        this.game = game;

        log = new LinkedList<String>();
        images = new HashMap<String, BufferedImage>();
        nextAIMove = new long[game.getPlayers().size()];

        layoutCauldrons();

        aiTimer = new Timer(AI_TICK, this);
        addMouseListener(this);
        startRound();
    }

    public void startRound() {
        game.playRound();
        addEvents();
        phase = BREWING;
        lastDrawn = null;

        long now = System.currentTimeMillis();
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) instanceof AIPlayer) {
                nextAIMove[i] = now + randomDelay();
            }
        }
        aiTimer.start();
        repaint();
    }

    public void checkBrewingDone() {
        if (phase != BREWING) {
            return;
        }
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (!isFinished(players.get(i))) {
                return;
            }
        }

        aiTimer.stop();
        game.evaluationPhase();
        addEvents();

        if (game.isLastRound()) {
            game.endGame();
            addEvents();
            phase = GAME_OVER;
        } else {
            phase = BUYING;
        }
        repaint();
    }

    public void finishBuying() {
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            game.buyPhase(players.get(i));
        }
        addEvents();
        startRound();
    }

    public Token drawFor(Player p) {
        Token chip = p.drawToken();
        if (chip == null) {
            p.stopDrawing();
            addLog(p.getPlayerName() + " has no chips left and stops");
            return null;
        }

        boolean aiUsesFlask = false;
        if (p instanceof AIPlayer) {
            aiUsesFlask = ((AIPlayer) p).wantsFlask(chip);
        }

        p.placeToken(chip);
        p.updateExploded();

        if (aiUsesFlask && p.useFlask()) {
            p.updateExploded();
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip) + " and used the flask");
        } else if (p.hasExploded()) {
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip) + " and exploded!");
        } else {
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip));
        }

        if (p == user()) {
            lastDrawn = chip;
        }
        return chip;
    }

    public void useFlask() {
        Player you = user();
        if (lastDrawn instanceof WhiteCherryBomb && you.isHasFlask()) {
            if (you.useFlask()) {
                you.updateExploded();
                addLog("You put " + Game.chipName(lastDrawn) + " back with the flask");
                lastDrawn = null;
            }
        }
    }

    public void aiBrewStep(AIPlayer ai) {
        if (ai.wantsToDraw()) {
            drawFor(ai);
        } else {
            ai.stopDrawing();
            addLog(ai.getPlayerName() + " stops");
        }
    }

    public void brewTick() {
        if (phase != BREWING) {
            return;
        }
        long now = System.currentTimeMillis();
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p instanceof AIPlayer && !isFinished(p) && now >= nextAIMove[i]) {
                aiBrewStep((AIPlayer) p);
                nextAIMove[i] = now + randomDelay();
            }
        }
        checkBrewingDone();
        repaint();
    }

    public void actionPerformed(ActionEvent e) {
        brewTick();
    }

    public void mouseClicked(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        Player you = user();

        if (phase == BREWING && !isFinished(you)) {
            if (drawButton.contains(x, y)) {
                drawFor(you);
            } else if (stopButton.contains(x, y)) {
                you.stopDrawing();
                addLog("You stop");
            } else if (flaskButton.contains(x, y)) {
                useFlask();
            }
            checkBrewingDone();
        } else if (phase == BUYING) {
            if (booksButton.contains(x, y)) {
                frame.showBooks(true);
            } else if (dropletButton.contains(x, y)) {
                if (you.getNumRubies() >= 2) {
                    you.spendRubies(2);
                    you.moveDroplet(1);
                    addLog("You move your droplet (2 rubies)");
                } else {
                    addLog("You need 2 rubies to move your droplet");
                }
            } else if (refillButton.contains(x, y)) {
                if (you.isHasFlask()) {
                    addLog("Your flask is already full");
                } else if (you.refillFlask()) {
                    addLog("You refill your flask (2 rubies)");
                } else {
                    addLog("You need 2 rubies to refill your flask");
                }
            } else if (doneButton.contains(x, y)) {
                finishBuying();
            }
        } else if (phase == GAME_OVER) {
            if (newGameButton.contains(x, y)) {
                frame.showTitle();
            }
        }
        repaint();
    }

    public void mousePressed(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    public Player user() {
        return game.getPlayers().get(0);
    }

    public boolean isFinished(Player p) {
        return p.hasExploded() || p.isStopped();
    }

    public int randomDelay() {
        return AI_MIN_DELAY + (int) (Math.random() * (AI_MAX_DELAY - AI_MIN_DELAY + 1));
    }

    public void addLog(String line) {
        log.add(line);
        while (log.size() > LOG_LINES) {
            log.remove();
        }
    }

    private void addEvents() {
        ArrayList<String> events = game.pollEvents();
        for (int i = 0; i < events.size(); i++) {
            addLog(events.get(i));
        }
    }

    public void layoutCauldrons() {
        bannerSpot = new Rectangle(470, 8, 340, 64);
        fortuneSpot = new Rectangle(400, 175, 120, 180);
        boardSpot = new Rectangle(540, 110, 340, 300);
        logSpot = new Rectangle(400, 425, 480, 120);

        drawButton = new Rectangle(400, 600, 150, 44);
        stopButton = new Rectangle(565, 600, 150, 44);
        flaskButton = new Rectangle(730, 600, 150, 44);

        booksButton = new Rectangle(310, 600, 160, 44);
        dropletButton = new Rectangle(480, 600, 160, 44);
        refillButton = new Rectangle(650, 600, 160, 44);
        doneButton = new Rectangle(820, 600, 160, 44);

        newGameButton = new Rectangle(565, 600, 150, 44);
    }

    private BufferedImage image(String name) {
        if (images.containsKey(name)) {
            return images.get(name);
        }
        BufferedImage img = null;
        try {
            java.net.URL url = getClass().getResource("/images/" + name);
            if (url != null) {
                img = ImageIO.read(url);
            }
        } catch (Exception e) {
            img = null;
        }
        images.put(name, img);
        return img;
    }

    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawTable(g);
        drawBanner(g);

        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < 4; i++) {
            drawCauldron(g, players.get(i), i);
        }

        drawScoringBoard(g);
        drawFortuneCard(g);
        drawLog(g);
        drawControls(g);

        if (phase == GAME_OVER) {
            drawFinalScores(g);
        }
    }

    private void drawTable(Graphics g) {
        BufferedImage table = image("table.png");
        if (table != null) {
            g.drawImage(table, 0, 0, getWidth(), getHeight(), this);
            return;
        }

        g.setColor(new Color(74, 52, 38));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(60, 42, 30));
        for (int y = 0; y < getHeight(); y += 90) {
            g.fillRect(0, y, getWidth(), 3);
        }
    }

    private void drawBanner(Graphics g) {
        Rectangle r = bannerSpot;
        BufferedImage banner = image("banner.png");
        if (banner != null) {
            g.drawImage(banner, r.x, r.y, r.width, r.height, this);
        } else {
            g.setColor(new Color(236, 222, 190));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 24, 24);
            g.setColor(new Color(150, 120, 80));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 24, 24);
        }
        String phaseName = "Brewing";
        if (phase == BUYING) {
            phaseName = "Buying";
        } else if (phase == GAME_OVER) {
            phaseName = "Game Over";
        }
        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 22));
        centerText(g, "Round " + game.getRound() + " of " + game.getMaxRounds(), r.x + r.width / 2, r.y + 29);
        g.setFont(new Font("Serif", Font.ITALIC, 16));
        centerText(g, phaseName, r.x + r.width / 2, r.y + 51);
    }

    private void drawCauldron(Graphics g, Player p, int seat) {
        int cx = POT_X[seat];
        int cy = POT_Y[seat];
        int r = POT_RADIUS;

        BufferedImage pot = image("cauldron_" + POT_COLOR_NAME[seat] + ".png");
        if (pot != null) {
            g.drawImage(pot, cx - r - 10, cy - r - 10, 2 * r + 20, 2 * r + 20, this);
        } else {
            g.setColor(POT_COLOR[seat]);
            g.fillOval(cx - r - 10, cy - r - 10, 2 * r + 20, 2 * r + 20);
            g.setColor(new Color(200, 225, 205));
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setColor(new Color(160, 190, 170));
            for (int i = 0; i < 54; i++) {
                Point s = cauldronSpot(cx, cy, i);
                g.drawOval(s.x - 9, s.y - 9, 18, 18);
            }
        }

        Point drop = cauldronSpot(cx, cy, p.getDropletLocation());
        g.setColor(new Color(40, 110, 220));
        g.fillOval(drop.x - 5, drop.y - 5, 10, 10);
        if (p.getRatTails() > 0) {
            Point rat = cauldronSpot(cx, cy, Math.min(p.getDropletLocation() + p.getRatTails(), 53));
            g.setColor(new Color(90, 60, 40));
            g.drawOval(rat.x - 11, rat.y - 11, 22, 22);
        }

        ArrayList<CauldronTile> spaces = p.getCauldron().pot;
        for (int i = 0; i < spaces.size(); i++) {
            Token t = spaces.get(i).getToken();
            if (t != null) {
                Point s = cauldronSpot(cx, cy, i);
                drawChip(g, t, s.x, s.y, 20);
            }
        }

        if (p.hasExploded()) {
            g.setColor(new Color(200, 30, 30, 160));
            Graphics2D g2 = (Graphics2D) g;
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(8));
            g.drawLine(cx - 60, cy - 60, cx + 60, cy + 60);
            g.drawLine(cx - 60, cy + 60, cx + 60, cy - 60);
            g2.setStroke(old);
        }

        drawMaterials(g, p, seat);
        drawStatus(g, p, seat);
    }

    public void drawMaterials(Graphics g, Player p, int seat) {
        boolean leftSide = POT_X[seat] < 640;
        int x = leftSide ? POT_X[seat] + POT_RADIUS + 22 : POT_X[seat] - POT_RADIUS - 22 - 70;
        int y = POT_Y[seat] - 60;

        BufferedImage ruby = image("ruby.png");
        if (ruby != null) {
            g.drawImage(ruby, x, y, 26, 26, this);
        } else {
            g.setColor(new Color(200, 30, 60));
            int[] xs = { x + 13, x + 26, x + 13, x };
            int[] ys = { y, y + 13, y + 26, y + 13 };
            g.fillPolygon(xs, ys, 4);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("x " + p.getNumRubies(), x + 32, y + 19);

        int fy = y + 44;
        BufferedImage flask = image(p.isHasFlask() ? "flask_full.png" : "flask_empty.png");
        if (flask != null) {
            g.drawImage(flask, x, fy, 34, 50, this);
        } else {
            g.setColor(new Color(220, 230, 240));
            g.drawRect(x + 12, fy, 10, 14);
            g.drawOval(x, fy + 12, 34, 36);
            if (p.isHasFlask()) {
                g.setColor(new Color(150, 220, 120));
                g.fillOval(x + 3, fy + 18, 28, 28);
            }
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(p.isHasFlask() ? "full" : "empty", x + 38, fy + 34);

        if (phase == BUYING) {
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(new Color(250, 210, 90));
            g.drawString(p.getMoney() + " coins", x, fy + 72);
        }
    }

    private void drawStatus(Graphics g, Player p, int seat) {
        int cx = POT_X[seat];
        int y = POT_Y[seat] + POT_RADIUS + 28;

        String status = "brewing";
        if (p.hasExploded()) {
            status = "EXPLODED";
        } else if (p.isStopped()) {
            status = "stopped";
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.setColor(POT_COLOR[seat]);
        centerText(g, p.getPlayerName() + "  -  " + status, cx, y);

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(Color.WHITE);
        centerText(g, p.getNumVictoryPts() + " points   white " + whiteTotal(p) + " / " + p.getMaxCherryBombNum()
                + "   bag " + p.getBag().size(), cx, y + 18);
    }

    public void drawScoringBoard(Graphics g) {
        Rectangle r = boardSpot;
        BufferedImage board = image("scoring_board.png");
        if (board != null) {
            g.drawImage(board, r.x, r.y, r.width, r.height, this);
        } else {
            g.setColor(new Color(236, 222, 190));
            g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g.setColor(new Color(150, 120, 80));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);

            g.setColor(new Color(190, 170, 130));
            for (int i = 0; i < 50; i++) {
                Point s = scoreSpot(i);
                g.drawRect(s.x - 8, s.y - 8, 16, 16);
            }
        }

        g.setFont(new Font("Serif", Font.BOLD, 14));
        g.setColor(new Color(90, 60, 40));
        centerText(g, "Rounds", r.x + r.width / 2, r.y + 120);
        for (int i = 1; i <= 9; i++) {
            int x = r.x + 50 + (i - 1) * 30;
            int y = r.y + 135;
            if (i == game.getRound()) {
                g.setColor(new Color(230, 110, 30));
                g.fillOval(x, y, 24, 24);
            } else {
                g.setColor(new Color(150, 120, 80));
                g.drawOval(x, y, 24, 24);
            }
            g.setColor(i == game.getRound() ? Color.WHITE : new Color(90, 60, 40));
            centerText(g, "" + i, x + 12, y + 17);
        }

        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < 4; i++) {
            Point s = scoreSpot(players.get(i).getNumVictoryPts() % 50);
            int dx = (i % 2) * 7 - 3;
            int dy = (i / 2) * 7 - 3;
            g.setColor(POT_COLOR[i]);
            g.fillOval(s.x + dx - 6, s.y + dy - 6, 12, 12);
            g.setColor(Color.BLACK);
            g.drawOval(s.x + dx - 6, s.y + dy - 6, 12, 12);
        }
    }

    public void drawFortuneCard(Graphics g) {
        Rectangle r = fortuneSpot;
        FortuneCard card = game.getCurrentFortune();

        BufferedImage pic = null;
        if (card != null) {
            pic = image("fortune_" + card.getFortuneID() + ".png");
        } else {
            pic = image("fortune_back.png");
        }
        if (pic != null) {
            g.drawImage(pic, r.x, r.y, r.width, r.height, this);
            return;
        }

        g.setColor(card != null && card.isBlue() ? new Color(205, 220, 240) : new Color(225, 210, 235));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setColor(new Color(90, 70, 50));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setFont(new Font("Serif", Font.BOLD, 13));
        centerText(g, "Fortune", r.x + r.width / 2, r.y + 18);
        if (card == null) {
            return;
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ArrayList<String> lines = wrap(card.getDescription(), 19);
        for (int i = 0; i < lines.size() && i < 11; i++) {
            g.drawString(lines.get(i), r.x + 8, r.y + 38 + i * 13);
        }
    }

    private void drawLog(Graphics g) {
        Rectangle r = logSpot;
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        int y = r.y + 24;
        for (String line : log) {
            g.drawString(line, r.x + 14, y);
            y += 26;
        }
    }

    public void drawControls(Graphics g) {
        if (phase == BREWING) {
            if (!isFinished(user())) {
                drawButton(g, drawButton, "Draw Chip");
                drawButton(g, stopButton, "Stop");
                boolean canFlask = lastDrawn instanceof WhiteCherryBomb && user().isHasFlask();
                drawButton(g, flaskButton, "Use Flask", canFlask);
            } else {
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.ITALIC, 15));
                centerText(g, "Waiting for the other players...", 640, 626);
            }
        } else if (phase == BUYING) {
            drawButton(g, booksButton, "Ingredient Books");
            drawButton(g, dropletButton, "Move Droplet");
            drawButton(g, refillButton, "Refill Flask");
            drawButton(g, doneButton, "Done Buying");
        } else if (phase == GAME_OVER) {
            drawButton(g, newGameButton, "New Game");
        }
    }

    private void drawFinalScores(Graphics g) {
        Rectangle r = new Rectangle(400, 110, 480, 300);
        g.setColor(new Color(236, 222, 190));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
        g.setColor(new Color(150, 120, 80));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);

        ArrayList<Player> winners = game.getWinners();
        String names = "";
        for (int i = 0; i < winners.size(); i++) {
            if (i > 0) {
                names += " and ";
            }
            names += winners.get(i).getPlayerName();
        }
        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 26));
        centerText(g, "Congratulations, " + names + "!", r.x + r.width / 2, r.y + 50);

        ArrayList<Player> ranked = new ArrayList<Player>(game.getPlayers());
        for (int i = 0; i < ranked.size(); i++) {
            for (int j = i + 1; j < ranked.size(); j++) {
                if (ranked.get(j).getNumVictoryPts() > ranked.get(i).getNumVictoryPts()) {
                    Player temp = ranked.get(i);
                    ranked.set(i, ranked.get(j));
                    ranked.set(j, temp);
                }
            }
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        for (int i = 0; i < ranked.size(); i++) {
            Player p = ranked.get(i);
            g.drawString((i + 1) + ".  " + p.getPlayerName(), r.x + 120, r.y + 110 + i * 36);
            g.drawString(p.getNumVictoryPts() + " points", r.x + 290, r.y + 110 + i * 36);
        }
    }

    public void drawButton(Graphics g, Rectangle r, String label) {
        drawButton(g, r, label, true);
    }

    public void drawButton(Graphics g, Rectangle r, String label, boolean enabled) {
        g.setColor(enabled ? new Color(236, 222, 190) : new Color(130, 120, 105));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14);
        g.setColor(new Color(110, 70, 40));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 14, 14);
        g.setColor(enabled ? new Color(60, 40, 25) : new Color(80, 75, 65));
        g.setFont(new Font("Serif", Font.BOLD, 15));
        centerText(g, label, r.x + r.width / 2, r.y + r.height / 2 + 5);
    }

    private Point cauldronSpot(int cx, int cy, int i) {
        double a = 3.4;
        double start = 4.0;
        double first = a * start * start / 2;
        double step = 27.0;
        double length = first + i * step;
        double angle = Math.sqrt(2 * length / a);
        double radius = a * angle;
        int x = cx + (int) Math.round(radius * Math.cos(angle));
        int y = cy + (int) Math.round(radius * Math.sin(angle));
        return new Point(x, y);
    }

    private Point scoreSpot(int s) {
        Rectangle r = boardSpot;
        int left = r.x + 14, right = r.x + r.width - 14;
        int top = r.y + 14, bottom = r.y + r.height - 14;
        int across = 15, down = 10;
        if (s < across) {
            return new Point(left + s * (right - left) / across, top);
        }
        s -= across;
        if (s < down) {
            return new Point(right, top + s * (bottom - top) / down);
        }
        s -= down;
        if (s < across) {
            return new Point(right - s * (right - left) / across, bottom);
        }
        s -= across;
        return new Point(left, bottom - s * (bottom - top) / down);
    }

    private void drawChip(Graphics g, Token t, int x, int y, int size) {
        g.setColor(chipColor(t));
        g.fillOval(x - size / 2, y - size / 2, size, size);
        g.setColor(Color.BLACK);
        g.drawOval(x - size / 2, y - size / 2, size, size);
        boolean dark = t instanceof BlackMoth || t instanceof PurpleGhost || t instanceof BlueSkulls
                || t instanceof RedToadstool;
        g.setColor(dark ? Color.WHITE : Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        centerText(g, "" + t.getNumSpaces(), x, y + 4);
    }

    private void centerText(Graphics g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }

    private int whiteTotal(Player p) {
        int total = 0;
        ArrayList<Token> placed = p.getPlacedTokens();
        for (int i = 0; i < placed.size(); i++) {
            if (placed.get(i) instanceof WhiteCherryBomb) {
                total += placed.get(i).getNumSpaces();
            }
        }
        return total;
    }

    private Color chipColor(Token t) {
        if (t instanceof WhiteCherryBomb) {
            return Color.WHITE;
        } else if (t instanceof OrangePumpkin) {
            return new Color(240, 140, 30);
        } else if (t instanceof RedToadstool) {
            return new Color(200, 40, 40);
        } else if (t instanceof BlueSkulls) {
            return new Color(40, 90, 200);
        } else if (t instanceof YellowMandrake) {
            return new Color(240, 210, 40);
        } else if (t instanceof GreenSpider) {
            return new Color(60, 170, 60);
        } else if (t instanceof PurpleGhost) {
            return new Color(130, 60, 170);
        } else if (t instanceof BlackMoth) {
            return Color.BLACK;
        }
        return Color.LIGHT_GRAY;
    }

    private ArrayList<String> wrap(String text, int width) {
        ArrayList<String> lines = new ArrayList<String>();
        String[] words = text.split(" ");
        String line = "";
        for (int i = 0; i < words.length; i++) {
            if (line.length() + words[i].length() + 1 > width && line.length() > 0) {
                lines.add(line);
                line = words[i];
            } else if (line.length() == 0) {
                line = words[i];
            } else {
                line = line + " " + words[i];
            }
        }
        if (line.length() > 0) {
            lines.add(line);
        }
        return lines;
    }
}