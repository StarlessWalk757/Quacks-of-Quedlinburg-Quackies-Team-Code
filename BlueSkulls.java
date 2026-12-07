import java.util.*;

public class BlueSkulls extends Token {

    public BlueSkulls(int n, int v) {
        super(n, "Draw 1/2/4 chips from your bag. You may place 1 of them in your pot.", v);
        if (n == 1) {
            cost = 5;
        } else if (n == 2) {
            cost = 10;
        } else if (n == 4) {
            cost = 19;
        }
        setName("Blue Skulls");
    }

    public void onPlace(Player p, Game g) {
        ArrayList<Token> drawn = new ArrayList<Token>();
        for (int i = 0; i < getNumSpaces(); i++) {
            Token t = p.drawToken();
            if (t != null) {
                drawn.add(t);
            }
        }

        if (g != null && !(p instanceof AIPlayer)) {
            p.getPendingDraw().addAll(drawn);
            return;
        }

        Token chosen = null;
        for (int i = 0; i < drawn.size(); i++) {
            Token t = drawn.get(i);
            if (!(t instanceof WhiteCherryBomb)) {
                if (chosen == null || t.getNumSpaces() > chosen.getNumSpaces()) {
                    chosen = t;
                }
            }
        }

        for (int i = 0; i < drawn.size(); i++) {
            if (drawn.get(i) != chosen) {
                p.fillBag(drawn.get(i));
            }
        }

        if (g != null) {
            String what = chosen == null ? "puts them all back" : "places a " + Game.chipName(chosen);
            g.addEvent(p.getPlayerName() + "'s blue " + getNumSpaces() + " lets them draw " + drawn.size()
                    + (drawn.size() == 1 ? " chip" : " chips") + " and they " + what);
        }
        if (chosen != null && p.placeToken(chosen)) {
            chosen.onPlace(p, g);
        }
    }
}