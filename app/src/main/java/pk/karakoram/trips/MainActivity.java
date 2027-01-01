package pk.karakoram.trips;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import pk.karakoram.trips.fragments.HomeFragment;
import pk.karakoram.trips.fragments.NoticesFragment;
import pk.karakoram.trips.fragments.ProfileFragment;
import pk.karakoram.trips.fragments.TripsFragment;

/** Holds the bottom navigation bar and swaps the four fragments above it. */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            showFragment(createFragment(item.getItemId()));
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> { }); // already open: do nothing

        // After a rotation Android puts the old fragment back by itself.
        if (savedInstanceState == null) {
            showFragment(new HomeFragment());
        }
    }

    private Fragment createFragment(int itemId) {
        if (itemId == R.id.nav_trips) {
            return new TripsFragment();
        } else if (itemId == R.id.nav_notices) {
            return new NoticesFragment();
        } else if (itemId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new HomeFragment();
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    /** Lets the Home fragment open the Trips tab. */
    public void openTripsTab() {
        bottomNav.setSelectedItemId(R.id.nav_trips);
    }
}
