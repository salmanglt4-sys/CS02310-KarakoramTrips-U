package pk.karakoram.trips.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import pk.karakoram.trips.AddEditTripActivity;
import pk.karakoram.trips.R;
import pk.karakoram.trips.TripDetailActivity;
import pk.karakoram.trips.adapters.TripAdapter;
import pk.karakoram.trips.models.Trip;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.PrefsManager;
import pk.karakoram.trips.utils.UiUtils;

/** The main list: live from Firestore, with search, status filter and sort. */
public class TripsFragment extends Fragment {

    private static final String[] SORT_FIELDS =
            {PrefsManager.SORT_DATE, PrefsManager.SORT_TITLE, PrefsManager.SORT_BUDGET};

    private final ArrayList<Trip> allTrips = new ArrayList<>();
    private TripAdapter adapter;
    private ListenerRegistration registration;
    private PrefsManager prefs;
    private EditText etSearch;
    private ChipGroup groupFilter;
    private TextView tvEmpty;
    private View progress;

    public TripsFragment() {
        super(R.layout.fragment_trips);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        prefs = new PrefsManager(requireContext());
        etSearch = view.findViewById(R.id.etSearch);
        groupFilter = view.findViewById(R.id.groupFilter);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);

        adapter = new TripAdapter(trip -> {
            Intent intent = new Intent(requireContext(), TripDetailActivity.class);
            trip.putInto(intent);
            startActivity(intent);
        });
        RecyclerView recyclerTrips = view.findViewById(R.id.recyclerTrips);
        recyclerTrips.setAdapter(adapter);

        view.findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditTripActivity.class)));
        view.findViewById(R.id.btnSort).setOnClickListener(v -> chooseSort());
        groupFilter.setOnCheckedStateChangeListener((group, ids) -> applyFilter());
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });
    }

    /** Listen only while the screen is visible. */
    @Override
    public void onStart() {
        super.onStart();
        startListening();
    }

    @Override
    public void onStop() {
        super.onStop();
        registration.remove();
    }

    /** Firestore calls onTrips() now, and again after every change. */
    private void startListening() {
        if (registration != null) {
            registration.remove();
        }
        registration = FirebaseHelper.trips().orderBy(prefs.getSortField())
                .addSnapshotListener(this::onTrips);
    }

    private void onTrips(QuerySnapshot result, FirebaseFirestoreException error) {
        progress.setVisibility(View.GONE);
        if (error != null) {
            UiUtils.toast(requireContext(), R.string.error_load);
            return;
        }
        allTrips.clear();
        for (DocumentSnapshot document : result) {
            try {
                Trip trip = document.toObject(Trip.class);
                trip.setId(document.getId());
                allTrips.add(trip);
            } catch (RuntimeException e) { // skip a damaged document, keep the rest
                UiUtils.toast(requireContext(), R.string.error_load);
            }
        }
        applyFilter();
    }

    /** Keeps the trips that match both the status chip and the search text. */
    private void applyFilter() {
        String search = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        String status = selectedStatus();

        ArrayList<Trip> matches = new ArrayList<>();
        for (Trip trip : allTrips) {
            boolean statusOk = status == null || status.equals(trip.getStatus());
            boolean searchOk = trip.getTitle().toLowerCase(Locale.ROOT).contains(search)
                    || trip.getDestination().toLowerCase(Locale.ROOT).contains(search);
            if (statusOk && searchOk) {
                matches.add(trip);
            }
        }
        adapter.setTrips(matches);

        boolean loading = progress.getVisibility() == View.VISIBLE;
        tvEmpty.setVisibility(matches.isEmpty() && !loading ? View.VISIBLE : View.GONE);
        tvEmpty.setText(allTrips.isEmpty() ? R.string.trips_empty : R.string.trips_no_match);
    }

    /** null means "All". */
    private String selectedStatus() {
        int checked = groupFilter.getCheckedChipId();
        if (checked == R.id.filterPlanned) {
            return Trip.PLANNED;
        } else if (checked == R.id.filterOngoing) {
            return Trip.ONGOING;
        } else if (checked == R.id.filterCompleted) {
            return Trip.COMPLETED;
        }
        return null;
    }

    private void chooseSort() {
        int current = Arrays.asList(SORT_FIELDS).indexOf(prefs.getSortField());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.sort_by)
                .setSingleChoiceItems(R.array.sort_options, current, (dialog, which) -> {
                    prefs.setSortField(SORT_FIELDS[which]);
                    startListening();
                    dialog.dismiss();
                })
                .show();
    }
}
