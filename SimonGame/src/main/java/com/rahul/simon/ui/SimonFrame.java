package com.rahul.simon.ui;

import com.rahul.simon.engine.ColorPad;
import com.rahul.simon.engine.SimonEngine;
import com.rahul.simon.storage.ScoreBoard;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class SimonFrame extends JFrame {

    private final SimonEngine engine = new SimonEngine(new Random());
    private final ScoreBoard scoreBoard = new ScoreBoard(Paths.get("data", "scores.txt"));

    private String playerName = null;

    private final JLabel status = new JLabel("Press Start");
    private final JButton startBtn = new JButton("Start");
    private final JButton viewScoresBtn = new JButton("View Scores");

    private final Map<ColorPad, JButton> buttons = new EnumMap<>(ColorPad.class);

    public SimonFrame() {
        super("Simon Game");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setFont(status.getFont().deriveFont(Font.BOLD, 18f));
        top.add(status, BorderLayout.CENTER);

        JPanel topButtons = new JPanel();
        topButtons.add(startBtn);
        topButtons.add(viewScoresBtn);
        top.add(topButtons, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        add(grid, BorderLayout.CENTER);

        JButton green = makePadButton("GREEN");
        JButton red = makePadButton("RED");
        JButton yellow = makePadButton("YELLOW");
        JButton blue = makePadButton("BLUE");

        buttons.put(ColorPad.GREEN, green);
        buttons.put(ColorPad.RED, red);
        buttons.put(ColorPad.YELLOW, yellow);
        buttons.put(ColorPad.BLUE, blue);

        grid.add(green);
        grid.add(red);
        grid.add(yellow);
        grid.add(blue);

        setPadsEnabled(false);

        startBtn.addActionListener(e -> startGame());
        viewScoresBtn.addActionListener(e -> showScoreBoard());

        green.addActionListener(e -> onPadPressed(ColorPad.GREEN));
        red.addActionListener(e -> onPadPressed(ColorPad.RED));
        yellow.addActionListener(e -> onPadPressed(ColorPad.YELLOW));
        blue.addActionListener(e -> onPadPressed(ColorPad.BLUE));
    }

    private JButton makePadButton(String text) {
        JButton b = new JButton(text);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 18f));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);

        switch (text) {
            case "GREEN" -> b.setBackground(new Color(0, 153, 0));
            case "RED" -> b.setBackground(new Color(204, 0, 0));
            case "YELLOW" -> b.setBackground(new Color(204, 204, 0));
            case "BLUE" -> b.setBackground(new Color(0, 0, 204));
        }

        b.setForeground(Color.WHITE);
        return b;
    }

    private void setPadsEnabled(boolean enabled) {
        for (JButton b : buttons.values()) b.setEnabled(enabled);
    }

    // ✅ Ask name FIRST, then start
    private void startGame() {
        String name = JOptionPane.showInputDialog(
                this,
                "Enter your name to start:",
                "Player Name",
                JOptionPane.PLAIN_MESSAGE
        );

        if (name == null) {
            // user pressed cancel -> do nothing
            return;
        }

        name = name.trim();
        if (name.isEmpty()) name = "Anonymous";
        playerName = name;

        engine.startNewGame();
        status.setText("Player: " + playerName + " | Score: 0 | Watch the pattern...");
        setPadsEnabled(false);
        playPattern();
    }

    private void flash(ColorPad pad, int onMs, Runnable after) {
        JButton b = buttons.get(pad);
        Color original = b.getBackground();
        b.setBackground(Color.WHITE);

        Timer t = new Timer(onMs, e -> {
            b.setBackground(original);
            ((Timer) e.getSource()).stop();
            after.run();
        });
        t.setRepeats(false);
        t.start();
    }

    private void playPattern() {
        java.util.List<ColorPad> pattern = engine.getPattern();

        final int[] i = {0};
        Timer timer = new Timer(450, null);
        timer.addActionListener(e -> {
            if (i[0] >= pattern.size()) {
                timer.stop();
                status.setText("Player: " + playerName + " | Score: " + engine.getScore() + " | Your turn!");
                setPadsEnabled(true);
                return;
            }
            flash(pattern.get(i[0]++), 250, () -> {});
        });
        timer.start();
    }

    private void onPadPressed(ColorPad pad) {
        boolean ok = engine.acceptInput(pad);

        if (!ok) {
            setPadsEnabled(false);

            int finalScore = engine.getScore();
            if (playerName == null || playerName.isBlank()) playerName = "Anonymous";

            // ✅ Save name + score
            scoreBoard.addScore(playerName, finalScore);

            status.setText("Game Over! " + playerName + " Score: " + finalScore);

            // ✅ Show scoreboard immediately after game ends
            showScoreBoard();
            return;
        }

        status.setText("Player: " + playerName + " | Score: " + engine.getScore());

        if (engine.roundCompleted()) {
            engine.addNextColor();
            status.setText("Player: " + playerName + " | Score: " + engine.getScore() + " | Watch next...");
            setPadsEnabled(false);
            playPattern();
        }
    }

    private void showScoreBoard() {
        List<String> scores = scoreBoard.loadScores();
        if (scores.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No scores yet.");
            return;
        }

        StringBuilder msg = new StringBuilder("Scoreboard (last 10 entries):\n\n");
        for (String s : scores) msg.append(s).append("\n");

        JOptionPane.showMessageDialog(
                this,
                msg.toString(),
                "Scoreboard",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
