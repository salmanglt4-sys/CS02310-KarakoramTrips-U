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
import pk.karakoram.trips.models.Destination;
import pk.karakoram.trips.utils.UiUtils;

/** The sideways row of place photos on the Home screen. */
public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    public interface OnPlaceClickListener {
        void onPlaceClick(Destination place);
    }

    private final ArrayList<Destination> places;
    private final OnPlaceClickListener listener;

    public PlaceAdapter(ArrayList<Destination> places, OnPlaceClickListener listener) {
        this.places = places;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        Destination place = places.get(position);
        holder.tvName.setText(place.getName());
        UiUtils.loadPhoto(holder.imgPlace, place.getName());
        holder.itemView.setOnClickListener(v -> listener.onPlaceClick(place));
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgPlace;
        final TextView tvName;

        PlaceViewHolder(View view) {
            super(view);
            imgPlace = view.findViewById(R.id.imgPlace);
            tvName = view.findViewById(R.id.tvName);
        }
    }
}
