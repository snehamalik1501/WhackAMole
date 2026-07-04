import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.*;


public class WhackAMole extends JFrame {

    private final int ROWS = 3, COLS = 6;
    private final JButton[] holes = new JButton[ROWS * COLS];
    private final List<HoleOccupant> occupants = new ArrayList<>(Collections.nCopies(ROWS * COLS, null));

    private final JLabel scoreLabel = new JLabel("Score: 0");
    private final JLabel timeLabel = new JLabel("Time: 30");
    private final JLabel highLabel = new JLabel("High Score: 0");

    private final JButton startBtn = new JButton("Start");
    private final JButton exitBtn = new JButton("Exit");

    private int score = 0;
    private int timeLeft = 30;

    private GameEngine engine;
    private Thread engineThread;

    private final HighScoreManager scoreMgr = new HighScoreManager();
    private List<Integer> highs = new ArrayList<>();

    static final ImageIcon HOLE_ICON = ImageLoader.load("hole_small.png");

    public WhackAMole() {

        super("Whack-a-Mole Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout());
        top.add(scoreLabel);
        top.add(highLabel);
        top.add(timeLabel);
        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(ROWS, COLS, 8, 8));

        for (int i = 0; i < holes.length; i++) {
            final int idx = i;
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(100, 100));
            b.setBackground(Color.WHITE);
            b.setIcon(HOLE_ICON);
            b.addActionListener(e -> whack(idx));

            holes[i] = b;
            grid.add(b);
        }
        add(grid, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.add(startBtn);
        bottom.add(exitBtn);
        add(bottom, BorderLayout.SOUTH);

        startBtn.addActionListener(e -> startGame());
        exitBtn.addActionListener(e -> exitGame());

        loadHighScores();
        updateHighLabel();

        setVisible(true);
    }

    public synchronized int getTimeLeft() { return timeLeft; }
    public synchronized void decrementTime() { if (timeLeft > 0) timeLeft--; }
    public int getHoleCount() { return holes.length; }

    public synchronized boolean isHoleEmpty(int idx) {
        HoleOccupant h = occupants.get(idx);
        return h == null || !h.isVisible();
    }

    public synchronized void spawnOccupant(int idx, HoleOccupant occ) {
        if (!isHoleEmpty(idx)) throw new InvalidGameStateException("Hole not empty");
        occ.onSpawn();
        occupants.set(idx, occ);
    }

    public synchronized void tickOccupants() {
        for (int i = 0; i < occupants.size(); i++) {
            HoleOccupant h = occupants.get(i);
            if (h != null && h.isVisible()) {
                h.tick();
                if (!h.isVisible()) occupants.set(i, null);
            }
        }
    }

    public void refreshUI() {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < holes.length; i++) {
                HoleOccupant h = occupants.get(i);

                if (h != null && h.isVisible()) {
                    holes[i].setIcon(h.getIcon());
                } else {
                    holes[i].setIcon(HOLE_ICON);
                }
            }
            scoreLabel.setText("Score: " + score);
            timeLabel.setText("Time: " + timeLeft);
        });
    }

    public synchronized void whackAction(int idx) {
        HoleOccupant h = occupants.get(idx);
        if (h == null || !h.isVisible()) return;

        score += h.whack();
        occupants.set(idx, null);
    }

    private void whack(int idx) {
        whackAction(idx);
        refreshUI();
    }

    private void startGame() {
        synchronized (this) {
            score = 0;
            timeLeft = 30;

            for (int i = 0; i < occupants.size(); i++) occupants.set(i, null);
        }

        refreshUI();

        engine = new GameEngine(this);
        engineThread = new Thread(engine);
        engineThread.start();

        startBtn.setEnabled(false);
    }

    private void exitGame() {
        if (engineThread != null) engineThread.interrupt();
        dispose();
    }

    public void endGame() {
        SwingUtilities.invokeLater(() -> {

            highs.add(score);
            Collections.sort(highs, Collections.reverseOrder());
            if (highs.size() > 10) highs = highs.subList(0, 10);

            saveHighScores();
            updateHighLabel();

            startBtn.setEnabled(true);
            refreshUI();
        });
    }

    private void saveHighScores() {
        scoreMgr.save(highs);
    }

    private void loadHighScores() {
        highs = scoreMgr.load();
    }

    private void updateHighLabel() {
        if (highs.isEmpty()) highLabel.setText("High Score: 0");
        else highLabel.setText("High Score: " + highs.get(0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WhackAMole::new);
    }
}
