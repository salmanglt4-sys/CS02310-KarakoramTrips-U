package pk.karakoram.trips.models;

import com.google.firebase.database.Exclude;

/** A short travel notice every user can see. Saved in the Realtime Database at notices/{id}. */
public class Notice {

    private String id;
    private String message;
    private String authorId;
    private String authorName;
    private long time;

    public Notice() {
    }

    public Notice(String message, String authorId, String authorName, long time) {
        this.message = message;
        this.authorId = authorId;
        this.authorName = authorName;
        this.time = time;
    }

    @Exclude
    public String getId() { return id; }
    @Exclude
    public void setId(String id) { this.id = id; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}
