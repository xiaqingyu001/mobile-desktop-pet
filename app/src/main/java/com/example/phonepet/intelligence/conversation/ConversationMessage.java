package com.example.phonepet.intelligence.conversation;

/** One immutable turn in a local conversation context. */
public final class ConversationMessage {
    public enum Role { SYSTEM, USER, ASSISTANT }

    private final Role role;
    private final String content;
    private final long timestamp;
    private final String topicId;

    public ConversationMessage(Role role, String content, long timestamp, String topicId) {
        if (role == null) throw new IllegalArgumentException("role is required");
        String clean = content == null ? "" : content.trim();
        if (clean.isEmpty()) throw new IllegalArgumentException("content is required");
        String cleanTopic = topicId == null ? "" : topicId.trim();
        if (cleanTopic.isEmpty()) throw new IllegalArgumentException("topicId is required");
        this.role = role;
        this.content = clean;
        this.timestamp = timestamp;
        this.topicId = cleanTopic;
    }

    public Role getRole() { return role; }
    public String getContent() { return content; }
    public long getTimestamp() { return timestamp; }
    public String getTopicId() { return topicId; }
}
