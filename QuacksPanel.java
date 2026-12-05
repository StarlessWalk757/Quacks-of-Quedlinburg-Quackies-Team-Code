import java.util.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import javax.imageio.ImageIO;

public class QuacksPanel extends JPanel implements MouseListener, ActionListener {
    private final int AI_MIN_DELAY = 1000;
    private final int AI_MAX_DELAY = 3000;
    private final int AI_TICK = 100;
    private final int BREWING = 0, BUYING = 1, GAME_OVER = 2;
    private final int LOG_LINES = 4;
    private final int DESIGN_WIDTH = 1280;
    private final int DESIGN_HEIGHT = 670;
    private final int CHOICE_NONE = 0, CHOICE_BLUE = 1, CHOICE_FLASK = 2, CHOICE_EXPLODE = 3;

    private final int BOARD_WIDTH = 330;
    private final int[] SEAT_X = { 15, 15, 935, 935 };
    private final int[] SEAT_Y = { 300, 12, 12, 300 };
    private final String[] POT_COLOR_NAME = { "yellow", "blue", "green", "red" };
    private final Color[] POT_COLOR = {
            new Color(232, 186, 40), new Color(60, 140, 200),
            new Color(80, 160, 90), new Color(200, 70, 60)
    };
    private final int SCORE_IMAGE_WIDTH = 474;
    private final int SCORE_IMAGE_HEIGHT = 341;
    private final int[][] SCORE_SPOTS = {
            { 27, 317 }, { 27, 317 }, { 25, 285 }, { 45, 260 }, { 25, 233 }, { 43, 208 }, { 25, 183 }, { 45, 158 },
            { 25, 133 }, { 45, 107 },
            { 23, 82 }, { 40, 57 }, { 27, 30 }, { 57, 28 }, { 88, 28 }, { 118, 27 }, { 148, 28 }, { 176, 28 },
            { 205, 28 }, { 237, 28 },
            { 268, 27 }, { 295, 27 }, { 325, 28 }, { 355, 28 }, { 385, 28 }, { 418, 27 }, { 448, 28 }, { 436, 55 },
            { 454, 80 }, { 432, 107 },
            { 451, 132 }, { 434, 157 }, { 453, 182 }, { 434, 207 }, { 453, 230 }, { 434, 261 }, { 453, 283 },
            { 455, 317 }, { 417, 317 }, { 387, 317 },
            { 358, 316 }, { 325, 317 }, { 293, 317 }, { 265, 317 }, { 235, 317 }, { 207, 316 }, { 175, 317 },
            { 146, 317 }, { 115, 317 }, { 86, 317 },
            { 58, 316 }
    };

    private static HashMap<String, BufferedImage> images = new HashMap<String, BufferedImage>();

    private QuacksFrame frame;
    private Game game;
    private int phase;
    private long[] nextAIMove;
    private Timer aiTimer;
    private Token lastDrawn;
    private Queue<String> log;
    private ArrayList<CauldronView> cauldrons;

    private boolean shopOpen;
    private ArrayList<Token> shopItems;
    private ArrayList<Rectangle> shopButtons;

    private double scale = 1;
    private int offsetX = 0;
    private int offsetY = 0;

    private int choiceType;
    private String choiceTitle;
    private String choiceText;
    private ArrayList<String> choiceLabels;
    private ArrayList<Token> choiceTokens;
    private ArrayList<Boolean> choiceEnabled;
    private ArrayList<Rectangle> choiceButtons;
    private Rectangle choiceSpot;
    private boolean explodeChoiceMade;

    private Rectangle bannerSpot, fortuneSpot, boardSpot, logSpot, shopSpot;
    private Rectangle drawButton, stopButton, flaskButton;
    private Rectangle booksButton, dropletButton, refillButton, doneButton;
    private Rectangle newGameButton, closeShopButton;

    public QuacksPanel(QuacksFrame frame, Game game) {
        this.frame = frame;
        this.game = game;

        log = new LinkedList<String>();
        nextAIMove = new long[game.getPlayers().size()];
        shopItems = new ArrayList<Token>();
        shopButtons = new ArrayList<Rectangle>();
        choiceLabels = new ArrayList<String>();
        choiceTokens = new ArrayList<Token>();
        choiceEnabled = new ArrayList<Boolean>();
        choiceButtons = new ArrayList<Rectangle>();
        choiceType = CHOICE_NONE;

        cauldrons = new ArrayList<CauldronView>();
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < 4; i++) {
            cauldrons.add(new CauldronView(players.get(i), "cauldron_" + POT_COLOR_NAME[i] + ".png"));
        }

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
        shopOpen = false;
        choiceType = CHOICE_NONE;
        explodeChoiceMade = false;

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

