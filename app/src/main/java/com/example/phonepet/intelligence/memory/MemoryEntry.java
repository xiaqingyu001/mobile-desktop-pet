package com.example.phonepet.intelligence.memory;

/** A user-manageable local memory item. Content is not treated as verified unless confirmed. */
public final class MemoryEntry {
    public enum Type { FACT, EVENT, PREFERENCE, HYPOTHESIS }

    private final long id;
    private final Type type;
    private final String content;
    private final String source;
    private final long createdAt;
    private final int confidence;
    private final boolean userConfirmed;

    public MemoryEntry(long id, Type type, String content, String source,
                       long createdAt, int confidence, boolean userConfirmed) {
        if (type == null) throw new IllegalArgumentException("type is required");
        String cleanContent = content == null ? "" : content.trim();
        if (cleanContent.isEmpty() || cleanContent.length() > 2000) {
            throw new IllegalArgumentException("content must contain 1..2000 characters");
        }
        String cleanSource = source == null ? "user_input" : source.trim();
        if (cleanSource.isEmpty()) cleanSource = "user_input";
        if (cleanSource.length() > 120) throw new IllegalArgumentException("source is too long");
        this.id = id;
        this.type = type;
        this.content = cleanContent;
        this.source = cleanSource;
        this.createdAt = createdAt;
        this.confidence = Math.max(0, Math.min(100, confidence));
        this.userConfirmed = userConfirmed;
    }

    public long getId() { return id; }
    public Type getType() { return type; }
    public String getContent() { return content; }
    public String getSource() { return source; }
    public long getCreatedAt() { return createdAt; }
    public int getConfidence() { return confidence; }
    public boolean isUserConfirmed() { return userConfirmed; }
}
