package com.example.phonepet.intelligence.emotion;

/**
 * Deterministic rules for expressive state transitions.
 * This class has no Android dependencies and does not perform device actions.
 */
public final class EmotionEngine {

    public EmotionState apply(EmotionState current, EmotionEvent event) {
        if (current == null || event == null) {
            throw new IllegalArgumentException("state and event are required");
        }

        int amount = Math.max(1, event.getIntensity() / 10);
        int joy = current.getJoy();
        int calm = current.getCalm();
        int frustration = current.getFrustration();
        int energy = current.getEnergy();

        switch (event.getType()) {
            case PET_INTERACTION:
                joy += amount;
                calm += amount / 2;
                energy += amount / 2;
                frustration -= amount;
                break;
            case USER_PRAISE:
                joy += amount * 2;
                calm += amount;
                frustration -= amount;
                break;
            case USER_INTERRUPTED:
                // A mild, temporary expressive response; never blocks the user.
                frustration += amount;
                calm -= amount / 2;
                break;
            case TASK_SUCCEEDED:
                joy += amount;
                calm += amount / 2;
                frustration -= amount * 2;
                break;
            case TASK_FAILED:
                frustration += amount;
                calm -= amount;
                energy -= amount / 2;
                break;
            case REST_PERIOD:
                calm += amount;
                energy += amount;
                frustration -= amount * 2;
                break;
            default:
                break;
        }

        return current.withValues(joy, calm, frustration, energy);
    }

    /**
     * Moves the state a small step toward its neutral baseline.
     * Callers decide when to apply decay; this method does not create timers.
     */
    public EmotionState decay(EmotionState current) {
        if (current == null) {
            throw new IllegalArgumentException("state is required");
        }
        return current.withValues(
                stepToward(current.getJoy(), 50),
                stepToward(current.getCalm(), 65),
                stepToward(current.getFrustration(), 0),
                stepToward(current.getEnergy(), 65)
        );
    }

    private int stepToward(int value, int target) {
        if (value < target) return value + 1;
        if (value > target) return value - 1;
        return value;
    }
}
