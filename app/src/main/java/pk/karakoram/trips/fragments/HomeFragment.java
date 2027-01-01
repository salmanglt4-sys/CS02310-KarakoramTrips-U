package pk.karakoram.trips.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.time.LocalDate;
import java.util.HashMap;

import pk.karakoram.trips.AddEditTripActivity;
import pk.karakoram.trips.MainActivity;
import pk.karakoram.trips.R;
import pk.karakoram.trips.TripDetailActivity;
import pk.karakoram.trips.adapters.PlaceAdapter;
import pk.karakoram.trips.models.Trip;
import pk.karakoram.trips.utils.DestinationData;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

/** Greeting, next trip, trip counts and place ideas. */
public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        view.findViewById(R.id.btnAddTrip).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditTripActivity.class)));
        view.findViewById(R.id.cardCounts).setOnClickListener(v ->
                ((MainActivity) requireActivity()).openTripsTab());

        RecyclerView recyclerPlaces = view.findViewById(R.id.recyclerPlaces);
        recyclerPlaces.setAdapter(new PlaceAdapter(DestinationData.getAll(), place -> {
            Intent intent = new Intent(requireContext(), AddEditTripActivity.class);
            intent.putExtra("destination", place.getName());
            startActivity(intent);
        }));
    }

    /** Runs every time the screen comes back, so a new or edited trip shows up. */
    @Override
    public void onResume() {
        super.onResume();
        // getView() is null if the user has already left this tab when the answer arrives.
        FirebaseHelper.profile().get().addOnSuccessListener(document -> {
            String name = document.getString("name");
            if (getView() != null && name != null) {
                TextView tvGreeting = getView().findViewById(R.id.tvGreeting);
                tvGreeting.setText(getString(R.string.greeting, name));
            }
        });
        FirebaseHelper.trips().orderBy("startDate").get()
                .addOnSuccessListener(result -> {
                    if (getView() != null) {
                        showTrips(getView(), result);
                    }
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        UiUtils.toast(getContext(), R.string.error_load);
                    }
                });
    }

    private void showTrips(View view, QuerySnapshot result) {
        HashMap<String, Integer> counts = new HashMap<>();
        Trip next = null;
        String today = LocalDate.now().toString();

        for (DocumentSnapshot document : result) {
            Trip trip;
            try {
                trip = document.toObject(Trip.class);
            } catch (RuntimeException e) { // skip a damaged document
                continue;
            }
            trip.setId(document.getId());
            counts.merge(trip.getStatus(), 1, Integer::sum);

            // Trips arrive sorted by start date, so the first match is the nearest one.
            boolean upcoming = !Trip.COMPLETED.equals(trip.getStatus())
                    && trip.getEndDate().compareTo(today) >= 0;
            if (next == null && upcoming) {
                next = trip;
            }
        }

        setCount(view, R.id.tvPlanned, counts.get(Trip.PLANNED));
        setCount(view, R.id.tvOngoing, counts.get(Trip.ONGOING));
        setCount(view, R.id.tvCompleted, counts.get(Trip.COMPLETED));
        showNextTrip(view, next);
    }

    private void setCount(View view, int id, Integer count) {
        TextView textView = view.findViewById(id);
        textView.setText(String.valueOf(count == null ? 0 : count));
    }

    private void showNextTrip(View view, Trip next) {
        view.findViewById(R.id.cardNextTrip).setVisibility(next == null ? View.GONE : View.VISIBLE);
        view.findViewById(R.id.tvNoNextTrip).setVisibility(next == null ? View.VISIBLE : View.GONE);
        if (next == null) {
            return;
        }
        TextView tvTitle = view.findViewById(R.id.tvNextTitle);
        TextView tvDates = view.findViewById(R.id.tvNextDates);
        tvTitle.setText(next.getTitle());
        tvDates.setText(getString(R.string.next_trip_info, next.getDestination(),
                Validator.displayDate(next.getStartDate())));
        UiUtils.loadPhoto(view.findViewById(R.id.imgNextTrip), next.getDestination());
        view.findViewById(R.id.cardNextTrip).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), TripDetailActivity.class);
            next.putInto(intent);
            startActivity(intent);
        });
    }
}
