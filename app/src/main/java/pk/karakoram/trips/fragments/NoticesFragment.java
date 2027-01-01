package pk.karakoram.trips.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

import pk.karakoram.trips.R;
import pk.karakoram.trips.adapters.NoticeAdapter;
import pk.karakoram.trips.models.Notice;
import pk.karakoram.trips.utils.FirebaseHelper;
import pk.karakoram.trips.utils.UiUtils;

/** Road and travel notices shared by all users, live from the Realtime Database. */
public class NoticesFragment extends Fragment implements ValueEventListener {

    private final Query latest = FirebaseHelper.notices().orderByChild("time").limitToLast(50);
    private NoticeAdapter adapter;
    private EditText etNotice;
    private View btnSend, tvEmpty, progress;
    private String myName;

    public NoticesFragment() {
        super(R.layout.fragment_notices);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        etNotice = view.findViewById(R.id.etNotice);
        btnSend = view.findViewById(R.id.btnSend);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);

        adapter = new NoticeAdapter(FirebaseHelper.currentUser().getUid(), this::confirmDelete);
        RecyclerView recyclerNotices = view.findViewById(R.id.recyclerNotices);
        recyclerNotices.setAdapter(adapter);
        btnSend.setOnClickListener(v -> send());

        myName = getString(R.string.default_name);
        FirebaseHelper.profile().get().addOnSuccessListener(document -> {
            String name = document.getString("name");
            if (name != null) {
                myName = name;
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        latest.addValueEventListener(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        latest.removeEventListener(this);
    }

    /** Called now, and again whenever anyone adds or deletes a notice. */
    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        ArrayList<Notice> notices = new ArrayList<>();
        for (DataSnapshot child : snapshot.getChildren()) {
            try {
                Notice notice = child.getValue(Notice.class);
                notice.setId(child.getKey());
                notices.add(0, notice); // newest first
            } catch (DatabaseException e) { // skip a damaged notice, keep the rest
                UiUtils.toast(requireContext(), R.string.error_load);
            }
        }
        progress.setVisibility(View.GONE);
        tvEmpty.setVisibility(notices.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.setNotices(notices);
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        progress.setVisibility(View.GONE);
        if (getContext() != null) {
            UiUtils.toast(getContext(), R.string.error_load);
        }
    }

    private void send() {
        String message = etNotice.getText().toString().trim();
        if (message.isEmpty()) {
            UiUtils.toast(requireContext(), R.string.error_notice);
            return;
        }
        if (!UiUtils.checkOnline(requireContext())) {
            return;
        }
        btnSend.setEnabled(false);
        Notice notice = new Notice(message, FirebaseHelper.currentUser().getUid(), myName,
                System.currentTimeMillis());
        FirebaseHelper.notices().push().setValue(notice).addOnCompleteListener(task -> {
            if (getContext() == null) { // the user has left this tab
                return;
            }
            btnSend.setEnabled(true);
            if (task.isSuccessful()) {
                etNotice.setText("");
            }
            UiUtils.toast(getContext(), task.isSuccessful() ? R.string.notice_posted : R.string.error_general);
        });
    }

    private void confirmDelete(Notice notice) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_notice_title)
                .setMessage(notice.getMessage())
                .setPositiveButton(R.string.delete, (dialog, which) -> delete(notice))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void delete(Notice notice) {
        if (!UiUtils.checkOnline(requireContext())) {
            return;
        }
        FirebaseHelper.notices().child(notice.getId()).removeValue().addOnCompleteListener(task -> {
            if (getContext() != null) {
                UiUtils.toast(getContext(), task.isSuccessful() ? R.string.notice_deleted : R.string.error_general);
            }
        });
    }
}
