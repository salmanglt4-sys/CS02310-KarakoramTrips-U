package pk.karakoram.trips;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

import pk.karakoram.trips.models.UserProfile;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.PrefsManager;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

public class SignUpActivity extends AppCompatActivity {

    private TextInputLayout layoutName, layoutEmail, layoutPassword, layoutConfirm;
    private EditText etName, etEmail, etPassword, etConfirm;
    private Button btnSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        layoutName = findViewById(R.id.layoutName);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnSignUp = findViewById(R.id.btnSignUp);

        if (savedInstanceState == null) {
            etEmail.setText(getIntent().getStringExtra("email"));
        }

        UiUtils.clearErrorsOnEdit(layoutName, layoutEmail, layoutPassword, layoutConfirm);
        btnSignUp.setOnClickListener(v -> signUp());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private void signUp() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        boolean nameOk = !name.isEmpty();
        boolean emailOk = Validator.isValidEmail(email);
        boolean passwordOk = Validator.isValidPassword(password);
        boolean confirmOk = password.equals(confirm);
        layoutName.setError(nameOk ? null : getString(R.string.error_name));
        layoutEmail.setError(emailOk ? null : getString(R.string.error_email));
        layoutPassword.setError(passwordOk ? null : getString(R.string.error_password));
        layoutConfirm.setError(confirmOk ? null : getString(R.string.error_confirm));
        if (!nameOk || !emailOk || !passwordOk || !confirmOk || !UiUtils.checkOnline(this)) {
            return;
        }

        btnSignUp.setEnabled(false);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> saveProfile(new UserProfile(name, email, "", "")))
                .addOnFailureListener(e -> {
                    btnSignUp.setEnabled(true);
                    if (e instanceof FirebaseAuthUserCollisionException) {
                        layoutEmail.setError(getString(R.string.error_email_used));
                    } else {
                        UiUtils.toast(this, R.string.error_general);
                    }
                });
    }

    /** The account now exists. Save the profile details in Firestore, then open the app. */
    private void saveProfile(UserProfile profile) {
        new PrefsManager(this).setLastEmail(profile.getEmail());
        FirebaseHelper.profile().set(profile).addOnCompleteListener(task -> {
            // If only the profile failed, the user can still add it from Edit profile.
            UiUtils.toast(this, task.isSuccessful() ? R.string.signup_done : R.string.error_profile_later);
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
