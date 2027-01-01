package pk.karakoram.trips;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

import pk.karakoram.trips.adapters.DestinationListAdapter;
import pk.karakoram.trips.models.Destination;
import pk.karakoram.trips.utils.DestinationData;

/** A ListView of places. Sends the tapped place back to the trip form. */
public class DestinationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destinations);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ArrayList<Destination> places = DestinationData.getAll();
        ListView listView = findViewById(R.id.listDestinations);
        listView.setAdapter(new DestinationListAdapter(this, places));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent result = new Intent();
            result.putExtra("destination", places.get(position).getName());
            setResult(RESULT_OK, result);
            finish();
        });
    }
}
