package com.example.phonepet.intelligence.conversation;

/**
 * Coordinates explicit commands, working context, and conversation turn state.
 * This class does not access audio devices or perform model inference.
 */
public final class ConversationCoordinator {
    public static final class CommandResult {
        private final ConversationCommandParser.Command command;
        private final boolean applied;
        private final ConversationSession.State state;
        private final String topicId;

        private CommandResult(ConversationCommandParser.Command command,
                              boolean applied,
                              ConversationSession.State state,
                              String topicId) {
            this.command = command;
            this.applied = applied;
            this.state = state;
            this.topicId = topicId;
        }

        public ConversationCommandParser.Command getCommand() { return command; }
        public boolean isApplied() { return applied; }
        public ConversationSession.State getState() { return state; }
        public String getTopicId() { return topicId; }
    }

    private final ConversationContext context;
    private final ConversationSession session;

    public ConversationCoordinator(ConversationContext context, ConversationSession session) {
        if (context == null) throw new IllegalArgumentException("context is required");
        if (session == null) throw new IllegalArgumentException("session is required");
        this.context = context;
        this.session = session;
    }

    /**
     * Parses an exact command first. Ordinary user text is accepted only while
     * listening or while interrupting an in-progress assistant turn.
     */
    public synchronized CommandResult acceptUserInput(String input, long timestamp) {
        ConversationCommandParser.Command command = ConversationCommandParser.parse(input);
        if (command != ConversationCommandParser.Command.NONE) {
            return handleCommand(command, timestamp);
        }

        ConversationSession.State state = session.getState();
        if (state == ConversationSession.State.THINKING
                || state == ConversationSession.State.RESPONDING) {
            session.interrupt(timestamp);
            state = session.getState();
        }
        if (state != ConversationSession.State.LISTENING || input == null
                || input.trim().isEmpty()) {
            return result(command, false);
        }

        context.add(ConversationMessage.Role.USER, input, timestamp);
        boolean applied = session.beginThinking(timestamp);
        return result(command, applied);
    }

    /** Moves a listening session into the thinking state. */
    public synchronized boolean beginAssistantThinking(long timestamp) {
        return session.beginThinking(timestamp);
    }

    /** Adds an assistant message only when a thinking turn can become a response. */
    public synchronized boolean submitAssistantResponse(String response, long timestamp) {
        if (session.getState() != ConversationSession.State.THINKING
                || response == null || response.trim().isEmpty()) {
            return false;
        }
        context.add(ConversationMessage.Role.ASSISTANT, response, timestamp);
        return session.beginResponding(timestamp);
    }

    public synchronized boolean interrupt(long timestamp) {
        return session.interrupt(timestamp);
    }

    public synchronized boolean pause(long timestamp) {
        return session.pause(timestamp);
    }

    public synchronized boolean resume(long timestamp) {
        return session.startListening(timestamp);
    }

    public synchronized boolean stop(long timestamp) {
        return session.stop(timestamp);
    }

    public synchronized ConversationSession.State getState() {
        return session.getState();
    }

    public synchronized ConversationContext getContext() {
        return context;
    }

    private CommandResult handleCommand(ConversationCommandParser.Command command,
                                        long timestamp) {
        boolean applied;
        switch (command) {
            case STOP:
                applied = session.stop(timestamp);
                break;
            case PAUSE:
                applied = session.pause(timestamp);
                break;
            case RESUME:
                applied = session.startListening(timestamp);
                break;
            case NEW_TOPIC:
                // Invalidate an in-flight assistant turn before changing the
                // active topic, so a late response cannot leak into the new topic.
                ConversationSession.State current = session.getState();
                if (current == ConversationSession.State.THINKING
                        || current == ConversationSession.State.RESPONDING) {
                    session.interrupt(timestamp);
                }
                context.startNewTopic();
                applied = true;
                break;
            default:
                applied = false;
                break;
        }
        return result(command, applied);
    }

    private CommandResult result(ConversationCommandParser.Command command, boolean applied) {
        return new CommandResult(command, applied, session.getState(), context.getTopicId());
    }
}
