package com.example.phonepet.intelligence.conversation;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ConversationContextTest {
    @Test public void preservesRoleOrderAndTopic() {
        ConversationContext context = new ConversationContext(5, 100);
        context.add(ConversationMessage.Role.USER, "你好", 1L);
        context.add(ConversationMessage.Role.ASSISTANT, "你好呀", 2L);

        List<ConversationMessage> messages = context.getMessages();
        assertEquals(2, messages.size());
        assertEquals(ConversationMessage.Role.USER, messages.get(0).getRole());
        assertEquals(ConversationMessage.Role.ASSISTANT, messages.get(1).getRole());
        assertEquals(messages.get(0).getTopicId(), messages.get(1).getTopicId());
    }

    @Test public void trimsOldestTurnsToRespectMessageLimit() {
        ConversationContext context = new ConversationContext(2, 100);
        context.add(ConversationMessage.Role.USER, "one", 1L);
        context.add(ConversationMessage.Role.ASSISTANT, "two", 2L);
        context.add(ConversationMessage.Role.USER, "three", 3L);

        assertEquals(2, context.size());
        assertEquals("two", context.getMessages().get(0).getContent());
        assertEquals("three", context.getMessages().get(1).getContent());
    }

    @Test public void trimsOldestTurnsToRespectCharacterLimit() {
        ConversationContext context = new ConversationContext(10, 7);
        context.add(ConversationMessage.Role.USER, "1234", 1L);
        context.add(ConversationMessage.Role.ASSISTANT, "567", 2L);

        assertEquals(3, context.getTotalCharacters());
        assertEquals(1, context.size());
        assertEquals("567", context.getMessages().get(0).getContent());
    }

    @Test public void newTopicClearsHistoryAndChangesTopicId() {
        ConversationContext context = new ConversationContext(5, 100);
        context.add(ConversationMessage.Role.USER, "旧话题", 1L);
        String oldTopic = context.getTopicId();

        String newTopic = context.startNewTopic();

        assertNotEquals(oldTopic, newTopic);
        assertEquals(0, context.size());
        context.add(ConversationMessage.Role.USER, "新话题", 2L);
        assertEquals(newTopic, context.getMessages().get(0).getTopicId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSingleMessageLargerThanContextLimit() {
        ConversationContext context = new ConversationContext(5, 3);
        context.add(ConversationMessage.Role.USER, "oversized", 1L);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void returnedMessageListIsReadOnly() {
        ConversationContext context = new ConversationContext(5, 100);
        context.add(ConversationMessage.Role.USER, "hello", 1L);
        context.getMessages().clear();
    }
}
