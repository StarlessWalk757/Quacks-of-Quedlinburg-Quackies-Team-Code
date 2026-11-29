import java.util.*;
import java.util.Timer;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

public class QuacksPanel extends JPanel implements MouseListener {
    private int AI_MIN_DELAY = 1000;
    private int AI_MAX_DELAY = 3000;
    private int AI_TICK = 100;
    private int GAME_OVER, BUYING, BREWING;
    private int LOG_LINES = 4;
    private int[] SCORE_SPOTS;
    private QuacksFrame frame;
    private Game game;
    private int phase;
    private ArrayList<CauldronView> cauldrons;
    private long[] nextAIMove;
    private Timer aiTimer;
    private Token lastDrawn;
    private Queue<String> log;
    private Rectangle flaskButton, stopButton, drawButton;
    private Rectangle booksButton, dropletButton, refillButton;
    private Rectangle doneButton, newGameButton;

    public QuacksPanel(QuacksFrame frame, Game game) {

    }

    public void paint(Graphics g) {

    }

    public void mouseClicked(MouseEvent e) {

    }

    public void mousePressed(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    public void actionPerformed(ActionEvent e) {

    }

    public void startRound() {

    }

    public Player user() {

    }

    public void brewTick() {

    }

    public void aiBrewStep(AIPlayer ai) {

    }

    public Token drawFor(Player p) {

    }

    public void useFlask() {

    }

    public boolean isFinished(Player p) {

    }

    public void checkBrewingDOne() {

    }

    public int randomDelay() {

    }

    public void finishBuying() {

    }

    public void addLog(String line) {

    }

    public void layoutCauldrons() {

    }

    public void drawScorignBoard(Graphics g) {

    }

    public void drawFortuneCard() {

    }

    public void drawMaterials() {

    }

    public void drawControls(Graphics g) {

    }

    public void drawButton(Graphics g, Rectangle r, String label) {

    }
}
