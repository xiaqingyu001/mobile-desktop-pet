package com.example.phonepet.intelligence.conversation;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConversationCoordinatorTest {
    private ConversationCoordinator createCoordinator() {
        return new ConversationCoordinator(
                new ConversationContext(10, 500),
                new ConversationSession(0L));
    }

    @Test public void acceptsUserInputAndMovesToThinking() {
        ConversationCoordinator coordinator = createCoordinator();
        assertTrue(coordinator.resume(1L));

        ConversationCoordinator.CommandResult result =
                coordinator.acceptUserInput("你好，遥", 2L);

        assertTrue(result.isApplied());
        assertEquals(ConversationCommandParser.Command.NONE, result.getCommand());
        assertEquals(ConversationSession.State.THINKING, result.getState());
        assertEquals(1, coordinator.getContext().size());
        assertEquals(ConversationMessage.Role.USER,
                coordinator.getContext().getMessages().get(0).getRole());
    }

    @Test public void acceptsAssistantResponseAfterThinking() {
        ConversationCoordinator coordinator = createCoordinator();
        coordinator.resume(1L);
        coordinator.acceptUserInput("你好", 2L);

        assertTrue(coordinator.submitAssistantResponse("你好呀", 3L));
        assertEquals(ConversationSession.State.RESPONDING, coordinator.getState());
        assertEquals(2, coordinator.getContext().size());
        assertEquals(ConversationMessage.Role.ASSISTANT,
                coordinator.getContext().getMessages().get(1).getRole());
    }

    @Test public void newUserInputInterruptsAssistantAndStartsNextTurn() {
        ConversationCoordinator coordinator = createCoordinator();
        coordinator.resume(1L);
        coordinator.acceptUserInput("第一句", 2L);
        coordinator.submitAssistantResponse("正在回应", 3L);

        ConversationCoordinator.CommandResult result =
                coordinator.acceptUserInput("我补充一句", 4L);

        assertTrue(result.isApplied());
        assertEquals(ConversationSession.State.THINKING, result.getState());
        assertEquals(3, coordinator.getContext().size());
        assertEquals("我补充一句",
                coordinator.getContext().getMessages().get(2).getContent());
    }

    @Test public void pauseResumeAndStopCommandsControlSession() {
        ConversationCoordinator coordinator = createCoordinator();
        coordinator.resume(1L);

        ConversationCoordinator.CommandResult pause =
                coordinator.acceptUserInput("暂停", 2L);
        assertTrue(pause.isApplied());
        assertEquals(ConversationSession.State.PAUSED, pause.getState());

        ConversationCoordinator.CommandResult resume =
                coordinator.acceptUserInput("继续", 3L);
        assertTrue(resume.isApplied());
        assertEquals(ConversationSession.State.LISTENING, resume.getState());

        ConversationCoordinator.CommandResult stop =
                coordinator.acceptUserInput("停止", 4L);
        assertTrue(stop.isApplied());
        assertEquals(ConversationSession.State.IDLE, stop.getState());
    }

    @Test public void newTopicClearsActiveContextWithoutChangingSessionState() {
        ConversationCoordinator coordinator = createCoordinator();
        coordinator.resume(1L);
        coordinator.acceptUserInput("旧话题", 2L);
        String oldTopic = coordinator.getContext().getTopicId();

        ConversationCoordinator.CommandResult result =
                coordinator.acceptUserInput("换个话题", 3L);

        assertTrue(result.isApplied());
        assertNotEquals(oldTopic, result.getTopicId());
        assertEquals(0, coordinator.getContext().size());
        assertEquals(ConversationSession.State.THINKING, result.getState());
    }

    @Test public void newTopicInterruptsPendingAssistantTurnAndRejectsLateResponse() {
        ConversationCoordinator coordinator = createCoordinator();
        coordinator.resume(1L);
        coordinator.acceptUserInput("旧话题问题", 2L);
        String oldTopic = coordinator.getContext().getTopicId();

        ConversationCoordinator.CommandResult result =
                coordinator.acceptUserInput("换个话题", 3L);

        assertTrue(result.isApplied());
        assertNotEquals(oldTopic, result.getTopicId());
        assertEquals(ConversationSession.State.LISTENING, result.getState());
        assertEquals(0, coordinator.getContext().size());
        assertFalse(coordinator.submitAssistantResponse("旧话题的迟到回答", 4L));
        assertEquals(0, coordinator.getContext().size());
    }

    @Test public void rejectsOrdinaryTextWhenSessionIsIdleOrPaused() {
        ConversationCoordinator coordinator = createCoordinator();
        assertFalse(coordinator.acceptUserInput("不要记录", 1L).isApplied());
        assertEquals(0, coordinator.getContext().size());

        coordinator.resume(2L);
        coordinator.pause(3L);
        assertFalse(coordinator.acceptUserInput("暂停时的文字", 4L).isApplied());
        assertEquals(0, coordinator.getContext().size());
    }

    @Test public void doesNotTreatCommandWordsInsideSentencesAsCommands() {
        ConversationCoordinator coordinator = createCoordinator();
        coordinator.resume(1L);

        ConversationCoordinator.CommandResult result =
                coordinator.acceptUserInput("我想暂停一下再继续讨论", 2L);

        assertEquals(ConversationCommandParser.Command.NONE, result.getCommand());
        assertEquals(ConversationSession.State.THINKING, result.getState());
        assertEquals("我想暂停一下再继续讨论",
                coordinator.getContext().getMessages().get(0).getContent());
    }

    @Test public void rejectsAssistantResponseOutsideThinkingState() {
        ConversationCoordinator coordinator = createCoordinator();
        assertFalse(coordinator.submitAssistantResponse("不应写入", 1L));
        assertEquals(0, coordinator.getContext().size());
    }
}
