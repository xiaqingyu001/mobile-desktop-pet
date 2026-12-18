package com.example.phonepet.intelligence.personality;

/**
 * Immutable description of a built-in character personality.
 *
 * Keep presentation data here instead of scattering personality checks
 * throughout Activities and Services. Future expression, voice and behavior
 * modules can consume this profile without owning device permissions.
 */
public final class PersonalityProfile {
    public enum ExpressionStyle {
        WARM,
        DRAMATIC
    }

    public static final String ID_WARM = "warm";
    public static final String ID_YAN = "yandere";

    private static final PersonalityProfile WARM = new PersonalityProfile(
            ID_WARM,
            "温馨萌宠模式",
            ExpressionStyle.WARM
    );

    private static final PersonalityProfile YAN = new PersonalityProfile(
            ID_YAN,
            "遥望乐柯 · 病娇模式",
            ExpressionStyle.DRAMATIC
    );

    private final String id;
    private final String displayName;
    private final ExpressionStyle expressionStyle;

    private PersonalityProfile(String id, String displayName,
                               ExpressionStyle expressionStyle) {
        this.id = id;
        this.displayName = displayName;
        this.expressionStyle = expressionStyle;
    }

    public static PersonalityProfile fromId(String id) {
        if (ID_YAN.equals(id)) {
            return YAN;
        }
        return WARM;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ExpressionStyle getExpressionStyle() {
        return expressionStyle;
    }

    public String getInteractionLine(int affection) {
        if (expressionStyle == ExpressionStyle.DRAMATIC) {
            return "主人终于来找我啦……这次多陪我一会儿嘛。好感度 " + affection;
        }
        return "欢迎回来！今天也要照顾好自己哦。好感度 " + affection;
    }
}
