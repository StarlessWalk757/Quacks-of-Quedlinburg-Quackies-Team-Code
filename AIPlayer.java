import java.util.ArrayList;
public class AIPlayer extends Player {
    private double riskTolerance;
    public AIPlayer(String name, int version) {
        super(name, version);
        riskTolerance = 0.2 + (Math.random() * 0.2);
    }

    public double getRiskTolerance() {
        return riskTolerance;
    }

    public double explodeChance() {
        int totalChips = getBag().size();
        if (totalChips == 0) {
            return 0.0;
        }
        int badChips = 0;
        int safeLimit = getMaxCherryBombNum() - getWhiteChipTotal();
        for (int i = 0; i < getBag().size(); i++) {
            Token token = getBag().get(i);
            if (token.getName().equalsIgnoreCase("White Cherry Bomb") && token.getNumSpaces() > safeLimit) {
                badChips++;
            }
        }
        return (double) badChips / totalChips;
    }

    public boolean wantsToDraw() {

        if (getBag().isEmpty()) {
            return false;
        }

        if (hasExploded() || isStopped()) {
            return false;
        }

        return explodeChance() <= riskTolerance;
    }

    public boolean wantsFlask(Token drawn) {
        if (drawn == null || !isHasFlask()) {
            return false;
        }
        if (!(drawn instanceof WhiteCherryBomb)) {
            return false;
        }
        int possibleTotal = getWhiteChipTotal() + drawn.getNumSpaces();
        return possibleTotal <= getMaxCherryBombNum() && possibleTotal >= getMaxCherryBombNum() - 1;
    }

    public ArrayList<Token> chooseChips(ArrayList<Token> shop) {

        ArrayList<Token> purchased = new ArrayList<Token>();
        ArrayList<Token> available = new ArrayList<Token>(shop);

        for (int i = 0; i < available.size(); i++) {

            for (int j = i + 1; j < available.size(); j++) {

                if (available.get(j).getCost() > available.get(i).getCost()) {

                    Token temp = available.get(i);
                    available.set(i, available.get(j));
                    available.set(j, temp);
                }
            }
        }

        int money = getMoney();

        for (int i = 0; i < available.size(); i++) {

            if (purchased.size() >= 2) {
                break;
            }

            Token token = available.get(i);

            if (token.getCost() <= money) {

                boolean alreadyHaveColor = false;

                for (int j = 0; j < purchased.size(); j++) {

                    if (purchased.get(j).getName()
                            .equalsIgnoreCase(token.getName())) {

                        alreadyHaveColor = true;
                    }
                }

                if (!alreadyHaveColor) {

                    purchased.add(token);
                    money -= token.getCost();
                }
            }
        }

        return purchased;
    }

    public boolean wantsDroplet() {

        if (getNumRubies() >= 2) {
            return true;
        }

        return false;
    }

    public int getWhiteChipTotal() {
        int total = 0;
        for (int i = 0; i < getPlacedTokens().size(); i++) {
            Token token = getPlacedTokens().get(i);
            if (token.getName().equalsIgnoreCase("White Cherry Bomb")) {
                total += token.getNumSpaces();
            }
        }
        return total;
    }

    public int chooseFortuneOption(int cardId, Game g) {
        if (cardId == 0) {
            return 0;
        } else if (cardId == 1) {
            ArrayList<Token> drawn = getPendingDraw();
            int best = -1;
            for (int i = 0; i < drawn.size(); i++) {
                if (Game.upgraded(drawn.get(i), getVersion()) != null
                        && (best < 0 || drawn.get(i).getNumSpaces() > drawn.get(best).getNumSpaces())) {
                    best = i;
                }
            }
            return best;
        } else if (cardId == 3) {
            return 0;
        } else if (cardId == 4) {
            return 1;
        } else if (cardId == 7) {
            if (getRatTails() >= 4) {
                return 0;
            }
            return 1;
        } else if (cardId == 8) {
            if (getNumRubies() >= 2) {
                return 3;
            }
            return 0;
        } else if (cardId == 10) {
            boolean hasWhiteOne = false;
            for (int i = 0; i < getTokenList().size(); i++) {
                if (getTokenList().get(i) instanceof WhiteCherryBomb && getTokenList().get(i).getNumSpaces() == 1) {
                    hasWhiteOne = true;
                }
            }
            if (g.getRound() <= 5 && hasWhiteOne) {
                return 1;
            }
            return 0;
        } else if (cardId == 14) {
            return 1;
        } else if (cardId == 16) {
            if (hasExploded() || getWhiteChipTotal() >= getMaxCherryBombNum() - 1) {
                return 1;
            }
            return 0;
        } else if (cardId == 17) {
            ArrayList<Token> drawn = getPendingDraw();
            int best = -1;
            for (int i = 0; i < drawn.size(); i++) {
                Token t = drawn.get(i);
                if (!(t instanceof WhiteCherryBomb) && (best < 0 || t.getNumSpaces() > drawn.get(best).getNumSpaces())) {
                    best = i;
                }
            }
            return best;
        } else if (cardId == 19) {
            return 1;
        }
        return 0;
    }
}
