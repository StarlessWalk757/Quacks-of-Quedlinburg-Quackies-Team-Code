import java.util.*;

public class Game {
    private ArrayList<Player> players;
    private Scoreboard scoreboard;
    private Shop shop;
    private BonusDie bonusDie;
    private FortuneDeck fortuneDeck;
    private FortuneCard currentFortune;
    private int round;
    private int version;
    private final int MAX_ROUNDS = 9;

    private ArrayList<String> events;
    private HashMap<Player, Boolean> explodeChoices = new HashMap<Player, Boolean>();
    private HashMap<Player, Integer> pendingGifts = new HashMap<Player, Integer>();
    private HashSet<Player> brewChoiceUsed = new HashSet<Player>();

    public Game(ArrayList<String> playerNames, int version) {
        this(playerNames, version, 1);
    }

    public Game(ArrayList<String> playerNames, int version, int numHumans) {
        this(playerNames, version, firstSeats(playerNames.size(), numHumans));
    }

    private static boolean[] firstSeats(int size, int numHumans) {
        boolean[] human = new boolean[size];
        for (int i = 0; i < size && i < numHumans; i++) {
            human[i] = true;
        }
        return human;
    }

    public Game(ArrayList<String> playerNames, int version, boolean[] human) {
        this.version = version;
        players = new ArrayList<Player>();
        scoreboard = new Scoreboard();
        shop = new Shop(version);
        bonusDie = new BonusDie();
        fortuneDeck = new FortuneDeck();
        currentFortune = null;
        round = 0;
        events = new ArrayList<String>();

        for (int i = 0; i < playerNames.size(); i++) {
            Player p;
            if (i < human.length && human[i]) {
                p = new Player(playerNames.get(i), version);
            } else {
                p = new AIPlayer(playerNames.get(i), version);
            }
            giveStartingChips(p);
            players.add(p);
        }
    }

    private void giveStartingChips(Player p) {
        ArrayList<Token> chips = p.getTokenList();
        for (int i = 0; i < 4; i++) {
            chips.add(new WhiteCherryBomb(1, version));
        }
        chips.add(new WhiteCherryBomb(2, version));
        chips.add(new WhiteCherryBomb(2, version));
        chips.add(new WhiteCherryBomb(3, version));
        chips.add(new OrangePumpkin(version));
        chips.add(new GreenSpider(1, version));
    }

    public void playRound() {
        round++;
        explodeChoices.clear();
        brewChoiceUsed.clear();
        pendingGifts.clear();
        events.add("Round " + round + " begins");

        if (round == 6) {
            for (int i = 0; i < players.size(); i++) {
                players.get(i).getTokenList().add(new WhiteCherryBomb(1, version));
            }
            events.add("Round 6: everyone adds a white 1 to their chips");
        }
        if (round == 2) {
            events.add("The yellow book comes out: yellow chips can be bought from now on");
        } else if (round == 3) {
            events.add("The purple book comes out: purple chips can be bought from now on");
        }

        for (int i = 0; i < players.size(); i++) {
            players.get(i).setMaxCherryBombNum(7);
        }

        revealFortune();
        for(int i = 0; i < players.size(); i++){
            if(fortuneIs(22)){
                players.get(i).setOrangeBonus(1);
            } else {
                players.get(i).setOrangeBonus(0);
            }
        }
        giveRatTails();
        for (int i = 0; i < players.size(); i++) {
            brewingPhase(players.get(i));
        }
    }

