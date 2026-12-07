import java.util.*;

public class BlackMoth extends Token {

    public BlackMoth(int n, int v) {
        super(n, "If you have more black chips than one neighbor, move your droplet 1 space. If you have more than both neighbors, also take 1 ruby.",
                v);

        cost = 10;
        setName("Black Moth");
    }

    public void onEvaluate(Player p, Game g) {
        ArrayList<Token> tokens = p.getPlacedTokens();
        Token first = null;
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i) instanceof BlackMoth) {
                first = tokens.get(i);
                break;
            }
        }
        if (first != this || g == null) {
            return;
        }

        ArrayList<Player> players = g.getPlayers();
        int me = players.indexOf(p);
        if (me < 0 || players.size() < 2) {
            return;
        }
        Player left = players.get((me + players.size() - 1) % players.size());
        Player right = players.get((me + 1) % players.size());

        int mine = countBlack(p);
        boolean beatsLeft = mine > countBlack(left);
        boolean beatsRight = mine > countBlack(right);

        if (beatsLeft && beatsRight) {
            p.moveDroplet(1);
            p.addRubies(1);
            g.addEvent(p.getPlayerName() + " has more black chips than both neighbors: droplet +1 and 1 ruby");
        } else if (beatsLeft || beatsRight) {
            p.moveDroplet(1);
            g.addEvent(p.getPlayerName() + " has more black chips than one neighbor: droplet +1");
        }
    }

    private int countBlack(Player p) {
        ArrayList<Token> tokens = p.getPlacedTokens();
        int cnt = 0;
        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i) instanceof BlackMoth) {
                cnt++;
            }
        }
        return cnt;
    }
}