package pk.karakoram.trips;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;

import pk.karakoram.trips.models.Trip;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

/** One form for two jobs: with a trip id in the Intent it edits, without one it adds. */
public class AddEditTripActivity extends AppCompatActivity {

    private TextInputLayout layoutTitle, layoutDestination, layoutStart, layoutEnd,
            layoutTravellers, layoutBudget;
    private EditText etTitle, etDestination, etStart, etEnd, etTravellers, etBudget, etNotes;
    private ChipGroup groupStatus;
    private Button btnSave;

    private String tripId;         // null when adding
    private String startDate = ""; // yyyy-MM-dd
    private String endDate = "";

    /** Opens the list of places and waits for the one the user taps. */
    private final ActivityResultLauncher<Intent> pickDestination = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    etDestination.setText(result.getData().getStringExtra("destination"));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_trip);
        findViews();

        tripId = getIntent().getStringExtra("id");
        boolean editing = tripId != null;

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(editing ? R.string.edit_trip : R.string.add_trip);
        toolbar.setNavigationOnClickListener(v -> finish());
        btnSave.setText(editing ? R.string.save_changes : R.string.save_trip);

        if (savedInstanceState != null) { // screen rotated: Android restores the text fields itself
            startDate = savedInstanceState.getString("startDate", "");
            endDate = savedInstanceState.getString("endDate", "");
        } else if (editing) {
            fillForm(Trip.fromIntent(getIntent()));
        } else {
            etDestination.setText(getIntent().getStringExtra("destination"));
        }

        UiUtils.clearErrorsOnEdit(layoutTitle, layoutDestination, layoutStart, layoutEnd,
                layoutTravellers, layoutBudget);
        layoutDestination.setEndIconOnClickListener(v ->
                pickDestination.launch(new Intent(this, DestinationsActivity.class)));
        etStart.setOnClickListener(v -> pickDate(true));
        etEnd.setOnClickListener(v -> pickDate(false));
        btnSave.setOnClickListener(v -> save());
    }

    private void findViews() {
        layoutTitle = findViewById(R.id.layoutTitle);
        layoutDestination = findViewById(R.id.layoutDestination);
        layoutStart = findViewById(R.id.layoutStart);
        layoutEnd = findViewById(R.id.layoutEnd);
        layoutTravellers = findViewById(R.id.layoutTravellers);
        layoutBudget = findViewById(R.id.layoutBudget);
        etTitle = findViewById(R.id.etTitle);
        etDestination = findViewById(R.id.etDestination);
        etStart = findViewById(R.id.etStart);
        etEnd = findViewById(R.id.etEnd);
        etTravellers = findViewById(R.id.etTravellers);
        etBudget = findViewById(R.id.etBudget);
        etNotes = findViewById(R.id.etNotes);
        groupStatus = findViewById(R.id.groupStatus);
        btnSave = findViewById(R.id.btnSave);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("startDate", startDate);
        outState.putString("endDate", endDate);
    }

    private void fillForm(Trip trip) {
        etTitle.setText(trip.getTitle());
        etDestination.setText(trip.getDestination());
        startDate = trip.getStartDate();
        endDate = trip.getEndDate();
        etStart.setText(Validator.displayDate(startDate));
        etEnd.setText(Validator.displayDate(endDate));
        etTravellers.setText(String.valueOf(trip.getTravellers()));
        etBudget.setText(String.valueOf((long) trip.getBudget()));
        etNotes.setText(trip.getNotes());
        if (Trip.ONGOING.equals(trip.getStatus())) {
            groupStatus.check(R.id.chipOngoing);
        } else if (Trip.COMPLETED.equals(trip.getStatus())) {
            groupStatus.check(R.id.chipCompleted);
        }
    }

    private void pickDate(boolean isStart) {
        String current = isStart || endDate.isEmpty() ? startDate : endDate;
        LocalDate date = current.isEmpty() ? LocalDate.now() : LocalDate.parse(current);

        // DatePickerDialog counts months from 0, LocalDate counts from 1.
        new DatePickerDialog(this, (picker, year, month, day) -> {
            String picked = LocalDate.of(year, month + 1, day).toString();
            if (isStart) {
                startDate = picked;
                etStart.setText(Validator.displayDate(picked));
            } else {
                endDate = picked;
                etEnd.setText(Validator.displayDate(picked));
            }
        }, date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth()).show();
    }

    private String selectedStatus() {
        int checked = groupStatus.getCheckedChipId();
        if (checked == R.id.chipOngoing) {
            return Trip.ONGOING;
        } else if (checked == R.id.chipCompleted) {
            return Trip.COMPLETED;
        }
        return Trip.PLANNED;
    }

    /** Shows or clears the error under a field, and passes the result on. */
    private boolean check(TextInputLayout layout, boolean valid, int message) {
        layout.setError(valid ? null : getString(message));
        return valid;
    }

    private void save() {
        String title = etTitle.getText().toString().trim();
        String destination = etDestination.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        int travellers = Validator.parseTravellers(etTravellers.getText().toString());
        double budget = Validator.parseBudget(etBudget.getText().toString());

        // A single & runs every check, so all the errors show at the same time.
        boolean valid = check(layoutTitle, !title.isEmpty(), R.string.error_title)
                & check(layoutDestination, !destination.isEmpty(), R.string.error_destination)
                & check(layoutStart, !startDate.isEmpty(), R.string.error_start)
                & check(layoutEnd, Validator.isValidRange(startDate, endDate), R.string.error_end)
                & check(layoutTravellers, travellers != -1, R.string.error_travellers)
                & check(layoutBudget, budget != -1, R.string.error_budget);
        if (!valid) {
            UiUtils.toast(this, R.string.error_form);
            return;
        }
        if (!UiUtils.checkOnline(this)) {
            return;
        }

        Trip trip = new Trip(title, destination, notes, startDate, endDate,
                travellers, budget, selectedStatus());
        btnSave.setEnabled(false);

        Task<?> task = tripId == null
                ? FirebaseHelper.trips().add(trip)                    // Create
                : FirebaseHelper.trips().document(tripId).set(trip);  // Update
        task.addOnSuccessListener(result -> {
            UiUtils.toast(this, tripId == null ? R.string.trip_added : R.string.trip_updated);
            finish();
        }).addOnFailureListener(e -> {
            btnSave.setEnabled(true);
            UiUtils.toast(this, R.string.error_general);
        });
    }
}
