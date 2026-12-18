package com.example.phonepet.intelligence.emotion;

import com.example.phonepet.intelligence.personality.PersonalityProfile;

/** Maps simulated emotional state to a small, deterministic set of reactions. */
public final class EmotionPresentation {
    public enum Expression {
        IDLE,
        HAPPY,
        POUTING,
        SLEEPY
    }

    private EmotionPresentation() { }

    public static Expression chooseExpression(EmotionState state) {
        if (state == null) throw new IllegalArgumentException("state is required");
        if (state.getEnergy() <= 25) return Expression.SLEEPY;
        if (state.getFrustration() >= 35) return Expression.POUTING;
        if (state.getJoy() >= 70) return Expression.HAPPY;
        return Expression.IDLE;
    }

    public static String chooseLine(EmotionState state, PersonalityProfile profile) {
        if (state == null || profile == null) {
            throw new IllegalArgumentException("state and profile are required");
        }
        Expression expression = chooseExpression(state);
        if (expression == Expression.SLEEPY) return "主人……让我稍微休息一下嘛。";
        if (expression == Expression.POUTING) {
            return profile.getExpressionStyle() == PersonalityProfile.ExpressionStyle.DRAMATIC
                    ? "哼！主人，遥现在有一点点不高兴！"
                    : "我稍微有点不开心，休息一下就好啦。";
        }
        if (expression == Expression.HAPPY) return "诶嘿！今天心情不错！";
        return profile.getInteractionLine(0);
    }
}
