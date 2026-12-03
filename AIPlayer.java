import java.util.ArrayList;
public class AIPlayer extends Player {
    private double riskTolerance;
    public AIPlayer(String name, int version) {
        super(name, version);
        // Random risk tolerance between 0.2 and 0.4
        riskTolerance = 0.2 + (Math.random() * 0.2);
    }


    public double getRiskTolerance() {
        return riskTolerance;
    }


    // Calculates the chance of drawing a white chip
    // that would cause an explosion.
    public double explodeChance() {
    int totalChips = getBag().size();
    if (totalChips == 0) {
        return 0.0;
    }
    int badChips = 0;
    int safeLimit = getMaxCherryBombNum() - getWhiteChipTotal();

    for (int i = 0; i < getBag().size(); i++) {

        Token token = getBag().get(i);

        if (token.getName().equalsIgnoreCase("White Cherry Bomb")
                && token.getNumSpaces() > safeLimit) {

            badChips++;
        }
    }

    return (double) badChips / totalChips;
}


    // Decides whether the AI should draw another chip.
    public boolean wantsToDraw() {


        if (getBag().isEmpty()) {
            return false;
        }


        if (hasExploded() || isStopped()) {
            return false;
        }


        return explodeChance() <= riskTolerance;
    }


    // Decides whether the AI should use its flask.
    public boolean wantsFlask(Token drawn) {


        if (drawn == null || !isHasFlask()) {
            return false;
        }


        if (!drawn.getName().equalsIgnoreCase("White Cherry Bomb")) {
            return false;
        }


        int possibleTotal = getWhiteChipTotal() + drawn.getNumSpaces();


       if (possibleTotal > getMaxCherryBombNum()) {
            return true;
        }


        return false;
    }


    // Chooses up to two affordable chips.
    // AI chooses the most expensive chips.
    public ArrayList<Token> chooseChips(ArrayList<Token> shop) {


        ArrayList<Token> purchased = new ArrayList<Token>();
        ArrayList<Token> available = new ArrayList<Token>(shop);


        // Sort from most expensive to least expensive.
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


    // AI moves its droplet if it has at least 2 rubies.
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
}
