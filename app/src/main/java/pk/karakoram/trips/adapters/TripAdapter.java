package pk.karakoram.trips.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import pk.karakoram.trips.R;
import pk.karakoram.trips.models.Trip;
import pk.karakoram.trips.utils.UiUtils;
import pk.karakoram.trips.utils.Validator;

/** Turns the list of trips into cards for the RecyclerView. */
public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    public interface OnTripClickListener {
        void onTripClick(Trip trip);
    }

    private final ArrayList<Trip> trips = new ArrayList<>();
    private final OnTripClickListener listener;

    public TripAdapter(OnTripClickListener listener) {
        this.listener = listener;
    }

    public void setTrips(ArrayList<Trip> newTrips) {
        trips.clear();
        trips.addAll(newTrips);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = trips.get(position);
        holder.tvTitle.setText(trip.getTitle());
        holder.tvDestination.setText(trip.getDestination());
        holder.tvStatus.setText(trip.getStatus());
        holder.tvDates.setText(holder.itemView.getContext().getString(R.string.date_range,
                Validator.displayDate(trip.getStartDate()), Validator.displayDate(trip.getEndDate())));
        holder.tvBudget.setText(Validator.displayBudget(trip.getBudget()));
        UiUtils.loadPhoto(holder.imgTrip, trip.getDestination());
        holder.itemView.setOnClickListener(v -> listener.onTripClick(trip));
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    /** Keeps the views of one card, so findViewById runs once per card and not on every scroll. */
    static class TripViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgTrip;
        final TextView tvTitle, tvDestination, tvStatus, tvDates, tvBudget;

        TripViewHolder(View view) {
            super(view);
            imgTrip = view.findViewById(R.id.imgTrip);
            tvTitle = view.findViewById(R.id.tvTitle);
            tvDestination = view.findViewById(R.id.tvDestination);
            tvStatus = view.findViewById(R.id.tvStatus);
            tvDates = view.findViewById(R.id.tvDates);
            tvBudget = view.findViewById(R.id.tvBudget);
        }
    }
}
