package pk.karakoram.trips.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;

import pk.karakoram.trips.EditProfileActivity;
import pk.karakoram.trips.LoginActivity;
import pk.karakoram.trips.R;
import pk.karakoram.trips.models.UserProfile;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.PrefsManager;
import pk.karakoram.trips.utils.UiUtils;

/** Profile from Firestore, dark mode setting from SharedPreferences, and logout. */
public class ProfileFragment extends Fragment {

    private UserProfile profile = new UserProfile("", "", "", "");

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        profile.setEmail(FirebaseHelper.currentUser().getEmail());
        showProfile(view);

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            intent.putExtra("name", profile.getName());
            intent.putExtra("phone", profile.getPhone());
            intent.putExtra("city", profile.getCity());
            startActivity(intent);
        });
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        PrefsManager prefs = new PrefsManager(requireContext());
        MaterialSwitch switchDark = view.findViewById(R.id.switchDark);
        switchDark.setChecked(prefs.isDarkMode());
        switchDark.setOnClickListener(v -> {
            boolean dark = switchDark.isChecked();
            prefs.setDarkMode(dark);
            AppCompatDelegate.setDefaultNightMode(dark
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });
    }

    /** Reload when we come back from the edit screen. */
    @Override
    public void onResume() {
        super.onResume();
        FirebaseHelper.profile().get()
                .addOnSuccessListener(this::updateFrom)
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        UiUtils.toast(getContext(), R.string.error_load);
                    }
                });
    }

    private void updateFrom(DocumentSnapshot document) {
        if (getView() == null) { // the user has left this tab
            return;
        }
        try {
            UserProfile saved = document.toObject(UserProfile.class);
            if (saved != null) {
                profile = saved;
                showProfile(getView());
            }
        } catch (RuntimeException e) {
            UiUtils.toast(requireContext(), R.string.error_load);
        }
    }

    private void showProfile(View view) {
        setText(view, R.id.tvName, profile.getName(), R.string.default_name);
        setText(view, R.id.tvEmail, profile.getEmail(), R.string.not_set);
        setText(view, R.id.tvPhone, profile.getPhone(), R.string.not_set);
        setText(view, R.id.tvCity, profile.getCity(), R.string.not_set);
    }

    private void setText(View view, int id, String value, int whenEmpty) {
        TextView textView = view.findViewById(id);
        textView.setText(value == null || value.isEmpty() ? getString(whenEmpty) : value);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.logout, (dialog, which) -> logout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        UiUtils.toast(requireContext(), R.string.logout_done);
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        // Clears the old screens, so Back cannot return to a logged-out Home.
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
