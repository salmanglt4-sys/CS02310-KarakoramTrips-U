package pk.karakoram.trips.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

import pk.karakoram.trips.R;
import pk.karakoram.trips.models.Destination;
import pk.karakoram.trips.utils.UiUtils;

/** Rows for the ListView on the "Choose a place" screen. */
public class DestinationListAdapter extends ArrayAdapter<Destination> {

    public DestinationListAdapter(Context context, ArrayList<Destination> places) {
        super(context, 0, places);
    }

    @NonNull
    @Override
    public View getView(int position, View row, @NonNull ViewGroup parent) {
        if (row == null) { // no old row to reuse, so make a new one
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_destination, parent, false);
        }
        Destination place = getItem(position);
        TextView tvName = row.findViewById(R.id.tvName);
        TextView tvSummary = row.findViewById(R.id.tvSummary);
        tvName.setText(place.getName());
        tvSummary.setText(place.getSummary());
        UiUtils.loadPhoto(row.findViewById(R.id.imgPlace), place.getName());
        return row;
    }
}
