package pk.karakoram.trips.models;

/** A place in Gilgit-Baltistan, with an online photo. */
public class Destination {

    private final String name;
    private final String summary;
    private final String imageUrl;

    public Destination(String name, String summary, String imageUrl) {
        this.name = name;
        this.summary = summary;
        this.imageUrl = imageUrl;
    }

    public String getName() { return name; }
    public String getSummary() { return summary; }
    public String getImageUrl() { return imageUrl; }
}
