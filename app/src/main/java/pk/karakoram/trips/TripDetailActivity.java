package pk.karakoram.trips;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.DocumentSnapshot;

import pk.karakoram.trips.models.Trip;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

/** Shows one trip, with Edit and Delete. */
public class TripDetailActivity extends AppCompatActivity {

    private Trip trip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        trip = Trip.fromIntent(getIntent());
        showTrip();

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTripActivity.class);
            trip.putInto(intent);
            startActivity(intent);
        });
        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    /** Runs when we come back from the edit screen, so the new values appear. */
    @Override
    protected void onResume() {
        super.onResume();
        FirebaseHelper.trips().document(trip.getId()).get()
                .addOnSuccessListener(this::updateFrom)
                .addOnFailureListener(e -> UiUtils.toast(this, R.string.error_load));
    }

    private void updateFrom(DocumentSnapshot document) {
        try {
            Trip latest = document.toObject(Trip.class);
            if (latest != null) {
                latest.setId(document.getId());
                trip = latest;
                showTrip();
            }
        } catch (RuntimeException e) { // the document has a field of the wrong type
            UiUtils.toast(this, R.string.error_load);
        }
    }

    private void showTrip() {
        UiUtils.loadPhoto(findViewById(R.id.imgTrip), trip.getDestination());
        setText(R.id.tvTitle, trip.getTitle());
        setText(R.id.tvDestination, trip.getDestination());
        setText(R.id.tvStatus, trip.getStatus());
        setText(R.id.tvDates, getString(R.string.date_range,
                Validator.displayDate(trip.getStartDate()), Validator.displayDate(trip.getEndDate())));
        setText(R.id.tvTravellers, String.valueOf(trip.getTravellers()));
        setText(R.id.tvBudget, Validator.displayBudget(trip.getBudget()));
        boolean hasNotes = trip.getNotes() != null && !trip.getNotes().isEmpty();
        setText(R.id.tvNotes, hasNotes ? trip.getNotes() : getString(R.string.no_notes));
    }

    private void setText(int viewId, String text) {
        TextView view = findViewById(viewId);
        view.setText(text);
    }

    private void confirmDelete() {
        AlertDialog.Builder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, trip.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteTrip())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteTrip() {
        if (!UiUtils.checkOnline(this)) {
            return;
        }
        FirebaseHelper.trips().document(trip.getId()).delete()
                .addOnSuccessListener(unused -> {
                    UiUtils.toast(this, R.string.trip_deleted);
                    finish();
                })
                .addOnFailureListener(e -> UiUtils.toast(this, R.string.error_general));
    }
}
