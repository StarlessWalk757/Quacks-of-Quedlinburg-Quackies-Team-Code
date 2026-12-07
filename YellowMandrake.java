import java.util.*;

public class YellowMandrake extends Token {

    public YellowMandrake(int n, int v) {
        super(n, "If the previously played chip was white, put the white chip back into the bag", v);
        if (n == 1) {
            cost = 8;
        } else if (n == 2) {
            cost = 12;
        } else if (n == 4) {
            cost = 18;
        }
        setName("Yellow Mandrake");
    }

    public void onPlace(Player p, Game g) {
        ArrayList<Token> tokens = p.getPlacedTokens();
        for (int i = 1; i < tokens.size(); i++) {
            if (tokens.get(i) == this) {
                if (tokens.get(i - 1) instanceof WhiteCherryBomb) {
                    Token white = tokens.get(i - 1);
                    p.returnToBag(white);
                    if (g != null) {
                        g.addEvent(p.getPlayerName() + "'s yellow chip puts the white " + white.getNumSpaces() + " right before it back in the bag");
                    }
                }
            }
        }
    }
}