import java.util.*;

public class Player {
    private String playerName;
    private int version;
    private int numRubies;
    private int numVictoryPts;
    private int money;
    private int dropletLocation;
    private int potPosition;
    private int ratTails;
    private boolean hasFlask;
    private boolean exploded;
    private boolean stopped;
    private ArrayList<Token> boughtThisRound;
    private ArrayList<Token> bag;
    Cauldron cauldron;
    private ArrayList<Token> tokenList;
    private int maxCherryBombNum;
    private ArrayList<Token> pendingDraw = new ArrayList<Token>();
    private boolean drawnFirstWhite;
    private boolean restartOffered;
    private boolean fortuneDrawUsed;
    private int orangeBonus;

    public void setOrangeBonus(int orangeBonus) {
        this.orangeBonus = orangeBonus;
    }

    public Player(String name, int ver) {
        playerName = name;
        version = ver;
        boughtThisRound = new ArrayList<>();
        bag = new ArrayList<>();
        tokenList = new ArrayList<>();
        cauldron = new Cauldron();
        maxCherryBombNum = 7;
        hasFlask = true;
        numRubies = 1;
        orangeBonus = 0;
    }

    public boolean useFlask() {
        if (!hasFlask) {
            return false;
        }
        if (!takeBackLast()) {
            return false;
        }
        hasFlask = false;
        return true;
    }

    public boolean takeBackLast() {
        Token last = cauldron.removeLast();
        if (last == null) {
            return false;
        }
        bag.add(last);
        int index = cauldron.lastChipIndex();
        if (index < 0) {
            potPosition = startPosition();
        } else {
            potPosition = index;
        }
        updateExploded();
        return true;
    }

    public void restartBrewing() {
        cauldron = new Cauldron();
        bag = new ArrayList<>(tokenList);
        Collections.shuffle(bag);
        exploded = false;
        stopped = false;
        potPosition = startPosition();
        pendingDraw = new ArrayList<Token>();
    }

    public void gainChip(Token t) {
        tokenList.add(t);
        bag.add(t);
    }

    public boolean removeChip(Token t) {
        bag.remove(t);
        return tokenList.remove(t);
    }

    public void resetStart() {
        if (cauldron.lastChipIndex() < 0) {
            potPosition = startPosition();
        }
    }

    public void fillFlask() {
        hasFlask = true;
    }

    public void stopDrawing() {
        stopped = true;
    }

    public void moveDroplet(int c) {
        dropletLocation = dropletLocation + c;
        if (dropletLocation > cauldron.getTotalSpaces() - 1) {
            dropletLocation = cauldron.getTotalSpaces() - 1;
        }
    }

    public void addVP(int j) {
        numVictoryPts = numVictoryPts + j;
    }

    public void fillBag(Token token) {
        bag.add(token);
    }

    public Token drawToken() {
        if (bag.size() > 0) {
            Collections.shuffle(bag);
            Token temp = bag.get(0);
            bag.remove(0);
            return temp;
        } else {
            return null;
        }
    }

    public boolean placeToken(Token t) {
        int steps = t.getNumSpaces();
        if(t.getName().equals("Orange Pumpkin")){
            steps += orangeBonus;
        }
        int target = potPosition + steps;
        if (target > cauldron.getTotalSpaces() - 1) {
            target = cauldron.getTotalSpaces() - 1;
        }
        if (cauldron.isTaken(target)) {
            bag.add(t);
            stopped = true;
            return false;
        }
        potPosition = target;
        cauldron.placeAt(potPosition, t);
        if (potPosition >= cauldron.getTotalSpaces() - 1) {
            stopped = true;
        }
        return true;
    }

    public void moveLastToken(int spaces) {
        int index = cauldron.lastChipIndex();
        if (index < 0 || spaces <= 0) {
            return;
        }
        Token t = cauldron.removeLast();
        potPosition = index + spaces;
        if (potPosition > cauldron.getTotalSpaces() - 1) {
            potPosition = cauldron.getTotalSpaces() - 1;
        }
        cauldron.placeAt(potPosition, t);
        if (potPosition >= cauldron.getTotalSpaces() - 1) {
            stopped = true;
        }
    }

    public void returnToBag(Token t) {
        if (cauldron.remove(t)) {
            bag.add(t);
            updateExploded();
        }
    }

    public int getWhiteChipTotal() {
        return cauldron.whiteTotal();
    }

    public void updateExploded() {
        exploded = cauldron.checkExploded(maxCherryBombNum);
    }

    public boolean hasExploded() {
        return exploded;
    }

    public ArrayList<Token> getPlacedTokens() {
        return cauldron.getPlacedTokens();
    }

    public Cauldron getCauldron() {
        return cauldron;
    }

    public void addRubies(int n) {
        numRubies += n;
    }

    public void spendRubies(int n) {
        numRubies -= n;
    }

    public boolean refillFlask() {
        if (numRubies >= 2) {
            numRubies -= 2;
            hasFlask = true;
            return true;
        } else {
            return false;
        }
    }

    public void resetRound() {
        money = 0;
        boughtThisRound = new ArrayList<>();
        cauldron = new Cauldron();
        bag = new ArrayList<>(tokenList);
        Collections.shuffle(bag);
        exploded = false;
        stopped = false;
        potPosition = startPosition();
        pendingDraw = new ArrayList<Token>();
        drawnFirstWhite = false;
        restartOffered = false;
        fortuneDrawUsed = false;
    }

    public boolean hasDrawnFirstWhite() {
        return drawnFirstWhite;
    }

    public void setDrawnFirstWhite(boolean b) {
        drawnFirstWhite = b;
    }

    public boolean isRestartOffered() {
        return restartOffered;
    }

    public void setRestartOffered(boolean b) {
        restartOffered = b;
    }

    public boolean isFortuneDrawUsed() {
        return fortuneDrawUsed;
    }

    public void setFortuneDrawUsed(boolean b) {
        fortuneDrawUsed = b;
    }

    public ArrayList<Token> getPendingDraw() {
        return pendingDraw;
    }

    private int startPosition() {
        int start = dropletLocation + ratTails;
        if (start > cauldron.getTotalSpaces() - 1) {
            start = cauldron.getTotalSpaces() - 1;
        }
        return start;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getVersion() {
        return version;
    }

    public int getNumRubies() {
        return numRubies;
    }

    public int getNumVictoryPts() {
        return numVictoryPts;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int m) {
        money = m;
    }

    public int getDropletLocation() {
        return dropletLocation;
    }

    public int getPotPosition() {
        return potPosition;
    }

    public int getRatTails() {
        return ratTails;
    }

    public void setRatTails(int v) {
        ratTails = v;
    }

    public boolean isHasFlask() {
        return hasFlask;
    }

    public boolean isStopped() {
        return stopped;
    }

    public ArrayList<Token> getBoughtThisRound() {
        return boughtThisRound;
    }

    public ArrayList<Token> getBag() {
        return bag;
    }

    public ArrayList<Token> getTokenList() {
        return tokenList;
    }

    public int getMaxCherryBombNum() {
        return maxCherryBombNum;
    }

    public void setMaxCherryBombNum(int n) {
        maxCherryBombNum = n;
    }
}