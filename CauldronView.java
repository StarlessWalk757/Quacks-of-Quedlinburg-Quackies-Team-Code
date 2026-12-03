import java.awt.*;
import java.util.*;
import javax.imageio.ImageIO;
public class CauldronView {
private static int[][] SPOTS = ;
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
           g.setColor(new Color(128, 0, 128));
           g.drawRect(x, y, width, height);
       } else {
           g.setColor(Color.LIGHT_GRAY);
           g.fillRect(x, y, width, height);
           g.setColor(Color.BLACK);
           g.drawRect(x, y, width, height);
       }

        

        ArrayList<Token> tokens = player.getCauldron().getPlacedTokens();
       if (player != null && player.getCauldron() != null) {
           for (int i = 0; i < tokens.size(); i++) {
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
           rubies = player.getNumRubies();
           if (player.hasExploded()) {
               status = "Exploded";
	             g.setColor(Color.orange);
               g.drawRect(x, y, width, height);
           } else if (player.isStopped()) {
               status = "Stopped";
               g.setColor(new Color(128, 0, 128));
               g.drawRect(x, y, width, height);
           } else {
               status = "Brewing";
               g.setColor(new Color(128, 0, 128));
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

