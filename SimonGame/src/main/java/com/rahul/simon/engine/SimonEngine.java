package com.rahul.simon.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimonEngine {

    private final Random random;
    private final List<ColorPad> pattern = new ArrayList<>();
    private int inputIndex = 0;
    private int score = 0;
    private boolean gameOver = false;

    public SimonEngine(Random random) {
        this.random = random;
    }

    public void startNewGame() {
        pattern.clear();
        inputIndex = 0;
        score = 0;
        gameOver = false;

        addNextColor(); // first color
    }

    // UI will call this after a round is completed
    public void addNextColor() {
        ColorPad next = ColorPad.values()[random.nextInt(ColorPad.values().length)];
        pattern.add(next);
    }

    public List<ColorPad> getPattern() {
        return List.copyOf(pattern);
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    // Returns true if pressed correct, false if wrong (game over)
    public boolean acceptInput(ColorPad pressed) {
        if (gameOver) return false;

        if (pressed != pattern.get(inputIndex)) {
            gameOver = true;
            return false;
        }

        inputIndex++;

        // finished the whole pattern
        if (inputIndex == pattern.size()) {
            score++;
            inputIndex = 0; // reset for next round
        }

        return true;
    }

    // TRUE only right after completing the whole sequence
    public boolean roundCompleted() {
        return !gameOver && inputIndex == 0;
    }
}
