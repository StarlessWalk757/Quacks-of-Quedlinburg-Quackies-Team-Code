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

        if (cnt == 1) {
            p.addVP(1);
        } else if (cnt == 2) {
            p.addVP(1);
            p.addRubies(1);
        } else if (cnt >= 3) {
            p.addVP(2);
            p.moveDroplet(1);
        }
    }
}