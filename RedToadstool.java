import java.util.*;

public class RedToadstool extends Token {

    public RedToadstool(int n, int v) {
        super(n, "If there are already orange chips in your pot, move the red chips forward according to the chart", v);
        if (n == 1) {
            cost = 6;
        } else if (n == 2) {
            cost = 10;
        } else if (n == 4) {
            cost = 16;
        }
        setName("Red Toadstool");
    }

    public void onPlace(Player p, Game g) {
        ArrayList<Token> tokens = p.getPlacedTokens();
        int cnt = 0;
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i) instanceof OrangePumpkin) {
                cnt++;
            }
        }
        int extra = 0;
        if (cnt == 1 || cnt == 2) {
            extra = 1;
        } else if (cnt >= 3) {
            extra = 2;
        }
        if (extra > 0) {
            p.moveLastToken(extra);
            if (g != null) {
                g.addEvent(p.getPlayerName() + "'s red chip moves " + extra + " extra " + (extra == 1 ? "space" : "spaces")
                        + " because of the " + cnt + " orange " + (cnt == 1 ? "chip" : "chips") + " in the pot");
            }
        }
    }
}