package com.example.phonepet.intelligence.emotion;

/**
 * Immutable, bounded emotional-state snapshot.
 *
 * These values model expressive behavior; they are not claims of human
 * subjective feelings. All dimensions are kept between 0 and 100.
 */
public final class EmotionState {
    private final int joy;
    private final int calm;
    private final int frustration;
    private final int energy;

    public EmotionState(int joy, int calm, int frustration, int energy) {
        this.joy = clamp(joy);
        this.calm = clamp(calm);
        this.frustration = clamp(frustration);
        this.energy = clamp(energy);
    }

    public static EmotionState neutral() {
        return new EmotionState(50, 65, 0, 65);
    }

    public int getJoy() {
        return joy;
    }

    public int getCalm() {
        return calm;
    }

    public int getFrustration() {
        return frustration;
    }

    public int getEnergy() {
        return energy;
    }

    public EmotionState withValues(int nextJoy, int nextCalm,
                                   int nextFrustration, int nextEnergy) {
        return new EmotionState(nextJoy, nextCalm, nextFrustration, nextEnergy);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
