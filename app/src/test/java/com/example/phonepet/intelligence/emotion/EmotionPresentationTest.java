package com.example.phonepet.intelligence.emotion;

import com.example.phonepet.intelligence.personality.PersonalityProfile;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class EmotionPresentationTest {
    @Test public void lowEnergyTakesPriority() {
        assertEquals(EmotionPresentation.Expression.SLEEPY,
                EmotionPresentation.chooseExpression(new EmotionState(95, 20, 90, 10)));
    }

    @Test public void frustrationProducesPouting() {
        assertEquals(EmotionPresentation.Expression.POUTING,
                EmotionPresentation.chooseExpression(new EmotionState(50, 40, 35, 50)));
    }

    @Test public void highJoyProducesHappyExpression() {
        assertEquals(EmotionPresentation.Expression.HAPPY,
                EmotionPresentation.chooseExpression(new EmotionState(70, 70, 0, 70)));
    }

    @Test public void dramaticProfileChangesPoutingLine() {
        String line = EmotionPresentation.chooseLine(
                new EmotionState(50, 40, 40, 50),
                PersonalityProfile.fromId(PersonalityProfile.ID_YAN));
        assertEquals("哼！主人，遥现在有一点点不高兴！", line);
    }
}
