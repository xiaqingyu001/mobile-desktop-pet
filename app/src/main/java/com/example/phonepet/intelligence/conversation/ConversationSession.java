package com.example.phonepet.intelligence.conversation;

/**
 * Small deterministic state machine for one conversation session.
 * It coordinates turn flow only; it does not access microphone or audio APIs.
 */
public final class ConversationSession {
    public enum State { IDLE, LISTENING, THINKING, RESPONDING, PAUSED }

    private State state = State.IDLE;
    private long stateChangedAt;

    public ConversationSession(long initialTimestamp) {
        stateChangedAt = initialTimestamp;
    }

    public synchronized State getState() { return state; }
    public synchronized long getStateChangedAt() { return stateChangedAt; }

    public synchronized boolean startListening(long timestamp) {
        if (state != State.IDLE && state != State.PAUSED) return false;
        return moveTo(State.LISTENING, timestamp);
    }

    public synchronized boolean beginThinking(long timestamp) {
        if (state != State.LISTENING) return false;
        return moveTo(State.THINKING, timestamp);
    }

    public synchronized boolean beginResponding(long timestamp) {
        if (state != State.THINKING) return false;
        return moveTo(State.RESPONDING, timestamp);
    }

    /** User speech or an explicit interruption returns the session to listening. */
    public synchronized boolean interrupt(long timestamp) {
        if (state != State.THINKING && state != State.RESPONDING) return false;
        return moveTo(State.LISTENING, timestamp);
    }

    public synchronized boolean pause(long timestamp) {
        if (state == State.IDLE || state == State.PAUSED) return false;
        return moveTo(State.PAUSED, timestamp);
    }

    public synchronized boolean stop(long timestamp) {
        if (state == State.IDLE) return false;
        return moveTo(State.IDLE, timestamp);
    }

    private boolean moveTo(State next, long timestamp) {
        state = next;
        stateChangedAt = timestamp;
        return true;
    }
}
