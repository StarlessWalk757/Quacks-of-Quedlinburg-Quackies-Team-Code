import java.awt.*;
import javax.imageio.ImageIO;
public class CauldronView {
private static int[][] SPOTS = {
       {50, 50}, {53, 52}, {57, 55}, {60, 50}, {58, 45},
       {53, 43}, {48, 45}, {45, 50}, {47, 56}, {52, 60},
       {58, 60}, {63, 56}, {65, 48}, {62, 40}, {55, 38},
       {48, 38}, {42, 43}, {40, 50}, {42, 58}, {48, 64},
       {55, 66}, {62, 64}, {67, 57}, {69, 48}, {66, 38},
       {58, 33}, {50, 33}, {42, 37}, {37, 45}, {36, 54},
       {40, 62}, {46, 68}, {54, 70}, {62, 68}, {68, 60}
   };
   private Player player;
   private String boardImage;
   private int x, y, width, height;
   private Image cauldronImg;
   public CauldronView(Player player, String boardImage) {
       this.player = player;
       this.boardImage = boardImage;
       try {
           this.cauldronImg = ImageIO.read(getClass().getResource(boardImage));
       } catch (Exception e) {
           this.cauldronImg = null;
       }
   }
   public void setBounds(int x, int y, int w, int h) {
       this.x = x;
       this.y = y;
       this.width = w;
       this.height = h;
   }
   public void draw(Graphics g) {
       if (cauldronImg != null) {
           g.drawImage(cauldronImg, x, y, width, height, null);
           g.setColor(Color.purple);
           g.drawRect(x, y, width, height);
       } else {
           g.setColor(Color.LIGHT_GRAY);
           g.fillRect(x, y, width, height);
           g.setColor(Color.BLACK);
           g.drawRect(x, y, width, height);
       }


       if (player != null && player.getCauldron() != null) {
           for (int i = 0; i < player.getCauldron().size(); i++) {
               if (i < SPOTS.length) {
                   int centerX = x + (width * SPOTS[i][0]) / 100;
                   int centerY = y + (height * SPOTS[i][1]) / 100;
                   int chipSize = width / 15;
                  
                   g.setColor(player.getCauldron().get(i).getColor());
                   g.fillOval(centerX - chipSize / 2, centerY - chipSize / 2, chipSize, chipSize);
                   g.setColor(Color.BLACK);
                   g.drawOval(centerX - chipSize / 2, centerY - chipSize / 2, chipSize, chipSize);
                  
                   g.setFont(new Font("SansSerif", Font.BOLD, chipSize / 2));
                   String val = String.valueOf(player.getCauldron().get(i).getValue());
                   g.drawString(val, centerX - chipSize / 4, centerY + chipSize / 4);
               }
           }
       }
       drawStatus(g);
   }
   private void drawStatus(Graphics g) {
       g.setColor(Color.BLACK);
       g.setFont(new Font("Serif", Font.BOLD, width / 25));
       String name;
       int rubies;
       String status;
       if (player != null) {
           name = player.getPlayerName();
           rubies = player.getRubies();
           if (player.hasExploded()) {
               status = "Exploded";
	             g.setColor(Color.orange);
               g.drawRect(x, y, width, height);
           } else if (player.isStopped()) {
               status = "Stopped";
               g.setColor(Color.purple);
               g.drawRect(x, y, width, height);
           } else {
               status = "Brewing";
               g.setColor(Color.purple);
               g.drawRect(x, y, width, height);
           }
       } else {
           name = "Player";
           rubies = 0;
           status = "Brewing";
       }
       String statusText = name + " | Rubies: " + rubies + " | Status: " + status;
      
       FontMetrics fm = g.getFontMetrics();
       int textWidth = fm.stringWidth(statusText);
       int textX = x + (width - textWidth) / 2;
       int textY = y + height + fm.getHeight();
       g.drawString(statusText, textX, textY);
   }
}