        Player you = user();
        if (you.hasExploded() && !explodeChoiceMade) {
            if (choiceType == CHOICE_NONE) {
                openExplodeChoice();
            }
            repaint();
            return;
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
        chip.onPlace(p, game);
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
            showChoiceIfNeeded();
        }
        return chip;
    }

    private void showChoiceIfNeeded() {
        Player you = user();
        if (you.getPendingDraw().size() > 0) {
            openBlueChoice();
        } else if (you.hasExploded() && canUseFlask()) {
            openFlaskChoice();
        } else if (you.hasExploded() && !explodeChoiceMade) {
            openExplodeChoice();
        }
    }

    private void openChoice(int type, String title, String text) {
        choiceType = type;
        choiceTitle = title;
        choiceText = text;
        choiceLabels = new ArrayList<String>();
        choiceTokens = new ArrayList<Token>();
        choiceEnabled = new ArrayList<Boolean>();
        choiceButtons = new ArrayList<Rectangle>();
    }

    private void addChoice(String label, Token chip, boolean enabled) {
        choiceLabels.add(label);
        choiceTokens.add(chip);
        choiceEnabled.add(enabled);
    }

    private void openBlueChoice() {
        ArrayList<Token> drawn = user().getPendingDraw();
        openChoice(CHOICE_BLUE, "Blue Skull",
                "Your blue chip lets you draw " + drawn.size() + " chip(s) from your bag. Pick one to put in your pot. The rest go back in the bag. White chips can't be picked.");
        for (int i = 0; i < drawn.size(); i++) {
            Token t = drawn.get(i);
            addChoice(Game.chipName(t), t, !(t instanceof WhiteCherryBomb));
        }
        addChoice("Put none in", null, true);
    }

    private void openFlaskChoice() {
        Player you = user();
        openChoice(CHOICE_FLASK, "Your pot exploded!",
                "Your white chips add up to " + you.getWhiteChipTotal() + ", which is more than "
                        + you.getMaxCherryBombNum() + ". You can use your flask to put the " + Game.chipName(lastDrawn)
                        + " back in your bag and keep brewing.");
        addChoice("Use Flask", lastDrawn, true);
        addChoice("Keep the explosion", null, true);
    }

    private void openExplodeChoice() {
        Player you = user();
        CauldronTile space = game.getScoringSpace(you);
        openChoice(CHOICE_EXPLODE, "Points or coins?",
                "Because your pot exploded, you only get one reward from your scoring space this round. Pick the points OR the coins.");
        addChoice("Take " + space.getVictoryPoints() + " points", null, true);
        addChoice("Take " + space.getMoney() + " coins", null, true);
    }

    private void pickChoice(int index) {
        Player you = user();
        int type = choiceType;
        choiceType = CHOICE_NONE;

        if (type == CHOICE_BLUE) {
            ArrayList<Token> drawn = new ArrayList<Token>(you.getPendingDraw());
            you.getPendingDraw().clear();
            Token chosen = null;
            if (index < drawn.size()) {
                chosen = drawn.get(index);
            }
            for (int i = 0; i < drawn.size(); i++) {
                if (drawn.get(i) != chosen) {
                    you.fillBag(drawn.get(i));
                }
            }
            if (chosen != null) {
                you.placeToken(chosen);
                chosen.onPlace(you, game);
                you.updateExploded();
                lastDrawn = chosen;
                addLog("You put " + Game.chipName(chosen) + " in your pot");
            } else {
                addLog("You put the chips back in your bag");
            }
        } else if (type == CHOICE_FLASK) {
            if (index == 0) {
                useFlask();
            } else {
                you.stopDrawing();
                addLog("You keep the explosion");
            }
        } else if (type == CHOICE_EXPLODE) {
            CauldronTile space = game.getScoringSpace(you);
            game.chooseAfterExploding(you, index == 1);
            explodeChoiceMade = true;
            if (index == 1) {
                addLog("You will take " + space.getMoney() + " coins");
            } else {
                addLog("You will take " + space.getVictoryPoints() + " points");
            }
        }

        showChoiceIfNeeded();
        checkBrewingDone();
    }

    public void useFlask() {
        Player you = user();
        if (canUseFlask()) {
            if (you.useFlask()) {
                you.updateExploded();
                addLog("You put " + Game.chipName(lastDrawn) + " back with the flask");
                lastDrawn = null;
            }
        }
    }

    private boolean canUseFlask() {
        return lastDrawn instanceof WhiteCherryBomb && user().isHasFlask()
                && user().getPlacedTokens().contains(lastDrawn);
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

    public void mousePressed(MouseEvent e) {
        int x = (int) ((e.getX() - offsetX) / scale);
        int y = (int) ((e.getY() - offsetY) / scale);
        Player you = user();

        if (choiceType != CHOICE_NONE) {
            for (int i = 0; i < choiceButtons.size(); i++) {
                if (choiceButtons.get(i).contains(x, y) && choiceEnabled.get(i)) {
                    pickChoice(i);
                    break;
                }
            }
            repaint();
            return;
        }

        if (phase == BREWING && !isFinished(you)) {
            if (drawButton.contains(x, y) && !you.hasExploded()) {
                drawFor(you);
            } else if (stopButton.contains(x, y)) {
                you.stopDrawing();
                addLog("You stop");
            } else if (flaskButton.contains(x, y)) {
                useFlask();
            }
            checkBrewingDone();
        } else if (phase == BUYING && shopOpen && shopSpot.contains(x, y)) {
            if (closeShopButton.contains(x, y)) {
                shopOpen = false;
            } else {
                for (int i = 0; i < shopButtons.size(); i++) {
                    if (shopButtons.get(i).contains(x, y)) {
                        buyChip(shopItems.get(i));
                    }
                }
            }
        } else if (phase == BUYING) {
            shopOpen = false;
            if (booksButton.contains(x, y)) {
                shopItems = game.getShop().getAvailable(game.getRound());
                shopOpen = true;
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

    private void buyChip(Token chip) {
        Player you = user();
        if (you.getBoughtThisRound().size() >= 2) {
            addLog("You can only buy 2 chips each round");
        } else if (you.getMoney() < chip.getCost()) {
            addLog("Not enough coins for " + Game.chipName(chip));
        } else if (game.getShop().buy(you, chip)) {
            addLog("You bought " + Game.chipName(chip) + " for " + chip.getCost() + " coins");
            shopItems = game.getShop().getAvailable(game.getRound());
        } else {
            addLog("You already bought a " + Game.chipName(chip).split(" ")[0] + " chip this round");
        }
    }

    public void mouseClicked(MouseEvent e) {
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
        if (p.isStopped()) {
            return true;
        }
        if (p.getPotPosition() >= 53 && !p.hasExploded()) {
            return true;
        }
        if (p.hasExploded()) {
            return !(p == user() && canUseFlask());
        }
        return false;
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
        fortuneSpot = new Rectangle(400, 105, 125, 182);
        boardSpot = new Rectangle(540, 85, 340, 245);
        logSpot = new Rectangle(400, 345, 480, 120);
        shopSpot = new Rectangle(360, 90, 560, 380);

        for (int i = 0; i < cauldrons.size(); i++) {
            CauldronView view = cauldrons.get(i);
            int h = (int) (BOARD_WIDTH * view.getAspect());
            view.setBounds(SEAT_X[i], SEAT_Y[i], BOARD_WIDTH, h);
        }

        drawButton = new Rectangle(400, 600, 150, 44);
        stopButton = new Rectangle(565, 600, 150, 44);
        flaskButton = new Rectangle(730, 600, 150, 44);

        booksButton = new Rectangle(310, 600, 160, 44);
        dropletButton = new Rectangle(480, 600, 160, 44);
        refillButton = new Rectangle(650, 600, 160, 44);
        doneButton = new Rectangle(820, 600, 160, 44);

        newGameButton = new Rectangle(565, 600, 150, 44);
        choiceSpot = new Rectangle(140, 55, 1000, 560);
        closeShopButton = new Rectangle(shopSpot.x + shopSpot.width - 110, shopSpot.y + shopSpot.height - 50, 95, 36);
    }

    public static BufferedImage loadImage(String name, boolean clearWhite) {
        String key = name + clearWhite;
        if (images.containsKey(key)) {
            return images.get(key);
        }
        BufferedImage img = null;
        String[] folders = { "/images/", "/images/Quacks Imgs/" };
        for (int i = 0; i < folders.length && img == null; i++) {
            try {
                java.net.URL url = QuacksPanel.class.getResource(folders[i] + name);
                if (url != null) {
                    img = ImageIO.read(url);
                }
            } catch (Exception e) {
                img = null;
            }
        }
        if (img != null && clearWhite && !img.getColorModel().hasAlpha()) {
            img = clearBackground(img);
        }
        images.put(key, img);
        return img;
    }

    private static BufferedImage clearBackground(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics g = out.getGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        boolean[] seen = new boolean[w * h];
        int[] stack = new int[w * h];
        int top = 0;
        for (int x = 0; x < w; x++) {
            stack[top++] = x;
            stack[top++] = (h - 1) * w + x;
        }
        for (int y = 0; y < h; y++) {
            stack[top++] = y * w;
            stack[top++] = y * w + w - 1;
        }
        while (top > 0) {
            int p = stack[--top];
            if (seen[p]) {
                continue;
            }
            seen[p] = true;
            int px = p % w;
            int py = p / w;
            int rgb = out.getRGB(px, py);
            int r = (rgb >> 16) & 255;
            int gr = (rgb >> 8) & 255;
            int b = rgb & 255;
            if (r < 225 || gr < 225 || b < 225) {
                continue;
            }
            out.setRGB(px, py, 0);
            if (px > 0 && !seen[p - 1]) {
                stack[top++] = p - 1;
            }
            if (px < w - 1 && !seen[p + 1]) {
                stack[top++] = p + 1;
            }
            if (py > 0 && !seen[p - w]) {
                stack[top++] = p - w;
            }
            if (py < h - 1 && !seen[p + w]) {
                stack[top++] = p + w;
            }
        }
        return out;
    }

    private BufferedImage image(String name) {
        return loadImage(name, !name.equals("table.png"));
    }

    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        drawTable(g);

        scale = Math.min(getWidth() / (double) DESIGN_WIDTH, getHeight() / (double) DESIGN_HEIGHT);
        offsetX = (int) ((getWidth() - DESIGN_WIDTH * scale) / 2);
        offsetY = (int) ((getHeight() - DESIGN_HEIGHT * scale) / 2);
        AffineTransform original = g2.getTransform();
        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        drawBanner(g);

        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < cauldrons.size(); i++) {
            drawCauldron(g, players.get(i), i);
        }

        drawScoringBoard(g);
        drawFortuneCard(g);
        drawLog(g);
        drawControls(g);

        if (phase == BUYING && shopOpen) {
            drawShop(g);
        }
        if (phase == GAME_OVER) {
            drawFinalScores(g);
        }

        if (choiceType != CHOICE_NONE) {
            g2.setTransform(original);
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(0, 0, getWidth(), getHeight());
            g2.translate(offsetX, offsetY);
            g2.scale(scale, scale);
            drawChoice(g);
        }

        g2.setTransform(original);
    }

    private void drawChoice(Graphics g) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 19));
        ArrayList<String> lines = wrap(choiceText, 80);

        boolean hasChips = false;
        for (int i = 0; i < choiceTokens.size(); i++) {
            if (choiceTokens.get(i) != null) {
                hasChips = true;
            }
        }
        int gap = 24;
        int n = choiceLabels.size();
        int width = 1000;
        int bw = Math.min(220, (width - 60 - (n - 1) * gap) / n);
        int bh = hasChips ? 190 : 90;
        int textTop = 110;
        int buttonTop = textTop + lines.size() * 26 + 30;
        int height = buttonTop + bh + 45;

        Rectangle r = new Rectangle((DESIGN_WIDTH - width) / 2, (DESIGN_HEIGHT - height) / 2, width, height);
        choiceSpot = r;

        g.setColor(new Color(236, 222, 190));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 24, 24);
        g.setColor(new Color(110, 70, 40));
        ((Graphics2D) g).setStroke(new BasicStroke(3));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 24, 24);
        ((Graphics2D) g).setStroke(new BasicStroke(1));

        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 36));
        centerText(g, choiceTitle, r.x + r.width / 2, r.y + 60);

        g.setFont(new Font("SansSerif", Font.PLAIN, 19));
        for (int i = 0; i < lines.size(); i++) {
            centerText(g, lines.get(i), r.x + r.width / 2, r.y + textTop + i * 26);
        }

        int total = n * bw + (n - 1) * gap;
        int bx = r.x + (r.width - total) / 2;
        int by = r.y + buttonTop;

        choiceButtons = new ArrayList<Rectangle>();
        for (int i = 0; i < n; i++) {
            Rectangle b = new Rectangle(bx + i * (bw + gap), by, bw, bh);
            choiceButtons.add(b);
            boolean enabled = choiceEnabled.get(i);

            g.setColor(enabled ? Color.WHITE : new Color(205, 195, 175));
            g.fillRoundRect(b.x, b.y, b.width, b.height, 18, 18);
            g.setColor(new Color(110, 70, 40));
            ((Graphics2D) g).setStroke(new BasicStroke(2));
            g.drawRoundRect(b.x, b.y, b.width, b.height, 18, 18);
            ((Graphics2D) g).setStroke(new BasicStroke(1));

            Token t = choiceTokens.get(i);
            if (t != null) {
                CauldronView.drawToken(g, t, b.x + b.width / 2, b.y + 75, Math.min(110, b.width - 30));
            }

            g.setColor(enabled ? new Color(60, 40, 25) : new Color(130, 120, 105));
            int size = 20;
            g.setFont(new Font("Serif", Font.BOLD, size));
            while (size > 11 && g.getFontMetrics().stringWidth(choiceLabels.get(i)) > b.width - 16) {
                size--;
                g.setFont(new Font("Serif", Font.BOLD, size));
            }
            int labelY = t != null ? b.y + b.height - 22 : b.y + b.height / 2 + 7;
            centerText(g, choiceLabels.get(i), b.x + b.width / 2, labelY);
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
        CauldronView view = cauldrons.get(seat);
        view.draw(g);

        Point drop = view.spaceCenter(p.getDropletLocation());
        g.setColor(new Color(40, 110, 220));
        g.fillOval(drop.x - 4, drop.y - 4, 8, 8);
        g.setColor(Color.WHITE);
        g.drawOval(drop.x - 4, drop.y - 4, 8, 8);
        if (p.getRatTails() > 0) {
            Point rat = view.spaceCenter(Math.min(p.getDropletLocation() + p.getRatTails(), 53));
            g.setColor(new Color(90, 60, 40));
            g.drawOval(rat.x - 10, rat.y - 10, 20, 20);
        }

        if (p.hasExploded()) {
            Point c = view.spaceCenter(0);
            g.setColor(new Color(200, 30, 30, 160));
            Graphics2D g2 = (Graphics2D) g;
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(8));
            g.drawLine(c.x - 60, c.y - 60, c.x + 60, c.y + 60);
            g.drawLine(c.x - 60, c.y + 60, c.x + 60, c.y - 60);
            g2.setStroke(old);
        }

        drawMaterials(g, p, seat);
        drawStatus(g, p, seat);
    }

    public void drawMaterials(Graphics g, Player p, int seat) {
        boolean leftSide = SEAT_X[seat] < 640;
        int x = leftSide ? SEAT_X[seat] + BOARD_WIDTH + 6 : SEAT_X[seat] - 52;
        int y = SEAT_Y[seat] + 40;

        BufferedImage ruby = image("ruby.png");
        if (ruby != null) {
            g.drawImage(ruby, x, y, 24, 24, this);
        } else {
            g.setColor(new Color(200, 30, 60));
            int[] xs = { x + 12, x + 24, x + 12, x };
            int[] ys = { y, y + 12, y + 24, y + 12 };
            g.fillPolygon(xs, ys, 4);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("x" + p.getNumRubies(), x + 26, y + 17);

        int fy = y + 34;
        String flaskName = p.isHasFlask() ? POT_COLOR_NAME[seat] + "_flask_full.png" : "flask_empty.png";
        BufferedImage flask = image(flaskName);
        if (flask != null) {
            int fh = 44;
            int fw = flask.getWidth() * fh / flask.getHeight();
            g.drawImage(flask, x, fy, fw, fh, this);
        } else {
            g.setColor(new Color(220, 230, 240));
            g.drawRect(x + 10, fy, 10, 12);
            g.drawOval(x, fy + 10, 30, 32);
            if (p.isHasFlask()) {
                g.setColor(new Color(150, 220, 120));
                g.fillOval(x + 3, fy + 15, 24, 24);
            }
        }

        if (phase == BUYING) {
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(new Color(250, 210, 90));
            g.drawString(p.getMoney() + "c", x, fy + 64);
        }
    }

    private void drawStatus(Graphics g, Player p, int seat) {
        CauldronView view = cauldrons.get(seat);
        int h = (int) (BOARD_WIDTH * view.getAspect());
        int y = SEAT_Y[seat] + h + 34;
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(Color.WHITE);
        centerText(g,
                p.getNumVictoryPts() + " points   white " + p.getWhiteChipTotal() + " / " + p.getMaxCherryBombNum()
                        + "   bag " + p.getBag().size(),
                SEAT_X[seat] + BOARD_WIDTH / 2, y);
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
            for (int i = 1; i <= 50; i++) {
                Point s = scoreSpot(i);
                g.drawRect(s.x - 8, s.y - 8, 16, 16);
            }
        }

        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < 4; i++) {
            Point s = scoreSpot(players.get(i).getNumVictoryPts());
            int dx = (i % 2) * 8 - 4;
            int dy = (i / 2) * 8 - 4;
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
        g.setColor(new Color(0, 0, 0, 120));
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
            Player you = user();
            if (!isFinished(you)) {
                if (you.hasExploded()) {
                    drawButton(g, stopButton, "Accept");
                    drawButton(g, flaskButton, "Use Flask");
                    g.setColor(new Color(255, 120, 100));
                    g.setFont(new Font("SansSerif", Font.BOLD, 15));
                    centerText(g, "Your pot exploded! Use your flask to put the white chip back?", 640, 585);
                } else {
                    drawButton(g, drawButton, "Draw Chip");
                    drawButton(g, stopButton, "Stop");
                    drawButton(g, flaskButton, "Use Flask", canUseFlask());
                }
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

    private void drawShop(Graphics g) {
        Rectangle r = shopSpot;
        g.setColor(new Color(236, 222, 190));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
        g.setColor(new Color(110, 70, 40));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);

        Player you = user();
        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 22));
        centerText(g, "Ingredient Books", r.x + r.width / 2, r.y + 32);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        centerText(g, "Coins: " + you.getMoney() + "   Bought this round: " + you.getBoughtThisRound().size()
                + " of 2 (different colors)", r.x + r.width / 2, r.y + 56);

        shopButtons = new ArrayList<Rectangle>();
        int cols = 3;
        int bw = 170;
        int bh = 44;
        for (int i = 0; i < shopItems.size(); i++) {
            Token t = shopItems.get(i);
            int bx = r.x + 20 + (i % cols) * (bw + 10);
            int by = r.y + 72 + (i / cols) * (bh + 8);
            Rectangle b = new Rectangle(bx, by, bw, bh);
            shopButtons.add(b);
            boolean affordable = t.getCost() <= you.getMoney() && you.getBoughtThisRound().size() < 2;
            g.setColor(affordable ? Color.WHITE : new Color(205, 195, 175));
            g.fillRoundRect(b.x, b.y, b.width, b.height, 10, 10);
            g.setColor(new Color(110, 70, 40));
            g.drawRoundRect(b.x, b.y, b.width, b.height, 10, 10);
            CauldronView.drawToken(g, t, b.x + 22, b.y + b.height / 2, 32);
            g.setColor(affordable ? new Color(60, 40, 25) : new Color(120, 110, 95));
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.drawString(Game.chipName(t), b.x + 44, b.y + 20);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.drawString(t.getCost() + " coins", b.x + 44, b.y + 37);
        }
        drawButton(g, closeShopButton, "Close");
    }

    private void drawFinalScores(Graphics g) {
        Rectangle r = new Rectangle(400, 90, 480, 300);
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

    private Point scoreSpot(int score) {
        int s = score;
        if (s > 50) {
            s = (s - 1) % 50 + 1;
        }
        if (s < 0) {
            s = 0;
        }
        Rectangle r = boardSpot;
        int x = r.x + SCORE_SPOTS[s][0] * r.width / SCORE_IMAGE_WIDTH;
        int y = r.y + SCORE_SPOTS[s][1] * r.height / SCORE_IMAGE_HEIGHT;
        return new Point(x, y);
    }

    private void centerText(Graphics g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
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