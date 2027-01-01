package pk.karakoram.trips.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputLayout;

import pk.karakoram.trips.R;

/** Small helpers used by several screens. */
public class UiUtils {

    public static void toast(Context context, int message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /** Removes a field's error message as soon as the user changes that field. */
    public static void clearErrorsOnEdit(TextInputLayout... layouts) {
        for (TextInputLayout layout : layouts) {
            layout.getEditText().addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) { }

                @Override
                public void afterTextChanged(Editable s) {
                    layout.setError(null);
                }
            });
        }
    }

    /** Shows the online photo of a place. Falls back to a local picture. */
    public static void loadPhoto(ImageView view, String destination) {
        Glide.with(view)
                .load(DestinationData.getImageUrl(destination))
                .placeholder(R.drawable.img_mountains)
                .error(R.drawable.img_mountains)
                .fallback(R.drawable.img_mountains)
                .centerCrop()
                .into(view);
    }

    /**
     * Firebase waits silently when the phone is offline, so we check first
     * and tell the user. Returns true when it is fine to continue.
     */
    public static boolean checkOnline(Context context) {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        NetworkCapabilities network = manager.getNetworkCapabilities(manager.getActiveNetwork());
        boolean online = network != null
                && network.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        if (!online) {
            toast(context, R.string.error_offline);
        }
        return online;
    }
}
