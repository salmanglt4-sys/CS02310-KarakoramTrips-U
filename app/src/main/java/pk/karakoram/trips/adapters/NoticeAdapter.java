package pk.karakoram.trips.adapters;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import pk.karakoram.trips.R;
import pk.karakoram.trips.models.Notice;

/** Shows the travel notices. Only your own notices have a delete button. */
public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(Notice notice);
    }

    private final ArrayList<Notice> notices = new ArrayList<>();
    private final String myId;
    private final OnDeleteClickListener listener;

    public NoticeAdapter(String myId, OnDeleteClickListener listener) {
        this.myId = myId;
        this.listener = listener;
    }

    public void setNotices(ArrayList<Notice> newNotices) {
        notices.clear();
        notices.addAll(newNotices);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Notice notice = notices.get(position);
        holder.tvMessage.setText(notice.getMessage());
        CharSequence when = DateUtils.getRelativeTimeSpanString(notice.getTime(),
                System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        holder.tvAuthor.setText(holder.itemView.getContext()
                .getString(R.string.notice_author, notice.getAuthorName(), when));
        boolean mine = myId.equals(notice.getAuthorId());
        holder.btnDelete.setVisibility(mine ? View.VISIBLE : View.GONE);
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(notice));
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    static class NoticeViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMessage, tvAuthor;
        final View btnDelete;

        NoticeViewHolder(View view) {
            super(view);
            tvMessage = view.findViewById(R.id.tvMessage);
            tvAuthor = view.findViewById(R.id.tvAuthor);
            btnDelete = view.findViewById(R.id.btnDelete);
        }
    }
}
