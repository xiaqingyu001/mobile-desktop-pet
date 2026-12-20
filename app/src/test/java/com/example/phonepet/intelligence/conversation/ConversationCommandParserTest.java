package com.example.phonepet.intelligence.conversation;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConversationCommandParserTest {
    @Test public void recognizesExactChineseCommands() {
        assertEquals(ConversationCommandParser.Command.STOP,
                ConversationCommandParser.parse("停止"));
        assertEquals(ConversationCommandParser.Command.PAUSE,
                ConversationCommandParser.parse("先暂停"));
        assertEquals(ConversationCommandParser.Command.RESUME,
                ConversationCommandParser.parse("继续聊"));
        assertEquals(ConversationCommandParser.Command.NEW_TOPIC,
                ConversationCommandParser.parse("换个话题"));
    }

    @Test public void recognizesEnglishCommandsCaseInsensitively() {
        assertEquals(ConversationCommandParser.Command.STOP,
                ConversationCommandParser.parse("STOP"));
        assertEquals(ConversationCommandParser.Command.PAUSE,
                ConversationCommandParser.parse("Pause"));
        assertEquals(ConversationCommandParser.Command.RESUME,
                ConversationCommandParser.parse("Continue"));
        assertEquals(ConversationCommandParser.Command.NEW_TOPIC,
                ConversationCommandParser.parse("New Topic"));
    }

    @Test public void ignoresCommandsEmbeddedInOrdinarySentences() {
        assertEquals(ConversationCommandParser.Command.NONE,
                ConversationCommandParser.parse("我想暂停一下再继续"));
        assertEquals(ConversationCommandParser.Command.NONE,
                ConversationCommandParser.parse("please stop talking about that"));
    }

    @Test public void stripsBoundaryPunctuationAndHandlesNull() {
        assertEquals(ConversationCommandParser.Command.STOP,
                ConversationCommandParser.parse("停止。"));
        assertEquals(ConversationCommandParser.Command.NONE,
                ConversationCommandParser.parse(null));
        assertEquals(ConversationCommandParser.Command.NONE,
                ConversationCommandParser.parse("   "));
    }
}
