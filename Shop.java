import java.util.Map;
import java.util.HashMap;
import java.util.*;

public class Shop {
    private HashMap<String, Integer> prices;
    private int version;

    public Shop(int v) {
        version = v;
        prices = new HashMap<>();
        prices.put("OrangePumpkin 1", 3);
        prices.put("GreenSpider 1", 4);
        prices.put("GreenSpider 2", 8);
        prices.put("GreenSpider 4", 14);
        prices.put("PurpleGhost 1", 9);
        prices.put("RedToadstool 1", 6);
        prices.put("RedToadstool 2", 10);
        prices.put("RedToadstool 4", 16);
        prices.put("BlackMoth 1", 10);
        prices.put("BlueSkulls 1", 5);
        prices.put("BlueSkulls 2", 10);
        prices.put("BlueSkulls 4", 19);
        prices.put("YellowMandrake 1", 8);
        prices.put("YellowMandrake 2", 12);
        prices.put("YellowMandrake 4", 18);
    }

    public int getCost(Token t) {
        String key = t.getClass().getName() + " " + t.getNumSpaces();
        if (prices.containsKey(key)) {
            return prices.get(key);
        }
        return t.getCost();
    }

    public ArrayList<Token> getAvailable(int round) {
        ArrayList<Token> sale = new ArrayList<>();
        if (version == 1) {
            sale.add(new OrangePumpkin(1));
            sale.add(new BlueSkulls(1, 1));
            sale.add(new BlueSkulls(2, 1));
            sale.add(new BlueSkulls(4, 1));
            sale.add(new RedToadstool(1, 1));
            sale.add(new RedToadstool(2, 1));
            sale.add(new RedToadstool(4, 1));
            sale.add(new BlackMoth(1, 1));
            sale.add(new GreenSpider(1, 1));
            sale.add(new GreenSpider(2, 1));
            sale.add(new GreenSpider(4, 1));

            if (round >= 2) {
                sale.add(new YellowMandrake(1, 1));
                sale.add(new YellowMandrake(2, 1));
                sale.add(new YellowMandrake(4, 1));
            }
            if (round >= 3) {
                sale.add(new PurpleGhost(1, 1));
            }

        }
        return sale;
    }

    public boolean buy(Player p, Token t) {
        ArrayList<Token> boughtToken = p.getBoughtThisRound();
        boolean bought = false;

        for (int i = 0; i < boughtToken.size(); i++) {
            if (boughtToken.get(i) == t || boughtToken.get(i).getClass() == t.getClass())
                bought = true;
        }

        if (boughtToken.size() >= 2) {
            return false;
        } else if (p.getMoney() < getCost(t)) {
            return false;
        } else if (bought == true) {
            return false;
        }

        p.setMoney(p.getMoney() - getCost(t));
        boughtToken.add(t);
        p.getTokenList().add(t);
        return true;
    }
}