package com.example.phonepet;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.phonepet.intelligence.emotion.EmotionEngine;
import com.example.phonepet.intelligence.emotion.EmotionEvent;
import com.example.phonepet.intelligence.emotion.EmotionState;

public class PetState {
    public static final String MODE_WARM = "warm";
    public static final String MODE_YAN = "yandere";

    private static final String PREF = "phone_pet_state";
    private static final String KEY_AFFECTION = "affection";
    private static final String KEY_INTERACTIONS = "interactions";
    private static final String KEY_PERSONALITY = "personality";
    private static final String KEY_JOY = "emotion_joy";
    private static final String KEY_CALM = "emotion_calm";
    private static final String KEY_FRUSTRATION = "emotion_frustration";
    private static final String KEY_ENERGY = "emotion_energy";

    private final SharedPreferences preferences;
    private final EmotionEngine emotionEngine = new EmotionEngine();

    public PetState(Context context) {
        preferences = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public int getAffection() {
        return preferences.getInt(KEY_AFFECTION, 0);
    }

    public int getInteractions() {
        return preferences.getInt(KEY_INTERACTIONS, 0);
    }

    public String getPersonality() {
        return preferences.getString(KEY_PERSONALITY, MODE_WARM);
    }

    public void setPersonality(String personality) {
        if (!MODE_WARM.equals(personality) && !MODE_YAN.equals(personality)) return;
        preferences.edit().putString(KEY_PERSONALITY, personality).apply();
    }

    public EmotionState getEmotionState() {
        return new EmotionState(
                preferences.getInt(KEY_JOY, 50),
                preferences.getInt(KEY_CALM, 65),
                preferences.getInt(KEY_FRUSTRATION, 0),
                preferences.getInt(KEY_ENERGY, 65));
    }

    public EmotionState applyEmotionEvent(EmotionEvent event) {
        EmotionState next = emotionEngine.apply(getEmotionState(), event);
        saveEmotionState(next);
        return next;
    }

    public EmotionState decayEmotion() {
        EmotionState next = emotionEngine.decay(getEmotionState());
        saveEmotionState(next);
        return next;
    }

    private void saveEmotionState(EmotionState state) {
        preferences.edit()
                .putInt(KEY_JOY, state.getJoy())
                .putInt(KEY_CALM, state.getCalm())
                .putInt(KEY_FRUSTRATION, state.getFrustration())
                .putInt(KEY_ENERGY, state.getEnergy())
                .apply();
    }

    public void addInteraction() {
        preferences.edit()
                .putInt(KEY_AFFECTION, getAffection() + 1)
                .putInt(KEY_INTERACTIONS, getInteractions() + 1)
                .apply();
        applyEmotionEvent(new EmotionEvent(EmotionEvent.Type.PET_INTERACTION, 50));
    }
}
