package com.example.phonepet;

import android.content.Context;
import android.content.SharedPreferences;

public class PetState {
    public static final String MODE_WARM = "warm";
    public static final String MODE_YAN = "yandere";

    private static final String PREF = "phone_pet_state";
    private static final String KEY_AFFECTION = "affection";
    private static final String KEY_INTERACTIONS = "interactions";
    private static final String KEY_PERSONALITY = "personality";

    private final SharedPreferences preferences;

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
        if (!MODE_WARM.equals(personality) && !MODE_YAN.equals(personality)) {
            return;
        }
        preferences.edit().putString(KEY_PERSONALITY, personality).apply();
    }

    public void addInteraction() {
        preferences.edit()
                .putInt(KEY_AFFECTION, getAffection() + 1)
                .putInt(KEY_INTERACTIONS, getInteractions() + 1)
                .apply();
    }
}
