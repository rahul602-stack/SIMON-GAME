package com.rahul.simon.engine;

import org.junit.jupiter.api.Test;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SimonEngineTest {

    @Test
    void unit_startNewGame_initialState() {
        SimonEngine engine = new SimonEngine(new Random(1));
        engine.startNewGame();

        assertEquals(1, engine.getPattern().size());
        assertEquals(0, engine.getScore());
        assertFalse(engine.isGameOver());
    }

    @Test
    void unit_wrongInput_endsGame() {
        SimonEngine engine = new SimonEngine(new Random(1));
        engine.startNewGame();

        ColorPad expected = engine.getPattern().get(0);
        ColorPad wrong = (expected == ColorPad.GREEN)
                ? ColorPad.RED
                : ColorPad.GREEN;

        boolean result = engine.acceptInput(wrong);

        assertFalse(result);
        assertTrue(engine.isGameOver());
    }
}
