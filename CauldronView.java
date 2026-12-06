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

    private Player player;
    private String boardImage;
    private int x, y, width, height;
    private Image cauldronImg;

    public CauldronView(Player player, String boardImage) {
        this.player = player;
        this.boardImage = boardImage;
        String name = boardImage;
        if (name.lastIndexOf('/') >= 0) {
            name = name.substring(name.lastIndexOf('/') + 1);
        }
        this.cauldronImg = QuacksPanel.loadImage(name, true);
        if (name.contains("blue")) {
            SPOTS = BLUE_SPOTS;
            FLASK_SPOT = new int[] { 870, 869 };
        } else if (name.contains("green")) {
            SPOTS = GREEN_SPOTS;
            FLASK_SPOT = new int[] { 864, 867 };
        } else if (name.contains("red")) {
            SPOTS = RED_SPOTS;
            FLASK_SPOT = new int[] { 866, 876 };
        } else {
            SPOTS = YELLOW_SPOTS;
            FLASK_SPOT = new int[] { 860, 888 };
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

        drawStatus(g);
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
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
        g.fillRoundRect(x - 5, y - 5, width + 10, height + 51, 20, 20);
    }

    private void drawStatus(Graphics g) {
        String name = "Player";
        int rubies = 0;
        String status = "Brewing";
        Color box = statusColor(player);

        if (player != null) {
            name = player.getPlayerName();
            rubies = player.getNumRubies();
            if (player.hasExploded()) {
                status = "Exploded";
            } else if (player.isStopped()) {
                status = "Stopped";
            }
        }

        int boxY = y + height + 3;
        int boxHeight = 40;
        g.setColor(box);
        g.fillRoundRect(x, boxY, width, boxHeight, 14, 14);

        Graphics2D g2 = (Graphics2D) g;
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(5));
        g.drawRoundRect(x - 5, y - 5, width + 10, height + 51, 20, 20);
        g2.setStroke(old);

        String statusText = name + "  |  " + status + "  |  Rubies: " + rubies;
        g.setColor(statusTextColor(player));
        g.setFont(new Font("Serif", Font.BOLD, Math.max(12, width / 25)));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(statusText, x + (width - fm.stringWidth(statusText)) / 2, boxY + fm.getAscent() + 2);
    }
}