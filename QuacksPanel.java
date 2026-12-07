import java.util.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import javax.imageio.ImageIO;

public class QuacksPanel extends JPanel implements MouseListener, MouseMotionListener, ActionListener {
    private final int AI_MIN_DELAY = 4000;
    private final int AI_MAX_DELAY = 7000;
    private final int LOG_DELAY = 1100;
    private final int LOG_FAST_DELAY = 450;
    private final int AI_TICK = 100;
    private final int BREWING = 0, BUYING = 1, GAME_OVER = 2;
    private final int LOG_LINES = 6;
    private final int DESIGN_WIDTH = 1280;
    private final int DESIGN_HEIGHT = 670;
    private final int CHOICE_NONE = 0, CHOICE_BLUE = 1, CHOICE_EXPLODE = 3, CHOICE_FORTUNE = 4, CHOICE_FLASK = 5;
    private final int STIR_DELAY = 900;

    private final int BOARD_WIDTH = 310;
    private final int[][] LANTERNS = { { 120, 107 }, { 157, 167 }, { 187, 117 }, { 220, 157 }, { 252, 105 },
            { 285, 165 }, { 318, 105 }, { 350, 157 }, { 385, 125 } };
    private final int[] SEAT_X = { 15, 15, 955, 955 };
    private final int[] SEAT_Y = { 317, 29, 29, 317 };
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
    private int[] reveals;
    private long nextStirTime;
    private int hoverSeat = -1;
    private boolean booksOpen;
    private final String[] BOOK_COLORS = { "orange", "black", "green", "blue", "red", "yellow", "purple" };
    private final int[] BOOK_ROUND = { 1, 1, 1, 1, 1, 2, 3 };
    private Rectangle[] bookShelf;
    private Rectangle closeBooksButton;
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
    private HashSet<Player> explodeChosen = new HashSet<Player>();
    private int active;
    private boolean turnDone;
    private boolean keptWhite;
    private ArrayList<Integer> startQueue = new ArrayList<Integer>();
    private boolean startChoosing;
    private LinkedList<String> pendingLog = new LinkedList<String>();
    private final String[] DIE_FACES = { "Ruby", "Pumpkin", "1 VP", "1 VP", "2 VP", "Droplet" };
    private final int DIE_ROLL_TIME = 900;
    private String dieFace = "Pumpkin";
    private String dieRoller = null;
    private long dieRollStart = 0;
    private Rectangle dieSpot;
    private long nextLogTime;
    private Timer logTimer;
    private Timer pulseTimer;
    private ArrayList<Integer> choiceOptions;
    private boolean ask14;
    private boolean ask16;

    private Rectangle bannerSpot, fortuneSpot, boardSpot, logSpot, shopSpot;
    private Rectangle drawButton, stopButton, flaskButton;
    private Rectangle booksButton, dropletButton, refillButton, doneButton;
    private Rectangle newGameButton, closeShopButton;

    public QuacksPanel(QuacksFrame frame, Game game) {
        this.frame = frame;
        this.game = game;

        log = new LinkedList<String>();
        nextAIMove = new long[game.getPlayers().size()];
        reveals = new int[game.getPlayers().size()];
        shopItems = new ArrayList<Token>();
        shopButtons = new ArrayList<Rectangle>();
        choiceLabels = new ArrayList<String>();
        choiceTokens = new ArrayList<Token>();
        choiceEnabled = new ArrayList<Boolean>();
        choiceButtons = new ArrayList<Rectangle>();
        choiceOptions = new ArrayList<Integer>();
        choiceType = CHOICE_NONE;

        cauldrons = new ArrayList<CauldronView>();
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size() && i < 4; i++) {
            cauldrons.add(new CauldronView(players.get(i), "cauldron_" + POT_COLOR_NAME[i] + ".png"));
        }

        layoutCauldrons();

