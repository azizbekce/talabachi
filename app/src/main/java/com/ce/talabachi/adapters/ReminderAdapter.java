package com.ce.talabachi.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ce.talabachi.R;
import com.ce.talabachi.databinding.ItemReminderBinding;
import com.ce.talabachi.models.Reminder;
import com.ce.talabachi.utils.DateUtils;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private final List<Reminder> reminderList;
    private final OnReminderDeleteListener deleteListener;

    // O'chirish tugmasi bosilganda Fragmentga xabar berish uchun interfeys
    public interface OnReminderDeleteListener {
        void onDelete(Reminder reminder);
    }

    public ReminderAdapter(List<Reminder> reminderList, OnReminderDeleteListener deleteListener) {
        this.reminderList = reminderList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReminderBinding binding = ItemReminderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReminderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        Reminder reminder = reminderList.get(position);

        var context = holder.itemView.getContext();

        // Ma'lumotlarni o'rnatish
        holder.binding.tvReminderSubject.setText(reminder.subject);
        holder.binding.tvReminderNote.setText(context.getString(R.string.comm) + " " + reminder.note);

        // Millisekundni "31 Yanvar, 21:00" formatiga o'tkazish
        holder.binding.tvReminderDatetime.setText(DateUtils.formatDateTime(reminder.dateTimeMillis));

        // O'chirish tugmasi logikasi
        holder.binding.btnDeleteReminder.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(reminder);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reminderList.size();
    }

    static class ReminderViewHolder extends RecyclerView.ViewHolder {
        final ItemReminderBinding binding;

        public ReminderViewHolder(ItemReminderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}