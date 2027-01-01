package pk.karakoram.trips;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

import pk.karakoram.trips.utils.PrefsManager;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout layoutEmail, layoutPassword;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = new PrefsManager(this);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        etEmail.setText(prefs.getLastEmail());
        UiUtils.clearErrorsOnEdit(layoutEmail, layoutPassword);

        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.tvForgot).setOnClickListener(v -> resetPassword());
        findViewById(R.id.tvSignUp).setOnClickListener(v -> {
            // Take the typed email along, so the user does not type it twice.
            Intent intent = new Intent(this, SignUpActivity.class);
            intent.putExtra("email", etEmail.getText().toString().trim());
            startActivity(intent);
        });
    }

    private boolean checkEmail(String email) {
        boolean valid = Validator.isValidEmail(email);
        layoutEmail.setError(valid ? null : getString(R.string.error_email));
        return valid;
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        boolean emailOk = checkEmail(email);
        boolean passwordOk = Validator.isValidPassword(password);
        layoutPassword.setError(passwordOk ? null : getString(R.string.error_password));
        if (!emailOk || !passwordOk || !UiUtils.checkOnline(this)) {
            return;
        }

        btnLogin.setEnabled(false);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    prefs.setLastEmail(email);
                    UiUtils.toast(this, R.string.login_done);
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    boolean wrongDetails = e instanceof FirebaseAuthInvalidCredentialsException
                            || e instanceof FirebaseAuthInvalidUserException;
                    UiUtils.toast(this, wrongDetails ? R.string.error_login : R.string.error_general);
                });
    }

    private void resetPassword() {
        String email = etEmail.getText().toString().trim();
        if (!checkEmail(email) || !UiUtils.checkOnline(this)) {
            return;
        }
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> UiUtils.toast(this, R.string.reset_sent))
                .addOnFailureListener(e -> UiUtils.toast(this, R.string.error_general));
    }
}
