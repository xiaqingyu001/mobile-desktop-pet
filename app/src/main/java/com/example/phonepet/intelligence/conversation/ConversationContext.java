package com.example.phonepet.intelligence.conversation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bounded in-memory working context for one active topic.
 * This class does not infer intent, call a model, or persist conversation content.
 */
public final class ConversationContext {
    private final int maxMessages;
    private final int maxCharacters;
    private final List<ConversationMessage> messages = new ArrayList<>();
    private int totalCharacters;
    private int topicSequence = 1;
    private String topicId = "topic-1";

    public ConversationContext(int maxMessages, int maxCharacters) {
        if (maxMessages < 1) throw new IllegalArgumentException("maxMessages must be positive");
        if (maxCharacters < 1) throw new IllegalArgumentException("maxCharacters must be positive");
        this.maxMessages = maxMessages;
        this.maxCharacters = maxCharacters;
    }

    public synchronized ConversationMessage add(ConversationMessage.Role role,
                                                  String content, long timestamp) {
        ConversationMessage message =
                new ConversationMessage(role, content, timestamp, topicId);
        if (message.getContent().length() > maxCharacters) {
            throw new IllegalArgumentException("message exceeds context character limit");
        }
        messages.add(message);
        totalCharacters += message.getContent().length();
        trimOldest();
        return message;
    }

    private void trimOldest() {
        while (!messages.isEmpty()
                && (messages.size() > maxMessages || totalCharacters > maxCharacters)) {
            ConversationMessage removed = messages.remove(0);
            totalCharacters -= removed.getContent().length();
        }
    }

    /** Starts a clean topic; previous turns are not retained in this active context. */
    public synchronized String startNewTopic() {
        messages.clear();
        totalCharacters = 0;
        topicSequence++;
        topicId = "topic-" + topicSequence;
        return topicId;
    }

    public synchronized List<ConversationMessage> getMessages() {
        return Collections.unmodifiableList(new ArrayList<>(messages));
    }

    public synchronized String getTopicId() { return topicId; }
    public synchronized int getTotalCharacters() { return totalCharacters; }
    public synchronized int size() { return messages.size(); }

    public synchronized void clear() {
        messages.clear();
        totalCharacters = 0;
    }
}
