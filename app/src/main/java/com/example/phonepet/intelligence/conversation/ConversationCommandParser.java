package com.example.phonepet.intelligence.conversation;

import java.util.Locale;

/**
 * Conservative explicit-command parser.
 * It only recognizes complete short commands; it does not infer intent from free-form text.
 */
public final class ConversationCommandParser {
    public enum Command { STOP, PAUSE, RESUME, NEW_TOPIC, NONE }

    private ConversationCommandParser() { }

    public static Command parse(String input) {
        if (input == null) return Command.NONE;
        String value = input.trim().toLowerCase(Locale.ROOT)
                .replaceAll("^[\\p{Punct}\\s，。！？；：、]+|[\\p{Punct}\\s，。！？；：、]+$", "");
        switch (value) {
            case "停止":
            case "结束对话":
            case "stop":
            case "end conversation":
                return Command.STOP;
            case "暂停":
            case "先暂停":
            case "pause":
                return Command.PAUSE;
            case "继续":
            case "恢复":
            case "继续聊":
            case "resume":
            case "continue":
                return Command.RESUME;
            case "新话题":
            case "换个话题":
            case "开始新话题":
            case "new topic":
                return Command.NEW_TOPIC;
            default:
                return Command.NONE;
        }
    }
}
