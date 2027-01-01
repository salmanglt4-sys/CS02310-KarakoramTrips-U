package pk.karakoram.trips;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;

import pk.karakoram.trips.models.UserProfile;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

/** Edits the profile document in Firestore. */
public class EditProfileActivity extends AppCompatActivity {

    private TextInputLayout layoutName, layoutPhone;
    private EditText etName, etPhone, etCity;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutName = findViewById(R.id.layoutName);
        layoutPhone = findViewById(R.id.layoutPhone);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etCity = findViewById(R.id.etCity);
        btnSave = findViewById(R.id.btnSave);

        if (savedInstanceState == null) {
            etName.setText(getIntent().getStringExtra("name"));
            etPhone.setText(getIntent().getStringExtra("phone"));
            etCity.setText(getIntent().getStringExtra("city"));
        }
        UiUtils.clearErrorsOnEdit(layoutName, layoutPhone);
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String city = etCity.getText().toString().trim();

        boolean nameOk = !name.isEmpty();
        boolean phoneOk = Validator.isValidPhone(phone);
        layoutName.setError(nameOk ? null : getString(R.string.error_name));
        layoutPhone.setError(phoneOk ? null : getString(R.string.error_phone));
        if (!nameOk || !phoneOk || !UiUtils.checkOnline(this)) {
            return;
        }

        btnSave.setEnabled(false);
        String email = FirebaseHelper.currentUser().getEmail();
        FirebaseHelper.profile().set(new UserProfile(name, email, phone, city))
                .addOnSuccessListener(unused -> {
                    UiUtils.toast(this, R.string.profile_updated);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    UiUtils.toast(this, R.string.error_general);
                });
    }
}
