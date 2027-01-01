package pk.karakoram.trips;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.PrefsManager;

/** Runs once, before any screen opens. */
public class TripsApplication extends Application {

    /** How the Android emulator reaches this PC. */
    private static final String PC = "10.0.2.2";

    @Override
    public void onCreate() {
        super.onCreate();

        AppCompatDelegate.setDefaultNightMode(new PrefsManager(this).isDarkMode()
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);

        // True only while the placeholder google-services.json is in use (see app/build.gradle).
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            FirebaseHelper.useEmulators(PC);
        }
    }
}
