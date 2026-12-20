package com.example.phonepet.intelligence.conversation;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConversationSessionTest {
    @Test public void followsNormalConversationTurn() {
        ConversationSession session = new ConversationSession(0L);
        assertTrue(session.startListening(1L));
        assertTrue(session.beginThinking(2L));
        assertTrue(session.beginResponding(3L));
        assertEquals(ConversationSession.State.RESPONDING, session.getState());
        assertEquals(3L, session.getStateChangedAt());
    }

    @Test public void interruptionReturnsToListening() {
        ConversationSession session = new ConversationSession(0L);
        session.startListening(1L);
        session.beginThinking(2L);
        assertTrue(session.interrupt(3L));
        assertEquals(ConversationSession.State.LISTENING, session.getState());
        assertFalse(session.interrupt(4L));
    }

    @Test public void userCanPauseAndResume() {
        ConversationSession session = new ConversationSession(0L);
        session.startListening(1L);
        assertTrue(session.pause(2L));
        assertEquals(ConversationSession.State.PAUSED, session.getState());
        assertTrue(session.startListening(3L));
        assertEquals(ConversationSession.State.LISTENING, session.getState());
    }

    @Test public void invalidTransitionsDoNotChangeState() {
        ConversationSession session = new ConversationSession(10L);
        assertFalse(session.beginThinking(20L));
        assertFalse(session.beginResponding(30L));
        assertEquals(ConversationSession.State.IDLE, session.getState());
        assertEquals(10L, session.getStateChangedAt());
    }

    @Test public void stopReturnsToIdle() {
        ConversationSession session = new ConversationSession(0L);
        session.startListening(1L);
        assertTrue(session.stop(2L));
        assertEquals(ConversationSession.State.IDLE, session.getState());
    }
}
