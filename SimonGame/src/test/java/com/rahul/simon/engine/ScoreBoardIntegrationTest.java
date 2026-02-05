package com.rahul.simon.storage;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScoreBoardIntegrationTest {

    @Test
    void saveAndLoadScores_persistsToFile() throws Exception {
        Path tempDir = Files.createTempDirectory("simon-integration");
        Path file = tempDir.resolve("scores.txt");

        ScoreBoard board = new ScoreBoard(file);

        board.addScore("Rahul", 3);
        board.addScore("Priya", 5);

        List<String> loaded = board.loadScores();

        assertTrue(Files.exists(file), "scores.txt should be created");
        assertTrue(loaded.contains("Rahul - 3"));
        assertTrue(loaded.contains("Priya - 5"));
    }

    @Test
    void gameOverFlow_savesPlayersNameAndScore() throws Exception {
        Path tempDir = Files.createTempDirectory("simon-integration2");
        Path file = tempDir.resolve("scores.txt");

        ScoreBoard board = new ScoreBoard(file);

        // Simulate what UI does at game over:
        String name = "Aman";
        int finalScore = 2;
        board.addScore(name, finalScore);

        List<String> loaded = board.loadScores();
        assertEquals(1, loaded.size());
        assertEquals("Aman - 2", loaded.get(0));
    }
}
