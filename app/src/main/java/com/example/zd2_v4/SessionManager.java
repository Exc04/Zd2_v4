package com.example.zd2_v4;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Пользователь хранится в SharedPreferences в формате JSON:
 * {"name": "...", "password": "...", "loggedIn": true}
 */
public class SessionManager {

    private static final String PREFS_NAME = "organizer_prefs";
    private static final String KEY_USER = "user_json";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean hasAccount() {
        return !readUserName().isEmpty();
    }

    public void register(String name, String password) {
        JSONObject user = new JSONObject();
        try {
            user.put("name", name);
            user.put("password", password);
            user.put("loggedIn", true);
        } catch (JSONException ignored) {
            return;
        }
        saveUser(user);
    }

    public boolean login(String name, String password) {
        JSONObject user = readUser();
        if (user == null) {
            return false;
        }
        boolean nameMatches = user.optString("name", "").equalsIgnoreCase(name);
        boolean passwordMatches = user.optString("password", "").equals(password);
        if (nameMatches && passwordMatches) {
            try {
                user.put("loggedIn", true);
            } catch (JSONException ignored) {
                return false;
            }
            saveUser(user);
            return true;
        }
        return false;
    }

    public void logout() {
        JSONObject user = readUser();
        if (user == null) {
            return;
        }
        try {
            user.put("loggedIn", false);
        } catch (JSONException ignored) {
            return;
        }
        saveUser(user);
    }

    public boolean isLoggedIn() {
        JSONObject user = readUser();
        return user != null
                && user.optBoolean("loggedIn", false)
                && !user.optString("name", "").isEmpty();
    }

    public String getName() {
        return readUserName();
    }

    private String readUserName() {
        JSONObject user = readUser();
        return user == null ? "" : user.optString("name", "");
    }

    private JSONObject readUser() {
        String saved = prefs.getString(KEY_USER, "");
        if (saved.isEmpty()) {
            return null;
        }
        try {
            return new JSONObject(saved);
        } catch (JSONException exception) {
            return null;
        }
    }

    private void saveUser(JSONObject user) {
        prefs.edit().putString(KEY_USER, user.toString()).apply();
    }
}
