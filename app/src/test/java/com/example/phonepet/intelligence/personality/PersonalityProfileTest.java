package com.example.phonepet.intelligence.personality;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;

public class PersonalityProfileTest {

    @Test
    public void unknownPersonalityFallsBackToWarmProfile() {
        assertSame(
                PersonalityProfile.fromId(PersonalityProfile.ID_WARM),
                PersonalityProfile.fromId("unknown")
        );
        assertSame(
                PersonalityProfile.fromId(PersonalityProfile.ID_WARM),
                PersonalityProfile.fromId(null)
        );
    }

    @Test
    public void yandereIdReturnsDramaticProfile() {
        PersonalityProfile profile =
                PersonalityProfile.fromId(PersonalityProfile.ID_YAN);

        assertEquals("遥望乐柯 · 病娇模式", profile.getDisplayName());
        assertEquals(
                PersonalityProfile.ExpressionStyle.DRAMATIC,
                profile.getExpressionStyle()
        );
    }

    @Test
    public void profilesProduceDifferentInteractionLines() {
        String warm = PersonalityProfile.fromId(PersonalityProfile.ID_WARM)
                .getInteractionLine(5);
        String dramatic = PersonalityProfile.fromId(PersonalityProfile.ID_YAN)
                .getInteractionLine(5);

        assertNotEquals(warm, dramatic);
        assertEquals(true, warm.contains("5"));
        assertEquals(true, dramatic.contains("5"));
    }
}
