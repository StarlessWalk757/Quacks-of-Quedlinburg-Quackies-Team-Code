import javax.swing.*;
import java.util.*;

public class QuacksFrame extends JFrame {
    private int WIDTH = 1280;
    private int HEIGHT = 720;
    private ArrayList<String> PLAYER_NAMES;
    private TitlePanel titlePanel;
    private SetUpPanel setupPanel;
    private QuacksPanel quacksPanel;
    private BooksPanel booksPanel;
    Game g;

    public QuacksFrame(String title) {
        super(title);
        PLAYER_NAMES = new ArrayList<>(Arrays.asList("You", "Robot 1", "Robot 2", "Robot 3"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        startGame(1);
        setVisible(true);
    }

    public void showTitle() {
        titlePanel = new TitlePanel(this);
    }

    public void showSetup() {
        setupPanel = new SetUpPanel(this);
    }

    public void showGame() {
        quacksPanel = new QuacksPanel(this, g);
    }

    public void showBooks(boolean buyMode) {
        booksPanel = new BooksPanel(this);
    }

    public void startGame(int version) {
        g = new Game(PLAYER_NAMES, 1);
        showTitle();
    }

    public void switchTo(JPanel p) {
        getContentPane().removeAll();
        add(p);
        revalidate();
        repaint();
    }
}