package pk.karakoram.trips.utils;

import android.content.Context;
import android.content.SharedPreferences;

/** Saves the user's settings on the phone with SharedPreferences. */
public class PrefsManager {

    public static final String SORT_DATE = "startDate";
    public static final String SORT_TITLE = "title";
    public static final String SORT_BUDGET = "budget";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    public boolean isDarkMode() {
        return prefs.getBoolean("dark_mode", false);
    }

    public void setDarkMode(boolean dark) {
        prefs.edit().putBoolean("dark_mode", dark).apply();
    }

    /** The name of the trip field the list is sorted by. */
    public String getSortField() {
        return prefs.getString("sort_field", SORT_DATE);
    }

    public void setSortField(String field) {
        prefs.edit().putString("sort_field", field).apply();
    }

    /** The last email used, so the login screen can fill it in. */
    public String getLastEmail() {
        return prefs.getString("last_email", "");
    }

    public void setLastEmail(String email) {
        prefs.edit().putString("last_email", email).apply();
    }
}
