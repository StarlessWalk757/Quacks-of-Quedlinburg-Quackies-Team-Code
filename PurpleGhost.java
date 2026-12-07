import java.util.*;

public class PurpleGhost extends Token {

    public PurpleGhost(int n, int v) {
        super(n, "For 1, 2, or 3 purple chips, you receive the indicated bonus.", v);

        cost = 9;
        setName("Purple Ghost");
    }

    public void onEvaluate(Player p, Game g) {
        ArrayList<Token> tokens = p.getPlacedTokens();
        int cnt = 0;
        Token first = null;
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i) instanceof PurpleGhost) {
                cnt++;
                if (first == null) {
                    first = tokens.get(i);
                }
            }
        }
        if (first != this) {
            return;
        }

        String bonus;
        if (cnt == 1) {
            p.addVP(1);
            bonus = "+1 point";
        } else if (cnt == 2) {
            p.addVP(1);
            p.addRubies(1);
            bonus = "+1 point and 1 ruby";
        } else {
            p.addVP(2);
            p.moveDroplet(1);
            bonus = "+2 points and droplet +1";
        }
        if (g != null) {
            g.addEvent(p.getPlayerName() + "'s " + cnt + " purple " + (cnt == 1 ? "chip" : "chips") + ": " + bonus);
        }
    }
}