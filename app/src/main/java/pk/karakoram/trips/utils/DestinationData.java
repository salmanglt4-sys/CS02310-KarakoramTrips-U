package pk.karakoram.trips.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import pk.karakoram.trips.models.Destination;

/** The built-in list of places. Photo credits are in README.md. */
public class DestinationData {

    private static final String PHOTOS = "https://thumb.wikimedia.org/wikipedia/commons/thumb/";

    private static final ArrayList<Destination> LIST = new ArrayList<>();
    private static final HashMap<String, Destination> BY_NAME = new HashMap<>();

    static {
        add("Hunza Valley", "Terraced fields and forts below Rakaposhi",
                "d/dc/Hunza_Valley_HDR.jpg/960px-Hunza_Valley_HDR.jpg");
        add("Attabad Lake", "Turquoise lake formed by the 2010 landslide",
                "5/52/Attabad.jpg/960px-Attabad.jpg");
        add("Fairy Meadows", "Pine meadow facing Nanga Parbat",
                "2/29/Nanga_Parbat_The_Killer_Mountain.jpg/960px-Nanga_Parbat_The_Killer_Mountain.jpg");
        add("Naltar Valley", "Forest and coloured lakes near Gilgit",
                "c/c1/Naltar_lake_in_Autumn%2C_Gilgit.JPG/960px-Naltar_lake_in_Autumn%2C_Gilgit.JPG");
        add("Deosai", "High plains, home of the Himalayan brown bear",
                "7/7b/Deosai_pic_hd.jpg/960px-Deosai_pic_hd.jpg");
        add("Khunjerab Pass", "The border crossing between Pakistan and China",
                "0/0a/China_Border%2C_Pakistan.jpg/960px-China_Border%2C_Pakistan.jpg");
        add("Passu", "The sharp Passu Cones beside the Karakoram Highway",
                "e/e5/Pasu_cones.jpg/960px-Pasu_cones.jpg");
        add("Khaplu", "Old palace town on the Shyok River",
                "b/b4/View_of_main_entrance_of_Khaplu_Palace.jpg/960px-View_of_main_entrance_of_Khaplu_Palace.jpg");
    }

    private static void add(String name, String summary, String photo) {
        Destination destination = new Destination(name, summary, PHOTOS + photo);
        LIST.add(destination);
        BY_NAME.put(name.toLowerCase(Locale.ROOT), destination);
    }

    public static ArrayList<Destination> getAll() {
        return LIST;
    }

    /** Returns the photo link for a place, or null when the user typed a place we do not know. */
    public static String getImageUrl(String name) {
        if (name == null) {
            return null;
        }
        Destination destination = BY_NAME.get(name.trim().toLowerCase(Locale.ROOT));
        return destination == null ? null : destination.getImageUrl();
    }
}
