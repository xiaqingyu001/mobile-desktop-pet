package com.example.phonepet.intelligence.emotion;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class EmotionEngineTest {
    private final EmotionEngine engine = new EmotionEngine();

    @Test
    public void neutralStateHasDocumentedBaseline() {
        EmotionState state = EmotionState.neutral();

        assertEquals(50, state.getJoy());
        assertEquals(65, state.getCalm());
        assertEquals(0, state.getFrustration());
        assertEquals(65, state.getEnergy());
    }

    @Test
    public void praiseIncreasesJoyAndReducesFrustration() {
        EmotionState before = new EmotionState(50, 60, 20, 60);
        EmotionState after = engine.apply(
                before, new EmotionEvent(EmotionEvent.Type.USER_PRAISE, 50));

        assertTrue(after.getJoy() > before.getJoy());
        assertTrue(after.getFrustration() < before.getFrustration());
    }

    @Test
    public void interruptionCreatesOnlyBoundedTemporaryResponse() {
        EmotionState before = EmotionState.neutral();
        EmotionState after = engine.apply(
                before, new EmotionEvent(EmotionEvent.Type.USER_INTERRUPTED, 50));

        assertTrue(after.getFrustration() > before.getFrustration());
        assertTrue(after.getFrustration() <= 100);
        assertTrue(after.getCalm() <= before.getCalm());
    }

    @Test
    public void allDimensionsStayWithinBounds() {
        EmotionState state = new EmotionState(100, 0, 100, 0);
        state = engine.apply(state,
                new EmotionEvent(EmotionEvent.Type.USER_PRAISE, 100));
        state = engine.apply(state,
                new EmotionEvent(EmotionEvent.Type.TASK_FAILED, 100));

        assertBetweenZeroAndHundred(state.getJoy());
        assertBetweenZeroAndHundred(state.getCalm());
        assertBetweenZeroAndHundred(state.getFrustration());
        assertBetweenZeroAndHundred(state.getEnergy());
    }

    @Test
    public void decayMovesValuesTowardNeutralBaseline() {
        EmotionState before = new EmotionState(80, 30, 40, 20);
        EmotionState after = engine.decay(before);

        assertEquals(79, after.getJoy());
        assertEquals(31, after.getCalm());
        assertEquals(39, after.getFrustration());
        assertEquals(21, after.getEnergy());
    }

    @Test
    public void nullInputsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.apply(null,
                        new EmotionEvent(EmotionEvent.Type.PET_INTERACTION, 10)));
        assertThrows(IllegalArgumentException.class,
                () -> engine.decay(null));
    }

    private void assertBetweenZeroAndHundred(int value) {
        assertTrue(value >= 0 && value <= 100);
    }
}
