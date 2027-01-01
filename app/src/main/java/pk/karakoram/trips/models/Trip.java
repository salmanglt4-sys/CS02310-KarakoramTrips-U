package pk.karakoram.trips.models;

import android.content.Intent;

import com.google.firebase.firestore.Exclude;

/** One planned trip. Saved in Firestore at users/{uid}/trips/{tripId}. */
public class Trip {

    public static final String PLANNED = "Planned";
    public static final String ONGOING = "Ongoing";
    public static final String COMPLETED = "Completed";

    private String id;
    private String title;
    private String destination;
    private String notes;
    private String startDate; // yyyy-MM-dd, so sorting the text also sorts the dates
    private String endDate;
    private int travellers;
    private double budget;
    private String status;

    /** Firestore needs an empty constructor to turn a document back into an object. */
    public Trip() {
    }

    public Trip(String title, String destination, String notes, String startDate,
                String endDate, int travellers, double budget, String status) {
        this.title = title;
        this.destination = destination;
        this.notes = notes;
        this.startDate = startDate;
        this.endDate = endDate;
        this.travellers = travellers;
        this.budget = budget;
        this.status = status;
    }

    /** Puts every field into an Intent, so the next screen can show the trip at once. */
    public void putInto(Intent intent) {
        intent.putExtra("id", id);
        intent.putExtra("title", title);
        intent.putExtra("destination", destination);
        intent.putExtra("notes", notes);
        intent.putExtra("startDate", startDate);
        intent.putExtra("endDate", endDate);
        intent.putExtra("travellers", travellers);
        intent.putExtra("budget", budget);
        intent.putExtra("status", status);
    }

    /** The opposite of putInto(). */
    public static Trip fromIntent(Intent intent) {
        Trip trip = new Trip(
                intent.getStringExtra("title"),
                intent.getStringExtra("destination"),
                intent.getStringExtra("notes"),
                intent.getStringExtra("startDate"),
                intent.getStringExtra("endDate"),
                intent.getIntExtra("travellers", 1),
                intent.getDoubleExtra("budget", 0),
                intent.getStringExtra("status"));
        trip.setId(intent.getStringExtra("id"));
        return trip;
    }

    /** The id is the document's name, so it is not stored again inside the document. */
    @Exclude
    public String getId() { return id; }
    @Exclude
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public int getTravellers() { return travellers; }
    public void setTravellers(int travellers) { this.travellers = travellers; }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
