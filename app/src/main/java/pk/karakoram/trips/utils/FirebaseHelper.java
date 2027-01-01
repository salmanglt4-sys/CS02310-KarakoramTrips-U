package pk.karakoram.trips.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

/** The one place that knows where our data lives in Firebase. */
public class FirebaseHelper {

    /** One shared copy. Calling getInstance() again would forget the emulator address. */
    private static final FirebaseDatabase DATABASE = FirebaseDatabase.getInstance();

    /** Sends all Firebase traffic to the emulators running on a PC. For testing only. */
    public static void useEmulators(String host) {
        FirebaseAuth.getInstance().useEmulator(host, 9099);
        FirebaseFirestore.getInstance().useEmulator(host, 8080);
        DATABASE.useEmulator(host, 9000);
    }

    public static FirebaseUser currentUser() {
        return FirebaseAuth.getInstance().getCurrentUser();
    }

    /** Firestore: users/{uid} */
    public static DocumentReference profile() {
        return FirebaseFirestore.getInstance().collection("users").document(currentUser().getUid());
    }

    /** Firestore: users/{uid}/trips */
    public static CollectionReference trips() {
        return profile().collection("trips");
    }

    /** Realtime Database: notices */
    public static DatabaseReference notices() {
        return DATABASE.getReference("notices");
    }
}
