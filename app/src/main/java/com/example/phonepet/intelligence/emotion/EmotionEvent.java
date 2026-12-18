package com.example.phonepet.intelligence.emotion;

/**
 * A user- or system-observed event that may influence expressive state.
 * Event intensity is bounded to 1..100.
 */
public final class EmotionEvent {
    public enum Type {
        PET_INTERACTION,
        USER_PRAISE,
        USER_INTERRUPTED,
        TASK_SUCCEEDED,
        TASK_FAILED,
        REST_PERIOD
    }

    private final Type type;
    private final int intensity;

    public EmotionEvent(Type type, int intensity) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.type = type;
        this.intensity = Math.max(1, Math.min(100, intensity));
    }

    public Type getType() {
        return type;
    }

    public int getIntensity() {
        return intensity;
    }
}