        aiTimer = new Timer(AI_TICK, this);
        logTimer = new Timer(AI_TICK, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                logTick();
            }
        });
        logTimer.start();
        pulseTimer = new Timer(50, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (activeSeat() >= 0 || dieRolling()) {
                    repaint();
                }
            }
        });
        pulseTimer.start();
        active = firstHuman();
        addMouseListener(this);
        addMouseMotionListener(this);
        addLog("Everyone starts with 1 ruby, a full flask, and a bag holding " + bagSummary(players.get(0).getTokenList()));
        startRound();
    }

    public void startRound() {
        game.playRound();
        addEvents();
        phase = BREWING;
        lastDrawn = null;
        shopOpen = false;
        choiceType = CHOICE_NONE;
        explodeChosen.clear();
        ask14 = false;
        ask16 = false;
        active = firstHuman();
        turnDone = false;
        keptWhite = false;
        reveals = new int[game.getPlayers().size()];
        nextStirTime = 0;
        if (game.isLastRound()) {
            addLog("Last round! Stir! Everyone reveals a chip at the same time. Revealing nothing means you stop.");
        }

        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) instanceof AIPlayer && game.needsStartChoice(players.get(i))) {
                AIPlayer ai = (AIPlayer) players.get(i);
                if (game.isFortune(1)) {
                    game.drawForFortune(ai, 4);
                }
                game.applyFortuneChoice(ai, ai.chooseFortuneOption(fortuneId(), game));
            }
        }
        addEvents();

        startQueue.clear();
        for (int i = 0; i < players.size(); i++) {
            if (!(players.get(i) instanceof AIPlayer) && game.needsStartChoice(players.get(i))) {
                startQueue.add(i);
            }
        }
        startChoosing = startQueue.size() > 0;
        if (startChoosing) {
            nextStartChoice();
        } else {
            announceTurn();
        }

        long now = System.currentTimeMillis();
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
        if (choiceType != CHOICE_NONE && choiceType != CHOICE_EXPLODE) {
            return;
        }

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (!(p instanceof AIPlayer) && p.hasExploded() && !explodeChosen.contains(p)) {
                if (choiceType == CHOICE_NONE) {
                    active = i;
                    openExplodeChoice();
                }
                repaint();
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
            active = firstHuman();
            announceTurn();
            showChoiceIfNeeded();
        }
        repaint();
    }

    private void nextStartChoice() {
        active = startQueue.remove(0);
        if (game.isFortune(1)) {
            game.drawForFortune(user(), 4);
        }
        openFortuneChoice();
    }

    private String who(String youText, String nameText) {
        if (humanCount() == 1) {
            return youText;
        }
        if (nameText.startsWith("'")) {
            return user().getPlayerName() + nameText;
        }
        return user().getPlayerName() + " " + nameText;
    }

    private int humanCount() {
        int count = 0;
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            if (!(players.get(i) instanceof AIPlayer)) {
                count++;
            }
        }
        return count;
    }

    private int firstHuman() {
        return nextHuman(-1);
    }

    private int nextHuman(int after) {
        ArrayList<Player> players = game.getPlayers();
        for (int i = after + 1; i < players.size(); i++) {
            if (!(players.get(i) instanceof AIPlayer)) {
                return i;
            }
        }
        return -1;
    }

    private void announceTurn() {
        if (humanCount() > 1) {
            if (phase == BUYING) {
                addLog(user().getPlayerName() + "'s turn to buy");
            } else {
                addLog(user().getPlayerName() + "'s turn to brew");
            }
        }
    }

    private boolean waitingOnFlask() {
        return canUseFlask() && !keptWhite;
    }

    private void advanceTurn() {
        if (phase != BREWING || choiceType != CHOICE_NONE) {
            return;
        }
        Player you = user();
        if (!isFinished(you)) {
            if (humanCount() == 1 || !turnDone || waitingOnFlask()) {
                return;
            }
        }
        ArrayList<Player> players = game.getPlayers();
        for (int k = 1; k <= players.size(); k++) {
            int i = (active + k) % players.size();
            Player p = players.get(i);
            if (!(p instanceof AIPlayer) && !isFinished(p)) {
                active = i;
                lastDrawn = null;
                turnDone = false;
                keptWhite = false;
                return;
            }
        }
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
        countReveal(p);
        if (chip == null) {
            p.stopDrawing();
            addLog(p.getPlayerName() + " has no chips left and stops");
            return null;
        }

        boolean aiUsesFlask = false;
        if (p instanceof AIPlayer) {
            aiUsesFlask = ((AIPlayer) p).wantsFlask(chip);
        }

        if (!p.placeToken(chip)) {
            addLog(p.getPlayerName() + "'s pot is full");
            return null;
        }
        chip.onPlace(p, game);
        p.updateExploded();

        boolean putBack = false;
        if (game.isFortune(14) && chip instanceof WhiteCherryBomb && !p.hasDrawnFirstWhite()) {
            p.setDrawnFirstWhite(true);
            if (p instanceof AIPlayer) {
                int option = ((AIPlayer) p).chooseFortuneOption(14, game);
                if (option == 1) {
                    game.applyFortuneChoice(p, 1);
                    putBack = true;
                    aiUsesFlask = false;
                }
            } else {
                ask14 = true;
            }
        }

        if (putBack) {
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip) + " and put it back (fortune)");
        } else if (aiUsesFlask && !p.hasExploded() && p.useFlask()) {
            p.updateExploded();
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip) + " and used the flask");
        } else if (p.hasExploded()) {
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip) + " and exploded!");
        } else {
            addLog(p.getPlayerName() + " drew " + Game.chipName(chip));
        }
        addEvents();

        if (game.isFortune(16) && !p.isRestartOffered() && p.getPlacedTokens().size() >= 5) {
            p.setRestartOffered(true);
            if (p instanceof AIPlayer) {
                game.applyFortuneChoice(p, ((AIPlayer) p).chooseFortuneOption(16, game));
                addEvents();
            } else {
                ask16 = true;
            }
        }

        if (p == user()) {
            lastDrawn = chip;
            showChoiceIfNeeded();
        }
        return chip;
    }

    private int fortuneId() {
        if (game.getCurrentFortune() == null) {
            return -1;
        }
        return game.getCurrentFortune().getFortuneID();
    }

    private void addOption(String label, Token chip, boolean enabled, int option) {
        choiceLabels.add(label);
        choiceTokens.add(chip);
        choiceEnabled.add(enabled);
        choiceOptions.add(option);
    }

    private void openFortuneChoice() {
        Player you = user();
        int id = fortuneId();
        int v = game.getVersion();
        openChoice(CHOICE_FORTUNE, "Fortune Card", game.getCurrentFortune().getDescription());

        if (id == 0) {
            addOption("Keep rat tails", null, true, 0);
            for (int k = 1; k <= 3 && k <= you.getRatTails(); k++) {
                addOption(k == 1 ? "1 ruby" : k + " rubies", null, true, k);
            }
        } else if (id == 1) {
            ArrayList<Token> drawn = you.getPendingDraw();
            boolean any = Game.anyUpgradable(drawn, v);
            for (int i = 0; i < drawn.size(); i++) {
                Token t = drawn.get(i);
                Token up = Game.upgraded(t, v);
                String label = up == null ? Game.chipName(t) : Game.chipName(t) + " to " + up.getNumSpaces();
                addOption(label, t, up != null, i);
            }
            addOption(any ? "Don't trade" : "Take a green 1", any ? null : new GreenSpider(1, v), true, -1);
        } else if (id == 3) {
            addOption("Move droplet 2", null, true, 0);
            addOption("Take a purple", new PurpleGhost(1, v), true, 1);
        } else if (id == 4) {
            addOption("Black 1", new BlackMoth(1, v), true, 0);
            addOption("3 rubies", null, true, 1);
            for (int c = 0; c < 4; c++) {
                Token t = game.colorChip(c, 2);
                addOption(Game.chipName(t), t, true, c + 2);
            }
        } else if (id == 7) {
            addOption(you.getRatTails() == 1 ? "1 point" : you.getRatTails() + " points", null, true, 0);
            for (int c = 0; c < 4; c++) {
                Token t = game.colorChip(c, 4);
                addOption(Game.chipName(t), t, true, c + 1);
            }
        } else if (id == 8) {
            addOption("Don't trade", null, true, 0);
            for (int o = 1; o <= 5; o++) {
                Token t = game.oneChip(o);
                addOption(Game.chipName(t), t, you.getNumRubies() > 0, o);
            }
        } else if (id == 10) {
            addOption("Take 4 points", null, true, 0);
            addOption("Remove a white 1", new WhiteCherryBomb(1, v), hasWhiteOne(you), 1);
        }
    }

    private boolean hasWhiteOne(Player p) {
        ArrayList<Token> chips = p.getTokenList();
        for (int i = 0; i < chips.size(); i++) {
            if (chips.get(i) instanceof WhiteCherryBomb && chips.get(i).getNumSpaces() == 1) {
                return true;
            }
        }
        return false;
    }

    private void openWhiteBackChoice() {
        openChoice(CHOICE_FORTUNE, "Fortune: First White Chip",
                "This is the first white chip you drew this round. You may put it back into your bag.");
        addOption("Keep it in the pot", null, true, 0);
        addOption("Put it back", lastDrawn, true, 1);
    }

    private void openFlaskChoice() {
        openChoice(CHOICE_FLASK, "Use your flask?",
                "You drew a " + Game.chipName(lastDrawn) + ". Your flask is full, so you can use it to put that white chip back in your bag. If you keep it, your white total is "
                        + user().getWhiteChipTotal() + " of " + user().getMaxCherryBombNum() + ".");
        addOption("Use the flask", lastDrawn, true, 0);
        addOption("Keep the white chip", null, true, 1);
    }

    private void openRestartChoice() {
        openChoice(CHOICE_FORTUNE, "Fortune: Start Over?",
                "You've placed your first 5 chips. Keep going, or put every chip back in your bag and start this round over. You only get this choice once.");
        addOption("Keep going", null, true, 0);
        addOption("Start over", null, true, 1);
    }

    private void openExtraDrawChoice() {
        ArrayList<Token> drawn = user().getPendingDraw();
        openChoice(CHOICE_FORTUNE, "Fortune: Extra Chip",
                "You stopped without exploding, so you drew " + drawn.size() + (drawn.size() == 1 ? " chip" : " chips") + ". You may place 1 of them in your pot. White chips can't be picked.");
        for (int i = 0; i < drawn.size(); i++) {
            Token t = drawn.get(i);
            addOption(Game.chipName(t), t, !(t instanceof WhiteCherryBomb), i);
        }
        addOption("Place none", null, true, -1);
    }

    private void openGiftChoice() {
        openChoice(CHOICE_FORTUNE, "Fortune: Free Chip",
                "The player to your right exploded, so you get any one 2-chip.");
        for (int c = 0; c < 4; c++) {
            Token t = game.colorChip(c, 2);
            addOption(Game.chipName(t), t, true, c);
        }
    }

    private void showChoiceIfNeeded() {
        Player you = user();
        if (phase == BUYING) {
            if (game.getPendingGifts(you) > 0) {
                openGiftChoice();
            }
            return;
        }
        if (phase != BREWING) {
            return;
        }
        if (ask14) {
            ask14 = false;
            openWhiteBackChoice();
        } else if (you.getPendingDraw().size() > 0) {
            openBlueChoice();
        } else if (ask16) {
            ask16 = false;
            openRestartChoice();
        } else if (you.hasExploded() && !explodeChosen.contains(you)) {
            openExplodeChoice();
        } else if (waitingOnFlask()) {
            openFlaskChoice();
        }
    }

    private void openChoice(int type, String title, String text) {
        choiceType = type;
        if (humanCount() > 1) {
            title = user().getPlayerName() + ": " + title;
        }
        choiceTitle = title;
        choiceText = text;
        choiceLabels = new ArrayList<String>();
        choiceTokens = new ArrayList<Token>();
        choiceEnabled = new ArrayList<Boolean>();
        choiceButtons = new ArrayList<Rectangle>();
        choiceOptions = new ArrayList<Integer>();
    }

    private void addChoice(String label, Token chip, boolean enabled) {
        addOption(label, chip, enabled, choiceLabels.size());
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

        if (type == CHOICE_FORTUNE) {
            game.applyFortuneChoice(you, choiceOptions.get(index));
            addEvents();
            if (game.isFortune(16) && choiceOptions.get(index) == 1) {
                lastDrawn = null;
            }
        } else if (type == CHOICE_BLUE) {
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
            if (chosen != null && !you.placeToken(chosen)) {
                addLog(who("Your", "'s") + " pot is full");
            } else if (chosen != null) {
                chosen.onPlace(you, game);
                you.updateExploded();
                lastDrawn = chosen;
                addLog(who("You put", "puts") + " " + Game.chipName(chosen) + " in the pot");
            } else {
                addLog(who("You put", "puts") + " the chips back in the bag");
            }
        } else if (type == CHOICE_FLASK) {
            if (index == 0) {
                useFlask();
            } else {
                keptWhite = true;
                addLog(who("You keep", "keeps") + " the " + Game.chipName(lastDrawn));
            }
        } else if (type == CHOICE_EXPLODE) {
            CauldronTile space = game.getScoringSpace(you);
            game.chooseAfterExploding(you, index == 1);
            explodeChosen.add(you);
            if (index == 1) {
                addLog(you.getPlayerName() + " will take " + space.getMoney() + " coins");
            } else {
                addLog(you.getPlayerName() + " will take " + space.getVictoryPoints() + " points");
            }
        }

        if (type == CHOICE_FORTUNE && startChoosing) {
            if (startQueue.size() > 0) {
                nextStartChoice();
                return;
            }
            startChoosing = false;
            active = firstHuman();
            announceTurn();
        }

        showChoiceIfNeeded();
        advanceTurn();
        checkBrewingDone();
    }

    public void useFlask() {
        Player you = user();
        if (canUseFlask()) {
            if (you.useFlask()) {
                you.updateExploded();
                addLog(who("You put", "puts") + " " + Game.chipName(lastDrawn) + " back with the flask");
                lastDrawn = null;
            }
        }
    }

    private boolean canUseFlask() {
        return lastDrawn instanceof WhiteCherryBomb && user().isHasFlask() && !user().hasExploded()
                && user().getPlacedTokens().contains(lastDrawn);
    }

    private void countReveal(Player p) {
        int i = game.getPlayers().indexOf(p);
        if (i >= 0) {
            reveals[i]++;
        }
        if (game.isLastRound() && !(p instanceof AIPlayer)) {
            nextStirTime = System.currentTimeMillis() + STIR_DELAY;
        }
    }

    private boolean othersHaveRevealed(int seat) {
        if (!game.isLastRound() || seat < 0) {
            return true;
        }
        ArrayList<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p instanceof AIPlayer && !isFinished(p) && reveals[i] < reveals[seat]) {
                return false;
            }
        }
        return true;
    }

    private void lastRoundTick(long now) {
        if (now < nextStirTime || choiceType != CHOICE_NONE) {
            return;
        }
        ArrayList<Player> players = game.getPlayers();
        boolean humansLeft = false;
        int fewest = Integer.MAX_VALUE;
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (!(p instanceof AIPlayer) && !isFinished(p)) {
                humansLeft = true;
                fewest = Math.min(fewest, reveals[i]);
            }
        }
        boolean moved = false;
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p instanceof AIPlayer && !isFinished(p) && (!humansLeft || reveals[i] < fewest)) {
                aiBrewStep((AIPlayer) p);
                moved = true;
            }
        }
        if (moved) {
            nextStirTime = now + STIR_DELAY;
        }
    }

    public void aiBrewStep(AIPlayer ai) {
        if (ai.wantsToDraw()) {
            drawFor(ai);
        } else {
            ai.stopDrawing();
            countReveal(ai);
            addLog(ai.getPlayerName() + (game.isLastRound() ? " reveals nothing and stops" : " stops"));
            if (game.isFortune(17) && !ai.hasExploded() && !ai.isFortuneDrawUsed()) {
                ai.setFortuneDrawUsed(true);
                game.drawForFortune(ai, 5);
                game.applyFortuneChoice(ai, ai.chooseFortuneOption(17, game));
                addEvents();
            }
        }
    }

    public void brewTick() {
        if (phase != BREWING) {
            return;
        }
        long now = System.currentTimeMillis();
        ArrayList<Player> players = game.getPlayers();
        if (game.isLastRound()) {
            lastRoundTick(now);
            checkBrewingDone();
            repaint();
            return;
        }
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

        if (!(phase == BUYING && shopOpen)) {
            for (int i = 0; i < cauldrons.size(); i++) {
                if (cauldrons.get(i).getFrameBounds().contains(x, y)) {
                    frame.switchTo(new CauldronZoomPanel(frame, this, game, i));
                    return;
                }
            }
        }

        if (booksOpen) {
            booksOpen = false;
            repaint();
            return;
        }
        for (int i = 0; i < bookShelf.length; i++) {
            if (bookShelf[i].contains(x, y) && !(phase == BUYING && shopOpen)) {
                booksOpen = true;
                hoverSeat = -1;
                repaint();
                return;
            }
        }

        if (phase == BREWING && !isFinished(you) && (drawButton.contains(x, y) || stopButton.contains(x, y))
                && !othersHaveRevealed(active)) {
            repaint();
            return;
        }

        if (phase == BREWING && !isFinished(you)) {
            if (drawButton.contains(x, y) && !you.hasExploded()) {
                lastDrawn = null;
                keptWhite = false;
                drawFor(you);
                turnDone = true;
            } else if (stopButton.contains(x, y)) {
                boolean wasExploded = you.hasExploded();
                you.stopDrawing();
                countReveal(you);
                addLog(game.isLastRound() ? who("You reveal", "reveals") + " nothing and " + who("stop", "stops") : who("You stop", "stops"));
                if (game.isFortune(17) && !wasExploded && !you.isFortuneDrawUsed()) {
                    you.setFortuneDrawUsed(true);
                    game.drawForFortune(you, 5);
                    if (you.getPendingDraw().size() > 0) {
                        openExtraDrawChoice();
                    }
                }
            } else if (flaskButton.contains(x, y)) {
                useFlask();
            }
            advanceTurn();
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
                    addLog(who("You move", "moves") + " the droplet (2 rubies)");
                } else {
                    addLog(who("You need", "needs") + " 2 rubies to move the droplet");
                }
            } else if (refillButton.contains(x, y)) {
                if (you.isHasFlask()) {
                    addLog(who("Your", "'s") + " flask is already full");
                } else if (you.refillFlask()) {
                    addLog(who("You refill", "refills") + " the flask (2 rubies)");
                } else {
                    addLog(who("You need", "needs") + " 2 rubies to refill the flask");
                }
            } else if (doneButton.contains(x, y)) {
                int next = nextHuman(active);
                if (next >= 0) {
                    active = next;
                    shopOpen = false;
                    announceTurn();
                    showChoiceIfNeeded();
                } else {
                    finishBuying();
                }
            }
        } else if (phase == GAME_OVER) {
            if (newGameButton.contains(x, y)) {
                aiTimer.stop();
                logTimer.stop();
                pulseTimer.stop();
                frame.showTitle();
            }
        }
        repaint();
    }

    private void buyChip(Token chip) {
        Player you = user();
        if (you.getBoughtThisRound().size() >= 2) {
            addLog(who("You can", "can") + " only buy 2 chips each round");
        } else if (you.getMoney() < chip.getCost()) {
            addLog("Not enough coins for " + Game.chipName(chip));
        } else if (game.getShop().buy(you, chip)) {
            addLog(who("You bought", "bought") + " " + Game.chipName(chip) + " for " + chip.getCost() + " coins");
            shopItems = game.getShop().getAvailable(game.getRound());
        } else {
            addLog(who("You already bought", "already bought") + " a " + Game.chipName(chip).split(" ")[0] + " chip this round");
        }
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
        if (hoverSeat != -1) {
            hoverSeat = -1;
            repaint();
        }
    }

    public void mouseMoved(MouseEvent e) {
        int x = (int) ((e.getX() - offsetX) / scale);
        int y = (int) ((e.getY() - offsetY) / scale);
        int seat = -1;
        if (choiceType == CHOICE_NONE && !booksOpen && !(phase == BUYING && shopOpen)) {
            for (int i = 0; i < cauldrons.size(); i++) {
                if (cauldrons.get(i).getFrameBounds().contains(x, y)) {
                    seat = i;
                }
            }
        }
        if (seat != hoverSeat) {
            hoverSeat = seat;
            repaint();
        }
    }

    public void mouseDragged(MouseEvent e) {
    }

    public static String bagSummary(ArrayList<Token> chips) {
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> counts = new ArrayList<Integer>();
        groupChips(chips, names, counts, new ArrayList<Token>());
        String text = "";
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                text += (i == names.size() - 1) ? " and " : ", ";
            }
            text += counts.get(i) + " " + names.get(i);
        }
        return text;
    }

    private static void groupChips(ArrayList<Token> chips, ArrayList<String> names, ArrayList<Integer> counts,
            ArrayList<Token> samples) {
        String[] order = { "white", "orange", "green", "blue", "red", "yellow", "purple", "black" };
        for (int c = 0; c < order.length; c++) {
            for (int size = 1; size <= 4; size++) {
                String name = order[c] + " " + size;
                int count = 0;
                Token sample = null;
                for (int i = 0; i < chips.size(); i++) {
                    if (Game.chipName(chips.get(i)).equals(name)) {
                        count++;
                        sample = chips.get(i);
                    }
                }
                if (count > 0) {
                    names.add(name);
                    counts.add(count);
                    samples.add(sample);
                }
            }
        }
    }

    private void drawBagTooltip(Graphics g) {
        if (hoverSeat < 0 || hoverSeat >= cauldrons.size() || booksOpen || choiceType != CHOICE_NONE) {
            return;
        }
        Player p = game.getPlayers().get(hoverSeat);
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> counts = new ArrayList<Integer>();
        ArrayList<Token> samples = new ArrayList<Token>();
        groupChips(p.getBag(), names, counts, samples);

        int cols = 4;
        int rows = Math.max(1, (names.size() + cols - 1) / cols);
        int w = 300;
        int h = 66 + rows * 40 + 42;
        Rectangle f = cauldrons.get(hoverSeat).getFrameBounds();
        int bx = SEAT_X[hoverSeat] < DESIGN_WIDTH / 2 ? f.x + f.width + 8 : f.x - w - 8;
        int by = Math.max(6, Math.min(f.y + 20, DESIGN_HEIGHT - h - 6));

        g.setColor(new Color(0, 0, 0, 110));
        g.fillRoundRect(bx + 3, by + 4, w, h, 14, 14);
        g.setColor(new Color(244, 233, 205));
        g.fillRoundRect(bx, by, w, h, 14, 14);
        ((Graphics2D) g).setStroke(new BasicStroke(2));
        g.setColor(new Color(110, 70, 40));
        g.drawRoundRect(bx, by, w, h, 14, 14);
        ((Graphics2D) g).setStroke(new BasicStroke(1));

        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 17));
        String whose = p.getPlayerName().equals("You") ? "Your bag" : p.getPlayerName() + "'s bag";
        g.drawString(whose + " (" + p.getBag().size() + " chips)", bx + 14, by + 26);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(100, 75, 50));
        g.drawString("Chips still in the bag. " + p.getPlacedTokens().size() + " in the pot right now.", bx + 14, by + 46);

        if (names.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g.drawString("The bag is empty.", bx + 14, by + 80);
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        for (int i = 0; i < names.size(); i++) {
            int cx = bx + 14 + (i % cols) * 70;
            int cy = by + 60 + (i / cols) * 40;
            CauldronView.drawToken(g, samples.get(i), cx + 16, cy + 16, 30);
            g.setColor(new Color(60, 40, 25));
            g.drawString("x" + counts.get(i), cx + 35, cy + 22);
        }
        CauldronTile space = game.getScoringSpace(p);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.setColor(new Color(150, 105, 20));
        g.drawString("Gold ring = scoring space: " + space.getVictoryPoints() + " points, " + space.getMoney() + " coins"
                + (space.containsRuby() ? ", 1 ruby" : ""), bx + 14, by + h - 27);
        g.setFont(new Font("SansSerif", Font.ITALIC, 11));
        g.setColor(new Color(120, 95, 70));
        g.drawString("Click the cauldron to see it bigger", bx + 14, by + h - 9);
    }

    private void drawBookShelf(Graphics g) {
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        for (int i = 0; i < BOOK_COLORS.length; i++) {
            Rectangle r = bookShelf[i];
            BufferedImage img = loadImage("book_" + BOOK_COLORS[i] + ".png", false);
            if (img != null) {
                g.drawImage(img, r.x, r.y, r.width, r.height, this);
            } else {
                g.setColor(new Color(236, 222, 190));
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            if (game.getRound() < BOOK_ROUND[i]) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(255, 236, 180));
                String when = "Round " + BOOK_ROUND[i];
                FontMetrics fm = g.getFontMetrics();
                g.drawString(when, r.x + (r.width - fm.stringWidth(when)) / 2, r.y + r.height / 2 + 4);
            }
        }
        g.setFont(new Font("SansSerif", Font.ITALIC, 11));
        g.setColor(new Color(236, 222, 190));
        g.drawString("Ingredient books (Set 1). Click one to read it.", bookShelf[0].x, 664);
        g.drawString("Hover a cauldron: bag and scoring space.", bookShelf[4].x, 664);
    }

    private void drawBooks(Graphics g) {
        Rectangle panel = new Rectangle(130, 30, 1020, 610);
        g.setColor(new Color(244, 233, 205));
        g.fillRoundRect(panel.x, panel.y, panel.width, panel.height, 18, 18);
        ((Graphics2D) g).setStroke(new BasicStroke(3));
        g.setColor(new Color(110, 70, 40));
        g.drawRoundRect(panel.x, panel.y, panel.width, panel.height, 18, 18);
        ((Graphics2D) g).setStroke(new BasicStroke(1));

        g.setColor(new Color(60, 40, 25));
        g.setFont(new Font("Serif", Font.BOLD, 28));
        centerText(g, "Ingredient Books: Set 1", 640, 68);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        centerText(g, "This game only uses the Set 1 books. Orange, black, green, blue and red are out from round 1. Yellow comes out in round 2 and purple in round 3.", 640, 90);

        int bw = 200;
        int bh = 130;
        for (int i = 0; i < BOOK_COLORS.length; i++) {
            int row = i < 4 ? 0 : 1;
            int col = i < 4 ? i : i - 4;
            int count = row == 0 ? 4 : 3;
            int startX = 640 - (count * bw + (count - 1) * 24) / 2;
            int bx = startX + col * (bw + 24);
            int by = row == 0 ? 100 : 276;
            BufferedImage img = loadImage("book_" + BOOK_COLORS[i] + ".png", false);
            if (img != null) {
                g.drawImage(img, bx, by, bw, bh, this);
            }
            g.setColor(new Color(150, 120, 80));
            g.drawRect(bx, by, bw, bh);
            String name = BOOK_COLORS[i].substring(0, 1).toUpperCase() + BOOK_COLORS[i].substring(1);
            String when = game.getRound() >= BOOK_ROUND[i] ? "Out now" : "Comes out in round " + BOOK_ROUND[i];
            g.setColor(new Color(60, 40, 25));
            g.setFont(new Font("Serif", Font.BOLD, 15));
            centerText(g, name + " book", bx + bw / 2, by + bh + 18);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(game.getRound() >= BOOK_ROUND[i] ? new Color(46, 120, 70) : new Color(150, 90, 40));
            centerText(g, when, bx + bw / 2, by + bh + 34);
        }

        g.setFont(new Font("Serif", Font.BOLD, 18));
        g.setColor(new Color(60, 40, 25));
        centerText(g, "Bonus die faces", 640, 476);
        String[] faces = { "1 VP", "1 VP", "2 VP", "Ruby", "Droplet", "Pumpkin" };
        String[] labels = { "1 point", "1 point", "2 points", "1 ruby", "droplet +1", "orange chip" };
        int size = 50;
        int startX = 640 - (faces.length * size + (faces.length - 1) * 34) / 2;
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int i = 0; i < faces.length; i++) {
            int fx = startX + i * (size + 34);
            BufferedImage img = image(dieImageName(faces[i]));
            if (img != null) {
                g.drawImage(img, fx, 486, size, size, this);
            }
            centerText(g, labels[i], fx + size / 2, 552);
        }

        drawButton(g, closeBooksButton, "Close");
    }

    public int activeSeat() {
        if (phase == GAME_OVER || active < 0 || active >= cauldrons.size()) {
            return -1;
        }
        Player p = user();
        if (p instanceof AIPlayer) {
            return -1;
        }
        if (phase == BREWING && isFinished(p) && choiceType == CHOICE_NONE) {
            return -1;
        }
        return active;
    }

    public Player user() {
        if (active < 0) {
            return game.getPlayers().get(0);
        }
        return game.getPlayers().get(active);
    }

    public boolean isFinished(Player p) {
        if (p.isStopped()) {
            return true;
        }
        if (p.getPotPosition() >= 53 && !p.hasExploded()) {
            return true;
        }
        if (p.hasExploded()) {
            return true;
        }
        return false;
    }

    public int randomDelay() {
        return AI_MIN_DELAY + (int) (Math.random() * (AI_MAX_DELAY - AI_MIN_DELAY + 1));
    }

    public void addLog(String line) {
        ArrayList<String> lines = wrap(line, 66);
        for (int i = 0; i < lines.size(); i++) {
            pendingLog.add(lines.get(i));
        }
    }

    private void logTick() {
        long now = System.currentTimeMillis();
        if (pendingLog.size() > 0 && now >= nextLogTime) {
            String line = pendingLog.remove();
            int at = line.indexOf(" rolls the bonus die: ");
            if (at > 0) {
                dieRoller = line.substring(0, at);
                dieFace = line.substring(at + " rolls the bonus die: ".length());
                dieRollStart = now;
            }
            log.add(line);
            while (log.size() > LOG_LINES) {
                log.remove();
            }
            if (pendingLog.size() > LOG_LINES) {
                nextLogTime = now + LOG_FAST_DELAY;
            } else {
                nextLogTime = now + LOG_DELAY;
            }
            repaint();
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
        logSpot = new Rectangle(400, 345, 480, 172);
        dieSpot = new Rectangle(400, 521, 480, 45);
        bookShelf = new Rectangle[BOOK_COLORS.length];
        for (int i = 0; i < 4; i++) {
            bookShelf[i] = new Rectangle(14 + i * 72, 604, 64, 43);
        }
        for (int i = 4; i < BOOK_COLORS.length; i++) {
            bookShelf[i] = new Rectangle(1012 + (i - 4) * 86, 604, 64, 43);
        }
        closeBooksButton = new Rectangle(580, 578, 120, 40);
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
            top = push(stack, seen, top, x);
            top = push(stack, seen, top, (h - 1) * w + x);
        }
        for (int y = 0; y < h; y++) {
            top = push(stack, seen, top, y * w);
            top = push(stack, seen, top, y * w + w - 1);
        }
        while (top > 0) {
            int p = stack[--top];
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
            if (px > 0) {
                top = push(stack, seen, top, p - 1);
            }
            if (px < w - 1) {
                top = push(stack, seen, top, p + 1);
            }
            if (py > 0) {
                top = push(stack, seen, top, p - w);
            }
            if (py < h - 1) {
                top = push(stack, seen, top, p + w);
            }
        }
        return out;
    }

    private static int push(int[] stack, boolean[] seen, int top, int p) {
        if (seen[p]) {
            return top;
        }
        seen[p] = true;
        stack[top] = p;
        return top + 1;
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
        int turn = activeSeat();
        for (int i = 0; i < cauldrons.size(); i++) {
            cauldrons.get(i).setMyTurn(i == turn);
        }
        for (int i = 0; i < players.size() && i < cauldrons.size(); i++) {
            drawCauldron(g, players.get(i), i);
        }

        drawScoringBoard(g);
        drawFortuneCard(g);
        drawLog(g);
        drawBonusDie(g);
        drawBookShelf(g);
        drawControls(g);
        if (turn >= 0) {
            cauldrons.get(turn).drawTurnArrow(g);
        }

        if (phase == BUYING && shopOpen) {
            drawShop(g);
        }
        if (phase == GAME_OVER) {
            drawFinalScores(g);
        }
        drawBagTooltip(g);
        if (booksOpen) {
            g2.setTransform(original);
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(0, 0, getWidth(), getHeight());
            g2.translate(offsetX, offsetY);
            g2.scale(scale, scale);
            drawBooks(g);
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
        cauldrons.get(seat).draw(g);
        drawMaterials(g, p, seat);
    }

    public void drawMaterials(Graphics g, Player p, int seat) {
        boolean leftSide = SEAT_X[seat] < 640;
        int x = leftSide ? SEAT_X[seat] + BOARD_WIDTH + 12 : SEAT_X[seat] - 58;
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

        if (phase == BUYING) {
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(new Color(250, 210, 90));
            g.drawString(p.getMoney() + "c", x, y + 50);
        }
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

        int round = Math.max(1, Math.min(9, game.getRound()));
        BufferedImage flame = loadImage("flame.png", false);
        if (flame != null) {
            int fx = r.x + LANTERNS[round - 1][0] * r.width / SCORE_IMAGE_WIDTH;
            int fy = r.y + LANTERNS[round - 1][1] * r.height / SCORE_IMAGE_HEIGHT;
            g.drawImage(flame, fx - 11, fy - 26, 22, 22, this);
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

    private boolean dieRolling() {
        return dieRoller != null && System.currentTimeMillis() - dieRollStart < DIE_ROLL_TIME;
    }

    private String dieMeaning(String face) {
        if (face.equals("Ruby")) {
            return "gets 1 ruby";
        } else if (face.equals("Pumpkin")) {
            return "gets an orange chip for their bag";
        } else if (face.equals("1 VP")) {
            return "gets 1 point";
        } else if (face.equals("2 VP")) {
            return "gets 2 points";
        } else if (face.equals("Droplet")) {
            return "moves their droplet 1 space";
        }
        return face;
    }

    private void drawBonusDie(Graphics g) {
        Rectangle r = dieSpot;
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);

        boolean rolling = dieRolling();
        String face = dieFace;
        int size = 37;
        int dx = r.x + 8;
        int dy = r.y + 4;
        Graphics2D g2 = (Graphics2D) g;
        AffineTransform before = g2.getTransform();
        if (rolling) {
            long t = System.currentTimeMillis() - dieRollStart;
            face = DIE_FACES[(int) ((t / 80 + dieRoller.length()) % DIE_FACES.length)];
            double spin = Math.sin(t / 60.0) * 0.35 * (1 - t / (double) DIE_ROLL_TIME);
            g2.rotate(spin, dx + size / 2.0, dy + size / 2.0);
        }
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(dx + 2, dy + 3, size, size, 10, 10);
        BufferedImage faceImg = image(dieImageName(face));
        if (faceImg != null) {
            g.drawImage(faceImg, dx, dy, size, size, null);
        } else {
            g.setColor(new Color(246, 238, 220));
            g.fillRoundRect(dx, dy, size, size, 10, 10);
            g.setColor(new Color(60, 40, 25));
            g.setFont(new Font("Serif", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(face, dx + (size - fm.stringWidth(face)) / 2, dy + size / 2 + 4);
        }
        g2.setTransform(before);

        g.setColor(new Color(255, 236, 180));
        g.setFont(new Font("Serif", Font.BOLD, 15));
        g.drawString("Bonus Die", dx + size + 14, r.y + 18);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(Color.WHITE);
        String text;
        if (dieRoller == null) {
            text = "At the end of each round, whoever got furthest without exploding rolls it.";
        } else if (rolling) {
            text = dieRoller + " is rolling...";
        } else {
            text = dieRoller + " rolled " + face + ": " + dieMeaning(face);
        }
        g.drawString(text, dx + size + 14, r.y + 36);
    }

    private String dieImageName(String face) {
        if (face.equals("Ruby")) {
            return "die_ruby.png";
        } else if (face.equals("Pumpkin")) {
            return "die_pumpkin.png";
        } else if (face.equals("Droplet")) {
            return "die_droplet.png";
        } else if (face.equals("2 VP")) {
            return "die_2.png";
        }
        return "die_1.png";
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
        if (pendingLog.size() > 0) {
            g.setColor(new Color(255, 255, 255, 140));
            g.setFont(new Font("SansSerif", Font.ITALIC, 11));
            g.drawString("more coming...", r.x + r.width - 90, r.y + r.height - 8);
        }
    }

    public void drawControls(Graphics g) {
        if (phase == BREWING) {
            Player you = user();
            if (!isFinished(you)) {
                boolean last = game.isLastRound();
                boolean waiting = !othersHaveRevealed(active);
                drawButton(g, drawButton, last ? "Reveal Chip" : "Draw Chip", !waiting);
                drawButton(g, stopButton, last ? "Reveal Nothing" : "Stop", !waiting);
                drawButton(g, flaskButton, "Use Flask", canUseFlask());
                String who = humanCount() > 1 ? you.getPlayerName() + "'s turn: " : "Your turn: ";
                String hint;
                if (waiting) {
                    who = "Stir! ";
                    hint = "waiting for everyone to reveal their chip...";
                } else if (last) {
                    who = "Stir! " + who;
                    hint = "reveal a chip, or reveal nothing to stop (white " + you.getWhiteChipTotal() + " of "
                            + you.getMaxCherryBombNum() + ")";
                } else if (canUseFlask()) {
                    hint = "you kept the white chip. You can still use your flask, or keep going";
                } else {
                    hint = "draw a chip or stop (white " + you.getWhiteChipTotal() + " of "
                            + you.getMaxCherryBombNum() + ")";
                }
                g.setColor(new Color(255, 236, 180));
                g.setFont(new Font("SansSerif", Font.BOLD, 14));
                centerText(g, who + hint, 640, 585);
            } else {
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.ITALIC, 15));
                centerText(g, "Waiting for the other players...", 640, 626);
            }
        } else if (phase == BUYING) {
            drawButton(g, booksButton, "Open Shop");
            drawButton(g, dropletButton, "Move Droplet");
            drawButton(g, refillButton, "Refill Flask");
            drawButton(g, doneButton, "Done Buying");
            Player you = user();
            String who = humanCount() > 1 ? you.getPlayerName() + ": " : "";
            g.setColor(new Color(255, 236, 180));
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            centerText(g, who + you.getMoney() + " coins, " + you.getNumRubies()
                    + " rubies. Buy up to 2 chips, then Done Buying", 640, 585);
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
        String title = "Congratulations, " + names + "!";
        if (winners.size() > 1) {
            title = "It's a tie! " + names + " share the win!";
        }
        int size = 26;
        g.setFont(new Font("Serif", Font.BOLD, size));
        while (size > 12 && g.getFontMetrics().stringWidth(title) > r.width - 30) {
            size--;
            g.setFont(new Font("Serif", Font.BOLD, size));
        }
        centerText(g, title, r.x + r.width / 2, r.y + 50);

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
            g.drawString(p.getNumVictoryPts() + (p.getNumVictoryPts() == 1 ? " point" : " points"), r.x + 290, r.y + 110 + i * 36);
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