    public void revealFortune() {
        currentFortune = fortuneDeck.drawCard();
        if (currentFortune == null) {
            return;
        }
        events.add("Fortune: " + currentFortune.getDescription());

        int id = currentFortune.getFortuneID();
        if (id == 5) {
            for (int i = 0; i < players.size(); i++) {
                applyBonus(players.get(i), bonusDie.roll());
            }
        } else if (id == 6) {
            int fewest = fewestPoints();
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                if (p.getNumVictoryPts() == fewest) {
                    p.getTokenList().add(new GreenSpider(1, version));
                    events.add(p.getPlayerName() + " gets a green 1");
                }
            }
        } else if (id == 11) {
            for (int i = 0; i < players.size(); i++) {
                players.get(i).moveDroplet(1);
            }
        } else if (id == 12) {
            int fewest = players.get(0).getNumRubies();
            for (int i = 1; i < players.size(); i++) {
                fewest = Math.min(fewest, players.get(i).getNumRubies());
            }
            for (int i = 0; i < players.size(); i++) {
                if (players.get(i).getNumRubies() == fewest) {
                    players.get(i).addRubies(1);
                }
            }
        } else if (id == 15) {
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setMaxCherryBombNum(9);
            }
        } else if (id == 9) {
            int[] sums = new int[players.size()];
            int lowest = Integer.MAX_VALUE;
            for (int i = 0; i < players.size(); i++) {
                ArrayList<Token> chips = new ArrayList<Token>(players.get(i).getTokenList());
                Collections.shuffle(chips);
                for (int j = 0; j < 5 && j < chips.size(); j++) {
                    sums[i] += chips.get(j).getNumSpaces();
                }
                lowest = Math.min(lowest, sums[i]);
            }
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                if (sums[i] == lowest) {
                    p.getTokenList().add(new BlueSkulls(2, version));
                    events.add(p.getPlayerName() + " drew a total of " + sums[i] + " and gets a blue 2");
                } else {
                    p.addRubies(1);
                    events.add(p.getPlayerName() + " drew a total of " + sums[i] + " and gets a ruby");
                }
            }
        }
    }

    public boolean isFortune(int id) {
        return fortuneIs(id);
    }

    public boolean needsStartChoice(Player p) {
        if (currentFortune == null) {
            return false;
        }
        int id = currentFortune.getFortuneID();
        if (id == 0) {
            return p.getRatTails() > 0;
        } else if (id == 8) {
            return p.getNumRubies() > 0;
        }
        return id == 1 || id == 3 || id == 4 || id == 7 || id == 10;
    }

    public boolean needsBrewChoice(Player p){
        if(currentFortune == null || brewChoiceUsed.contains(p)){
            return false;
        }
        int id = currentFortune.getFortuneID();
        if(id == 14){
            return p.hasDrawnFirstWhite();
        }
        return id == 16 || id == 17;
    }

    public boolean needsGiftChoice(Player p){
        return fortuneIs(19) && getPendingGifts(p) > 0;
    }

    public void drawForFortune(Player p, int count) {
        p.getPendingDraw().clear();
        for (int i = 0; i < count; i++) {
            Token t = p.drawToken();
            if (t != null) {
                p.getPendingDraw().add(t);
            }
        }
    }

    public static Token upgraded(Token t, int version) {
        int n = t.getNumSpaces();
        int next = 0;
        if (n == 1) {
            next = 2;
        } else if (n == 2) {
            next = 4;
        }
        if (next == 0) {
            return null;
        }
        if (t instanceof RedToadstool) {
            return new RedToadstool(next, version);
        } else if (t instanceof BlueSkulls) {
            return new BlueSkulls(next, version);
        } else if (t instanceof YellowMandrake) {
            return new YellowMandrake(next, version);
        } else if (t instanceof GreenSpider) {
            return new GreenSpider(next, version);
        }
        return null;
    }

    public static boolean anyUpgradable(ArrayList<Token> chips, int version) {
        for (int i = 0; i < chips.size(); i++) {
            if (upgraded(chips.get(i), version) != null) {
                return true;
            }
        }
        return false;
    }

    public Token colorChip(int color, int size) {
        if (color == 0) {
            return new BlueSkulls(size, version);
        } else if (color == 1) {
            return new RedToadstool(size, version);
        } else if (color == 2) {
            return new YellowMandrake(size, version);
        }
        return new GreenSpider(size, version);
    }

    public Token oneChip(int option) {
        if (option == 1) {
            return new OrangePumpkin(version);
        }
        return colorChip(option - 2, 1);
    }

    public int getPendingGifts(Player p) {
        if (pendingGifts.containsKey(p)) {
            return pendingGifts.get(p);
        }
        return 0;
    }

    public void applyFortuneChoice(Player p, int option) {
        if (currentFortune == null) {
            return;
        }
        int id = currentFortune.getFortuneID();
        String name = p.getPlayerName();

        if (id == 0) {
            int k = Math.min(Math.min(option, 3), p.getRatTails());
            if (k > 0) {
                p.setRatTails(p.getRatTails() - k);
                p.addRubies(k);
                p.resetStart();
                events.add(name + " gives up " + k + " rat tail(s) for " + k + " ruby(s)");
            } else {
                events.add(name + " keeps their rat tails");
            }
        } else if (id == 1) {
            ArrayList<Token> drawn = new ArrayList<Token>(p.getPendingDraw());
            p.getPendingDraw().clear();
            if (option >= 0 && option < drawn.size() && upgraded(drawn.get(option), version) != null) {
                Token old = drawn.get(option);
                Token up = upgraded(old, version);
                p.getTokenList().remove(old);
                p.getTokenList().add(up);
                drawn.set(option, up);
                events.add(name + " trades " + chipName(old) + " for " + chipName(up));
            } else if (!anyUpgradable(drawn, version)) {
                p.gainChip(new GreenSpider(1, version));
                events.add(name + " can't trade and takes a green 1");
            } else {
                events.add(name + " doesn't trade");
            }
            for (int i = 0; i < drawn.size(); i++) {
                p.fillBag(drawn.get(i));
            }
        } else if (id == 3) {
            if (option == 0) {
                p.moveDroplet(2);
                p.resetStart();
                events.add(name + " moves their droplet 2 spaces");
            } else {
                p.gainChip(new PurpleGhost(1, version));
                events.add(name + " takes a purple chip");
            }
        } else if (id == 4) {
            if (option == 0) {
                p.gainChip(new BlackMoth(1, version));
                events.add(name + " takes a black chip");
            } else if (option == 1) {
                p.addRubies(3);
                events.add(name + " takes 3 rubies");
            } else {
                Token t = colorChip(option - 2, 2);
                p.gainChip(t);
                events.add(name + " takes a " + chipName(t));
            }
        } else if (id == 7) {
            if (option == 0) {
                p.addVP(p.getRatTails());
                events.add(name + " takes " + p.getRatTails() + " points for their rat tails");
            } else {
                Token t = colorChip(option - 1, 4);
                p.gainChip(t);
                events.add(name + " takes a " + chipName(t));
            }
        } else if (id == 8) {
            if (option > 0 && p.getNumRubies() > 0) {
                Token t = oneChip(option);
                p.spendRubies(1);
                p.gainChip(t);
                events.add(name + " trades a ruby for a " + chipName(t));
            } else {
                events.add(name + " doesn't trade");
            }
        } else if (id == 10) {
            if (option == 1) {
                Token white = null;
                ArrayList<Token> chips = p.getTokenList();
                for (int i = 0; i < chips.size() && white == null; i++) {
                    if (chips.get(i) instanceof WhiteCherryBomb && chips.get(i).getNumSpaces() == 1) {
                        white = chips.get(i);
                    }
                }
                if (white != null) {
                    p.removeChip(white);
                    events.add(name + " removes a white 1 from their bag");
                }
            } else {
                p.addVP(4);
                events.add(name + " takes 4 points");
            }
        } else if (id == 14) {
            if (option == 1 && p.takeBackLast()) {
                brewChoiceUsed.add(p);
                events.add(name + " puts their first white chip back in the bag");
            }
        } else if (id == 16) {
            if (option == 1) {
                brewChoiceUsed.add(p);
                p.restartBrewing();
                events.add(name + " starts the round over");
            } else {
                events.add(name + " keeps going");
            }
        } else if (id == 17) {
            brewChoiceUsed.add(p);
            ArrayList<Token> drawn = new ArrayList<Token>(p.getPendingDraw());
            p.getPendingDraw().clear();
            Token chosen = null;
            if (option >= 0 && option < drawn.size() && !(drawn.get(option) instanceof WhiteCherryBomb)) {
                chosen = drawn.get(option);
            }
            for (int i = 0; i < drawn.size(); i++) {
                if (drawn.get(i) != chosen) {
                    p.fillBag(drawn.get(i));
                }
            }
            if (chosen != null && p.placeToken(chosen)) {
                chosen.onPlace(p, this);
                p.updateExploded();
                events.add(name + " places a " + chipName(chosen) + " after stopping");
            } else {
                events.add(name + " doesn't place an extra chip");
            }
        } else if (id == 19) {
            int left = getPendingGifts(p);
            if (left > 0) {
                pendingGifts.put(p, left - 1);
                Token t = colorChip(option, 2);
                p.getTokenList().add(t);
                events.add(name + " gets a " + chipName(t));
            }
        }
    }

    public void giveRatTails() {
        int leaderPoints = mostPoints();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            int tails = 0;
            if (round >= 2) {
                tails = scoreboard.countRatTails(leaderPoints, p.getNumVictoryPts());
            }
            if (fortuneIs(2)) {
                tails = tails * 2;
            }
            p.setRatTails(tails);
            if (tails > 0) {
                events.add("Rats: " + p.getPlayerName() + " gets " + tails + (tails == 1 ? " rat tail" : " rat tails")
                        + " and starts " + tails + (tails == 1 ? " space" : " spaces") + " past their droplet");
            }
        }
    }

    public void addEvent(String e) {
        events.add(e);
    }

    public void brewingPhase(Player p) {
        p.resetRound();
    }

    public void evaluationPhase() {
        int furthest = -1;
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (!p.hasExploded()) {
                furthest = Math.max(furthest, lastChipSpace(p));
            }
        }
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p.hasExploded() && lastChipSpace(p) > furthest) {
                events.add(p.getPlayerName() + " got the furthest but exploded, so they can't roll the bonus die");
            }
        }
        if (furthest >= 0) {
            int rolls = 1;
            if (fortuneIs(13)) {
                rolls = 2;
            }
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                if (!p.hasExploded() && lastChipSpace(p) == furthest) {
                    for (int r = 0; r < rolls; r++) {
                        applyBonus(p, bonusDie.roll());
                    }
                }
            }
        }

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            ArrayList<Token> placed = p.getPlacedTokens();
            for (int j = 0; j < placed.size(); j++) {
                placed.get(j).onEvaluate(p, this);
            }
        }

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            CauldronTile space = scoringSpace(p);

            if (space.containsRuby()) {
                p.addRubies(1);
                if (fortuneIs(20)) {
                    p.addRubies(1);
                }
                if (fortuneIs(21)) {
                    p.addVP(2);
                }
                events.add(p.getPlayerName() + " gets a ruby");
            }

            if (!p.hasExploded()) {
                p.addVP(space.getVictoryPoints());
                p.setMoney(space.getMoney());
                events.add(p.getPlayerName() + ": +" + space.getVictoryPoints()
                        + " points, " + space.getMoney() + " coins to spend");
            } else if (explodeChoices.containsKey(p) ? explodeChoices.get(p) : wantsMoneyAfterExploding()) {
                p.setMoney(space.getMoney());
                events.add(p.getPlayerName() + " exploded and takes "
                        + space.getMoney() + " coins");
            } else {
                p.setMoney(0);
                p.addVP(space.getVictoryPoints());
                events.add(p.getPlayerName() + " exploded and takes "
                        + space.getVictoryPoints() + " points");
            }
        }

        if (fortuneIs(18)) {
            for (int i = 0; i < players.size(); i++) {
                Player p = players.get(i);
                if (p.getWhiteChipTotal() == 7) {
                    p.moveDroplet(1);
                    events.add(p.getPlayerName() + " has exactly 7 white and moves their droplet");
                }
            }
        }

        if (fortuneIs(19)) {
            for (int i = 0; i < players.size(); i++) {
                if (players.get(i).hasExploded()) {
                    Player left = players.get((i + 1) % players.size());
                    if (left instanceof AIPlayer) {
                        Token t = colorChip(((AIPlayer) left).chooseFortuneOption(19, this), 2);
                        left.getTokenList().add(t);
                        events.add(left.getPlayerName() + " gets a " + chipName(t) + " because "
                                + players.get(i).getPlayerName() + " exploded");
                    } else {
                        pendingGifts.put(left, getPendingGifts(left) + 1);
                    }
                }
            }
        }

        if (fortuneIs(23)) {
            for (int i = 0; i < players.size(); i++) {
                players.get(i).fillFlask();
            }
            events.add("Everyone's flask gets refilled for free");
        }
    }

    public void chooseAfterExploding(Player p, boolean takeMoney) {
        explodeChoices.put(p, takeMoney);
    }

    public CauldronTile getScoringSpace(Player p) {
        return scoringSpace(p);
    }

    private boolean wantsMoneyAfterExploding() {
        return round <= 5;
    }

    public void buyPhase(Player p) {
        if (!(p instanceof AIPlayer)) {
            return;
        }
        AIPlayer ai = (AIPlayer) p;

        ArrayList<Token> wanted = ai.chooseChips(shop.getAvailable(round));
        for (int i = 0; i < wanted.size(); i++) {
            if (shop.buy(ai, wanted.get(i))) {
                events.add(ai.getPlayerName() + " bought " + chipName(wanted.get(i)));
            }
        }

        while (ai.wantsDroplet() && ai.getNumRubies() >= 2) {
            ai.spendRubies(2);
            ai.moveDroplet(1);
            events.add(ai.getPlayerName() + " moves its droplet");
        }
    }

    public void endGame() {
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            int bonus = p.getMoney() / 5 + p.getNumRubies() / 2;
            p.addVP(bonus);
            events.add(p.getPlayerName() + ": +" + bonus + " points from leftover coins and rubies");
        }
        if (tieWasBroken()) {
            ArrayList<Player> winners = getWinners();
            events.add("Tie on points! " + winners.get(0).getPlayerName()
                    + " got furthest in their pot in the last round, so they win the tie");
        }
    }

    public ArrayList<Player> getWinners() {
        int best = mostPoints();
        ArrayList<Player> tied = new ArrayList<Player>();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getNumVictoryPts() == best) {
                tied.add(players.get(i));
            }
        }
        int furthest = -1;
        for (int i = 0; i < tied.size(); i++) {
            furthest = Math.max(furthest, lastChipSpace(tied.get(i)));
        }
        ArrayList<Player> winners = new ArrayList<Player>();
        for (int i = 0; i < tied.size(); i++) {
            if (lastChipSpace(tied.get(i)) == furthest) {
                winners.add(tied.get(i));
            }
        }
        return winners;
    }

    public boolean tieWasBroken() {
        int best = mostPoints();
        int tied = 0;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getNumVictoryPts() == best) {
                tied++;
            }
        }
        return tied > getWinners().size();
    }

    public boolean isLastRound() {
        return round >= MAX_ROUNDS;
    }

    private void applyBonus(Player p, String face) {
        if (face.equals("1 VP")) {
            p.addVP(1);
        } else if (face.equals("2 VP")) {
            p.addVP(2);
        } else if (face.equals("Ruby")) {
            p.addRubies(1);
        } else if (face.equals("Droplet")) {
            p.moveDroplet(1);
        } else if (face.equals("Pumpkin")) {
            p.getTokenList().add(new OrangePumpkin(version));
        }
        events.add(p.getPlayerName() + " rolls the bonus die: " + face);
    }

    private int lastChipSpace(Player p) {
        ArrayList<CauldronTile> pot = p.getCauldron().pot;
        for (int i = pot.size() - 1; i >= 0; i--) {
            if (pot.get(i).getToken() != null) {
                return i;
            }
        }
        return p.getPotPosition();
    }

    private CauldronTile scoringSpace(Player p) {
        ArrayList<CauldronTile> pot = p.getCauldron().pot;
        int index = lastChipSpace(p) + 1;
        if (index >= pot.size()) {
            index = pot.size() - 1;
        }
        return pot.get(index);
    }

    private boolean fortuneIs(int id) {
        return currentFortune != null && currentFortune.getFortuneID() == id;
    }

    private int mostPoints() {
        int most = players.get(0).getNumVictoryPts();
        for (int i = 1; i < players.size(); i++) {
            most = Math.max(most, players.get(i).getNumVictoryPts());
        }
        return most;
    }

    private int fewestPoints() {
        int fewest = players.get(0).getNumVictoryPts();
        for (int i = 1; i < players.size(); i++) {
            fewest = Math.min(fewest, players.get(i).getNumVictoryPts());
        }
        return fewest;
    }

    public static String chipName(Token t) {
        String color = "chip";
        if (t instanceof WhiteCherryBomb) {
            color = "white";
        } else if (t instanceof OrangePumpkin) {
            color = "orange";
        } else if (t instanceof RedToadstool) {
            color = "red";
        } else if (t instanceof BlueSkulls) {
            color = "blue";
        } else if (t instanceof YellowMandrake) {
            color = "yellow";
        } else if (t instanceof GreenSpider) {
            color = "green";
        } else if (t instanceof PurpleGhost) {
            color = "purple";
        } else if (t instanceof BlackMoth) {
            color = "black";
        }
        return color + " " + t.getNumSpaces();
    }

    public ArrayList<String> pollEvents() {
        ArrayList<String> copy = new ArrayList<String>(events);
        events.clear();
        return copy;
    }

    public int getRound() {
        return round;
    }

    public int getMaxRounds() {
        return MAX_ROUNDS;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public Shop getShop() {
        return shop;
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public int getVersion() {
        return version;
    }

    public FortuneCard getCurrentFortune() {
        return currentFortune;
    }
}