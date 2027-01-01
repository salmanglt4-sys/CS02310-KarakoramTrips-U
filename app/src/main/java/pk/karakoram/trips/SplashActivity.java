package pk.karakoram.trips;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import pk.karakoram.trips.utils.FirebaseHelper;

/** Animated splash. Then opens Home if the user is still logged in, or Login if not. */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME = 1600;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View logo = findViewById(R.id.imgLogo);
        View name = findViewById(R.id.tvAppName);
        View tagline = findViewById(R.id.tvTagline);

        logo.setAlpha(0f);
        logo.setScaleX(0.6f);
        logo.setScaleY(0.6f);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700)
                .setInterpolator(new OvershootInterpolator());

        for (View text : new View[]{name, tagline}) {
            text.setAlpha(0f);
            text.setTranslationY(40f);
            text.animate().alpha(1f).translationY(0f).setStartDelay(350).setDuration(500);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(this::openNextScreen, SPLASH_TIME);
    }

    /** If the user leaves during the splash, do not open a screen behind their back. */
    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacksAndMessages(null);
    }

    private void openNextScreen() {
        boolean loggedIn = FirebaseHelper.currentUser() != null;
        startActivity(new Intent(this, loggedIn ? MainActivity.class : LoginActivity.class));
        finish();
    }
}
