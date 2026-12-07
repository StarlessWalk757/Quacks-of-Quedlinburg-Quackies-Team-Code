import java.awt.*;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class CauldronView {
    private static final int[][] YELLOW_SPOTS = {
            { 521, 376 }, { 592, 404 }, { 647, 351 }, { 616, 289 }, { 538, 270 }, { 462, 301 }, { 415, 366 },
            { 427, 438 }, { 486, 503 },
            { 559, 509 }, { 640, 497 }, { 699, 450 }, { 735, 376 }, { 725, 283 }, { 682, 220 }, { 607, 202 },
            { 528, 196 }, { 450, 211 },
            { 382, 252 }, { 334, 320 }, { 320, 388 }, { 332, 469 }, { 379, 547 }, { 441, 590 }, { 521, 606 },
            { 607, 606 }, { 687, 575 },
            { 754, 516 }, { 789, 444 }, { 806, 373 }, { 794, 289 }, { 770, 211 }, { 723, 155 }, { 654, 118 },
            { 576, 109 }, { 498, 118 },
            { 427, 140 }, { 355, 174 }, { 299, 220 }, { 251, 295 }, { 232, 366 }, { 232, 450 }, { 256, 531 },
            { 299, 609 }, { 355, 655 },
            { 429, 693 }, { 512, 708 }, { 595, 702 }, { 682, 677 }, { 765, 624 }, { 825, 562 }, { 867, 491 },
            { 891, 407 }, { 889, 258 }
    };
    private static final int[][] BLUE_SPOTS = {
            { 526, 359 }, { 597, 387 }, { 651, 333 }, { 620, 271 }, { 541, 252 }, { 465, 284 }, { 419, 351 },
            { 431, 423 }, { 491, 488 },
            { 565, 494 }, { 646, 481 }, { 705, 434 }, { 740, 358 }, { 729, 264 }, { 686, 201 }, { 610, 183 },
            { 531, 177 }, { 453, 193 },
            { 384, 234 }, { 337, 304 }, { 324, 373 }, { 337, 455 }, { 385, 533 }, { 447, 576 }, { 528, 591 },
            { 613, 591 }, { 694, 559 },
            { 760, 499 }, { 795, 427 }, { 811, 355 }, { 799, 270 }, { 774, 191 }, { 726, 135 }, { 657, 97 },
            { 578, 88 }, { 499, 98 },
            { 428, 121 }, { 357, 156 }, { 300, 203 }, { 254, 279 }, { 235, 352 }, { 237, 436 }, { 261, 518 },
            { 305, 595 }, { 363, 642 },
            { 437, 679 }, { 520, 694 }, { 603, 687 }, { 690, 662 }, { 773, 608 }, { 831, 546 }, { 874, 473 },
            { 897, 389 }, { 894, 238 }
    };
    private static final int[][] GREEN_SPOTS = {
            { 472, 366 }, { 545, 392 }, { 593, 336 }, { 556, 274 }, { 476, 258 }, { 405, 293 }, { 366, 360 },
            { 386, 432 }, { 452, 496 },
            { 525, 499 }, { 602, 484 }, { 656, 435 }, { 682, 358 }, { 663, 264 }, { 614, 203 }, { 537, 187 },
            { 459, 183 }, { 383, 202 },
            { 320, 245 }, { 282, 316 }, { 276, 386 }, { 297, 467 }, { 352, 543 }, { 417, 585 }, { 498, 598 },
            { 582, 595 }, { 658, 560 },
            { 717, 499 }, { 744, 425 }, { 752, 352 }, { 731, 268 }, { 699, 190 }, { 646, 135 }, { 574, 99 },
            { 496, 93 }, { 419, 105 },
            { 352, 130 }, { 286, 168 }, { 235, 217 }, { 197, 294 }, { 187, 367 }, { 197, 452 }, { 229, 532 },
            { 280, 608 }, { 341, 653 },
            { 417, 688 }, { 500, 701 }, { 581, 692 }, { 664, 664 }, { 740, 608 }, { 792, 543 }, { 826, 470 },
            { 841, 384 }, { 822, 233 }
    };
    private static final int[][] RED_SPOTS = {
            { 462, 370 }, { 535, 396 }, { 583, 341 }, { 545, 280 }, { 466, 263 }, { 395, 297 }, { 357, 364 },
            { 377, 436 }, { 443, 500 },
            { 516, 504 }, { 593, 489 }, { 646, 440 }, { 672, 364 }, { 651, 270 }, { 602, 209 }, { 525, 192 },
            { 448, 188 }, { 373, 207 },
            { 311, 249 }, { 272, 320 }, { 267, 389 }, { 288, 470 }, { 344, 547 }, { 409, 589 }, { 490, 602 },
            { 574, 600 }, { 649, 566 },
            { 707, 504 }, { 733, 431 }, { 741, 359 }, { 719, 274 }, { 687, 197 }, { 633, 142 }, { 561, 106 },
            { 484, 99 }, { 408, 111 },
            { 341, 135 }, { 276, 172 }, { 226, 221 }, { 188, 297 }, { 178, 369 }, { 189, 454 }, { 221, 534 },
            { 272, 611 }, { 334, 657 },
            { 410, 692 }, { 493, 706 }, { 574, 697 }, { 657, 669 }, { 732, 614 }, { 783, 549 }, { 816, 476 },
            { 829, 391 }, { 809, 240 }
    };
    private int[][] SPOTS;
    private int[] FLASK_SPOT;
    private int[] BOWL_SPOT;
    private String colorName;

    private Player player;
    private String boardImage;
    private int x, y, width, height;
    private Image cauldronImg;
    private boolean myTurn;

    public CauldronView(Player player, String boardImage) {
        this.player = player;
        this.boardImage = boardImage;
        String name = boardImage;
        if (name.lastIndexOf('/') >= 0) {
            name = name.substring(name.lastIndexOf('/') + 1);
        }
        this.cauldronImg = QuacksPanel.loadImage(name, true);
        if (name.contains("blue")) {
            colorName = "blue";
            SPOTS = BLUE_SPOTS;
            FLASK_SPOT = new int[] { 870, 869 };
            BOWL_SPOT = new int[] { 704, 883 };
        } else if (name.contains("green")) {
            colorName = "green";
            SPOTS = GREEN_SPOTS;
            FLASK_SPOT = new int[] { 864, 867 };
            BOWL_SPOT = new int[] { 704, 884 };
        } else if (name.contains("red")) {
            colorName = "red";
            SPOTS = RED_SPOTS;
            FLASK_SPOT = new int[] { 866, 876 };
            BOWL_SPOT = new int[] { 696, 898 };
        } else {
            colorName = "yellow";
            SPOTS = YELLOW_SPOTS;
            FLASK_SPOT = new int[] { 860, 888 };
            BOWL_SPOT = new int[] { 695, 899 };
        }
    }

    public void setBounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
    }

    public double getAspect() {
        if (cauldronImg != null) {
            return (double) cauldronImg.getHeight(null) / cauldronImg.getWidth(null);
        }
        return 0.72;
    }

    public Point spaceCenter(int i) {
        if (i < 0) {
            i = 0;
        }
        if (i >= SPOTS.length) {
            i = SPOTS.length - 1;
        }
        return new Point(x + (width * SPOTS[i][0]) / 1000, y + (height * SPOTS[i][1]) / 1000);
    }

    public Point flaskCenter() {
        return new Point(x + (width * FLASK_SPOT[0]) / 1000, y + (height * FLASK_SPOT[1]) / 1000);
    }

    public int plateHeight() {
        return height * 174 / 1000;
    }

    public int boxHeight() {
        return width * 40 / 330;
    }

    public Rectangle getFrameBounds() {
        return new Rectangle(x - 5, y - 5, width + 10, height + boxHeight() + 11);
    }

    public Player getPlayer() {
        return player;
    }

    public String getColorName() {
        return colorName;
    }

    public void setMyTurn(boolean myTurn) {
        this.myTurn = myTurn;
    }

    public Color turnColor() {
        if (colorName.equals("blue")) {
            return new Color(70, 150, 255);
        } else if (colorName.equals("green")) {
            return new Color(60, 220, 110);
        } else if (colorName.equals("red")) {
            return new Color(255, 75, 60);
        }
        return new Color(255, 205, 40);
    }

    public static double pulse() {
        return (Math.sin(System.currentTimeMillis() / 220.0) + 1) / 2;
    }

    public void drawTurnArrow(Graphics g) {
        if (!myTurn) {
            return;
        }
        Rectangle f = getFrameBounds();
        double size = Math.min(1.0, width / 310.0);
        int bob = (int) (3 * size * pulse());
        int cx = f.x + f.width / 2;
        int tip = f.y + (int) (6 * size) + bob;
        int headH = (int) (15 * size);
        int headW = (int) (20 * size);
        int shaftW = (int) (7 * size);
        int top = f.y - (int) (22 * size) + bob;
        Polygon arrow = new Polygon(
                new int[] { cx - shaftW, cx + shaftW, cx + shaftW, cx + headW, cx, cx - headW, cx - shaftW },
                new int[] { top, top, tip - headH, tip - headH, tip, tip - headH, tip - headH }, 7);
        Graphics2D g2 = (Graphics2D) g;
        Stroke old = g2.getStroke();
        g.setColor(turnColor());
        g.fillPolygon(arrow);
        g2.setStroke(new BasicStroke(Math.max(1.5f, (float) (2.5 * size)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(40, 25, 15));
        g.drawPolygon(arrow);
        g2.setStroke(old);
    }

    public void drawPreview(Graphics g, String line1, String line2, Color box, Color text) {
        Color back = new Color(box.getRed(), box.getGreen(), box.getBlue(), 55);
        Rectangle f = getFrameBounds();
        g.setColor(back);
        g.fillRoundRect(f.x, f.y, f.width, f.height, 20, 20);
        if (cauldronImg != null) {
            g.drawImage(cauldronImg, x, y, width, height, null);
        }
        drawStatusBox(g, line1, line2, box, text);
    }

    public void draw(Graphics g) {
        drawFrameBack(g);
        if (cauldronImg != null) {
            g.drawImage(cauldronImg, x, y, width, height, null);
        } else {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(x, y, width, height);
            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);
        }

        if (player != null && player.getCauldron() != null) {
            Cauldron cauldron = player.getCauldron();
            if (cauldron != null && cauldron.pot != null) {
                for (int i = 0; i < cauldron.pot.size(); i++) {
                    if (i < SPOTS.length) {
                        CauldronTile tile = cauldron.pot.get(i);
                        if (tile != null && tile.getToken() != null) {
                            Token token = tile.getToken();
                            Point center = spaceCenter(i);
                            int chipSize = width / 15;

                            Image tokenImg = loadTokenImage(token);
                            if (tokenImg != null) {
                                g.drawImage(tokenImg, center.x - chipSize / 2, center.y - chipSize / 2, chipSize,
                                        chipSize, null);
                            } else {
                                drawChip(g, token, center.x, center.y, chipSize);
                            }
                        }
                    }
                }
            }
        }

        drawPieces(g);
        drawStatus(g);
    }

    private void drawPieces(Graphics g) {
        if (player == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        Stroke old = g2.getStroke();

        Point plate = flaskCenter();
        String flaskName = player.isHasFlask() ? colorName + "_flask_full.png" : "flask_empty.png";
        Image flask = QuacksPanel.loadImage(flaskName, true);
        int fh = plateHeight() * 3 / 2;
        if (flask != null) {
            int fw = flask.getWidth(null) * fh / flask.getHeight(null);
            g.drawImage(flask, plate.x - fw / 2, plate.y - fh + plateHeight() / 3, fw, fh, null);
        } else {
            int fw = fh * 2 / 3;
            int fx = plate.x - fw / 2;
            int fy = plate.y - fh + plateHeight() / 3;
            g.setColor(new Color(220, 230, 240));
            g.drawRect(fx + fw / 2 - 4, fy, 8, fh / 4);
            g.drawOval(fx, fy + fh / 4, fw, fh * 3 / 4);
            if (player.isHasFlask()) {
                g.setColor(new Color(150, 220, 120));
                g.fillOval(fx + 3, fy + fh / 4 + 3, fw - 6, fh * 3 / 4 - 6);
            }
        }

        Point drop = spaceCenter(player.getDropletLocation());
        Image droplet = QuacksPanel.loadImage(colorName + "_droplet.png", false);
        if (droplet != null) {
            int size = Math.max(12, width * 20 / 330);
            g.drawImage(droplet, drop.x - size / 2, drop.y - size / 2, size, size, null);
        } else {
            int dot = Math.max(8, width / 40);
            g.setColor(new Color(40, 110, 220));
            g.fillOval(drop.x - dot / 2, drop.y - dot / 2, dot, dot);
            g.setColor(Color.WHITE);
            g.drawOval(drop.x - dot / 2, drop.y - dot / 2, dot, dot);
        }

        int last = player.getCauldron().lastChipIndex();
        int scoreIndex = Math.min((last < 0 ? player.getPotPosition() : last) + 1, SPOTS.length - 1);
        Point score = spaceCenter(scoreIndex);
        int ring = Math.max(14, width * 24 / 330);
        g2.setStroke(new BasicStroke(Math.max(3, width / 80)));
        g.setColor(new Color(60, 35, 10, 200));
        g.drawOval(score.x - ring / 2, score.y - ring / 2, ring, ring);
        g2.setStroke(new BasicStroke(Math.max(2, width / 130)));
        g.setColor(new Color(255, 205, 40));
        g.drawOval(score.x - ring / 2, score.y - ring / 2, ring, ring);
        g2.setStroke(old);

        Point rat;
        int ratSize;
        if (player.getRatTails() > 0) {
            rat = spaceCenter(Math.min(player.getDropletLocation() + player.getRatTails(), SPOTS.length - 1));
            ratSize = Math.max(14, width * 20 / 330);
        } else {
            rat = new Point(x + (width * BOWL_SPOT[0]) / 1000, y + (height * BOWL_SPOT[1]) / 1000);
            ratSize = Math.max(12, width * 24 / 330);
        }
        Image ratImg = QuacksPanel.loadImage("rat_" + colorName + ".png", false);
        if (ratImg != null) {
            g.drawImage(ratImg, rat.x - ratSize / 2, rat.y - ratSize / 2, ratSize, ratSize, null);
        } else {
            g.setColor(new Color(90, 60, 40));
            g2.setStroke(new BasicStroke(Math.max(1, width / 160)));
            g.drawOval(rat.x - ratSize / 2, rat.y - ratSize / 2, ratSize, ratSize);
        }

        if (player.hasExploded()) {
            int arm = width * 60 / 330;
            Point c = spaceCenter(0);
            g.setColor(new Color(200, 30, 30, 160));
            g2.setStroke(new BasicStroke(Math.max(8, width / 40)));
            g.drawLine(c.x - arm, c.y - arm, c.x + arm, c.y + arm);
            g.drawLine(c.x - arm, c.y + arm, c.x + arm, c.y - arm);
        }
        g2.setStroke(old);
    }

    private Image loadTokenImage(Token token) {
        return tokenImage(token);
    }

    public static Image tokenImage(Token token) {
        if (token == null) {
            return null;
        }
        String name = Game.chipName(token).replace(" ", "_");
        Image img = QuacksPanel.loadImage(name + ".png", true);
        if (img == null) {
            img = QuacksPanel.loadImage(name.substring(0, name.indexOf('_')) + ".png", true);
        }
        return img;
    }

    public static void drawToken(Graphics g, Token t, int cx, int cy, int size) {
        Image img = tokenImage(t);
        if (img != null) {
            g.drawImage(img, cx - size / 2, cy - size / 2, size, size, null);
        } else {
            drawChip(g, t, cx, cy, size);
        }
    }

    public static void drawChip(Graphics g, Token t, int cx, int cy, int size) {
        g.setColor(chipColor(t));
        g.fillOval(cx - size / 2, cy - size / 2, size, size);
        g.setColor(Color.BLACK);
        g.drawOval(cx - size / 2, cy - size / 2, size, size);
        boolean dark = t instanceof BlackMoth || t instanceof PurpleGhost || t instanceof BlueSkulls
                || t instanceof RedToadstool;
        g.setColor(dark ? Color.WHITE : Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, size / 2)));
        FontMetrics fm = g.getFontMetrics();
        String text = "" + t.getNumSpaces();
        g.drawString(text, cx - fm.stringWidth(text) / 2, cy + fm.getAscent() / 2 - 1);
    }

    public static Color chipColor(Token t) {
        if (t instanceof WhiteCherryBomb) {
            return Color.WHITE;
        } else if (t instanceof OrangePumpkin) {
            return new Color(240, 140, 30);
        } else if (t instanceof RedToadstool) {
            return new Color(200, 40, 40);
        } else if (t instanceof BlueSkulls) {
            return new Color(40, 90, 200);
        } else if (t instanceof YellowMandrake) {
            return new Color(240, 210, 40);
        } else if (t instanceof GreenSpider) {
            return new Color(60, 170, 60);
        } else if (t instanceof PurpleGhost) {
            return new Color(130, 60, 170);
        } else if (t instanceof BlackMoth) {
            return Color.BLACK;
        }
        return Color.LIGHT_GRAY;
    }

    public static Color statusColor(Player p) {
        if (p != null && p.hasExploded()) {
            return new Color(214, 104, 36);
        } else if (p != null && p.isStopped()) {
            return new Color(226, 182, 58);
        }
        return new Color(46, 139, 87);
    }

    public static Color statusTextColor(Player p) {
        if (p != null && !p.hasExploded() && p.isStopped()) {
            return new Color(60, 40, 20);
        }
        return Color.WHITE;
    }

    private void drawFrameBack(Graphics g) {
        Color c = statusColor(player);
        Rectangle f = getFrameBounds();
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
        g.fillRoundRect(f.x, f.y, f.width, f.height, 20, 20);
    }

    private void drawStatus(Graphics g) {
        String name = "Player";
        int rubies = 0;
        String status = "Brewing";

        if (player != null) {
            name = player.getPlayerName();
            rubies = player.getNumRubies();
            if (player.hasExploded()) {
                status = "Exploded";
            } else if (player.isStopped()) {
                status = "Stopped";
            }
        }

        String stats = null;
        if (player != null) {
            stats = "Score: " + player.getNumVictoryPts() + "  |  White: " + player.getWhiteChipTotal()
                    + " (max " + player.getMaxCherryBombNum() + ")  |  Bag: " + player.getBag().size();
        }
        Color box = statusColor(player);
        Color text = statusTextColor(player);
        drawStatusBox(g, name + "  |  " + status + "  |  Rubies: " + rubies, stats, box, text);
    }

    private void drawStatusBox(Graphics g, String line1, String line2, Color box, Color text) {
        int boxY = y + height + 3;
        int boxH = boxHeight();
        g.setColor(box);
        g.fillRoundRect(x, boxY, width, boxH, 14, 14);

        Graphics2D g2 = (Graphics2D) g;
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(Math.max(5, width / 66)));
        Rectangle f = getFrameBounds();
        g.drawRoundRect(f.x, f.y, f.width, f.height, 20, 20);
        g2.setStroke(old);

        g.setColor(text);
        g.setFont(new Font("Serif", Font.BOLD, Math.max(7, width / 25)));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(line1, x + (width - fm.stringWidth(line1)) / 2, boxY + boxH * 18 / 40);

        if (line2 != null) {
            g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(6, width * 13 / 330)));
            fm = g.getFontMetrics();
            g.drawString(line2, x + (width - fm.stringWidth(line2)) / 2, boxY + boxH * 34 / 40 - 3);
        }
    }
}
