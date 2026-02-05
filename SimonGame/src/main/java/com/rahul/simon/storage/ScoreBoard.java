package com.rahul.simon.storage;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreBoard {

    private final Path file;

    public ScoreBoard(Path file) {
        this.file = file;
    }

    public List<String> loadScores() {
        if (!Files.exists(file)) return new ArrayList<>();

        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public List<String> addScore(String name, int score) {
        List<String> scores = loadScores();
        scores.add(name + " - " + score);

        // keep only last 10 entries (simple + acceptable)
        if (scores.size() > 10) {
            scores = scores.subList(scores.size() - 10, scores.size());
        }

        saveScores(scores);
        return scores;
    }

    private void saveScores(List<String> scores) {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, scores,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ignored) {
        }
    }
}
