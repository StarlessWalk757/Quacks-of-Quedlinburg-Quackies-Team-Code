import java.util.*;

public class Cauldron {
    private final int TOTAL_NUMBER_OF_SPACES = 54;
    private final int[] MONEY = {
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9,
            10, 11, 12, 13, 14, 15, 15, 16, 16, 17,
            17, 18, 18, 19, 19, 20, 20, 21, 21, 22,
            22, 23, 23, 24, 24, 25, 25, 26, 26, 27,
            27, 28, 28, 29, 29, 30, 30, 31, 31, 32,
            32, 33, 33, 35
    };
    private final int[] VICTORY_POINTS = {
            0, 0, 0, 0, 0, 0, 1, 1, 1, 1,
            2, 2, 2, 2, 3, 3, 3, 3, 4, 4,
            4, 4, 5, 5, 5, 5, 6, 6, 6, 7,
            7, 7, 8, 8, 8, 9, 9, 9, 10, 10,
            10, 11, 11, 11, 12, 12, 12, 13, 13, 13,
            14, 14, 15, 15
    };
    private final int[] RUBY_SPACES = { 5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52 };
    ArrayList<CauldronTile> pot;
    private CauldronTile lastSpace;

    public Cauldron() {
        pot = new ArrayList<CauldronTile>();
        for (int i = 0; i < TOTAL_NUMBER_OF_SPACES; i++) {
            boolean ruby = false;
            for (int j = 0; j < RUBY_SPACES.length; j++) {
                if (RUBY_SPACES[j] == i) {
                    ruby = true;
                }
            }
            pot.add(new CauldronTile(VICTORY_POINTS[i], MONEY[i], ruby, null));
        }
        lastSpace = pot.get(0);
    }

    public CauldronTile getLastSpace() {
        return lastSpace;
    }

    public void updateLastSpace() {
        CauldronTile curr = pot.get(0);
        for (int i = pot.size() - 1; i >= 0; i--) {
            if (pot.get(i).getToken() != null) {
                curr = pot.get(i);
                break;
            }
        }
        lastSpace = curr;
    }

    public void placeToken(Token t) {
        placeAt(lastChipIndex() + t.getNumSpaces(), t);
    }

    public boolean isTaken(int index) {
        if (index > TOTAL_NUMBER_OF_SPACES - 1) {
            index = TOTAL_NUMBER_OF_SPACES - 1;
        }
        return pot.get(index).getToken() != null;
    }

    public void placeAt(int index, Token t) {
        if (index > TOTAL_NUMBER_OF_SPACES - 1) {
            index = TOTAL_NUMBER_OF_SPACES - 1;
        }
        if (index < 0) {
            index = 0;
        }
        pot.get(index).setToken(t);
        updateLastSpace();
    }

    public int lastChipIndex() {
        for (int i = pot.size() - 1; i >= 0; i--) {
            if (pot.get(i).getToken() != null) {
                return i;
            }
        }
        return -1;
    }

    public Token removeLast() {
        int index = lastChipIndex();
        if (index < 0) {
            return null;
        }
        Token t = pot.get(index).getToken();
        pot.get(index).setToken(null);
        updateLastSpace();
        return t;
    }

    public boolean remove(Token t) {
        for (int i = 0; i < pot.size(); i++) {
            if (pot.get(i).getToken() == t) {
                pot.get(i).setToken(null);
                updateLastSpace();
                return true;
            }
        }
        return false;
    }

    public int indexOf(Token t) {
        for (int i = 0; i < pot.size(); i++) {
            if (pot.get(i).getToken() == t) {
                return i;
            }
        }
        return -1;
    }

    public int whiteTotal() {
        int total = 0;
        for (int i = 0; i < pot.size(); i++) {
            if (pot.get(i).getToken() instanceof WhiteCherryBomb) {
                total += pot.get(i).getToken().getNumSpaces();
            }
        }
        return total;
    }

    public int getTotalSpaces() {
        return TOTAL_NUMBER_OF_SPACES;
    }

    public boolean checkExploded(int max) {
        return whiteTotal() > max;
    }

    public ArrayList<Token> getPlacedTokens() {
        ArrayList<Token> ans = new ArrayList<>();
        for (CauldronTile tile : pot) {
            if (tile.getToken() != null) {
                ans.add(tile.getToken());
            }
        }
        return ans;
    }
}