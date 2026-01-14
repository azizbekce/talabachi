package com.ce.talabachi;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ce.talabachi.adapters.ReminderAdapter;
import com.ce.talabachi.databinding.DialogAddReminderBinding;
import com.ce.talabachi.databinding.FragmentRemindersBinding;
import com.ce.talabachi.models.Reminder;
import com.ce.talabachi.utils.DatabaseHelper;
import com.ce.talabachi.utils.NotificationHelper;

import java.util.Calendar;
import java.util.List;

public class RemindersFragment extends Fragment {

    private FragmentRemindersBinding binding;
    private DatabaseHelper dbHelper;
    private ReminderAdapter adapter;
    private final Calendar calendar = Calendar.getInstance();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentRemindersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = new DatabaseHelper(requireContext());

        setupRecyclerView();
        loadReminders();

        // FAB tugmasi - yangi eslatma qo'shish
        binding.fabAddReminder.setOnClickListener(v -> showAddReminderDialog());
    }

    private void setupRecyclerView() {
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void loadReminders() {
        List<Reminder> reminders = dbHelper.getAllReminders();

        // Badge-ni yangilash (Eslatmalar ro'yxati o'zgarganda)
        updateMainBadge();

        if (reminders.isEmpty()) {
            binding.tvNoReminders.setVisibility(View.VISIBLE);
            binding.recyclerReminders.setVisibility(View.GONE);
        } else {
            binding.tvNoReminders.setVisibility(View.GONE);
            binding.recyclerReminders.setVisibility(View.VISIBLE);

            adapter = new ReminderAdapter(reminders, reminder -> {
                // Bazadan o'chirish
                dbHelper.deleteReminder(reminder.id);
                // Ro'yxatni va badgeni qayta yuklash
                loadReminders();
                Toast.makeText(requireContext(), R.string.delete_task, Toast.LENGTH_SHORT).show();
            });
            binding.recyclerReminders.setAdapter(adapter);
        }
    }

    private void showAddReminderDialog() {
        DialogAddReminderBinding dBinding = DialogAddReminderBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setView(dBinding.getRoot()).create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dBinding.btnPickDate.setOnClickListener(v -> {
            new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                dBinding.btnPickDate.setText(dayOfMonth + "." + (month + 1) + "." + year);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        dBinding.btnPickTime.setOnClickListener(v -> {
            new TimePickerDialog(requireContext(), (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);
                dBinding.btnPickTime.setText(String.format("%02d:%02d", hourOfDay, minute));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        });

        dBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());

        dBinding.btnSaveReminder.setOnClickListener(v -> {
            String subject = dBinding.etReminderSubject.getText().toString().trim();
            String note = dBinding.etReminderNote.getText().toString().trim();

            if (subject.isEmpty()) {
                dBinding.etReminderSubject.setError(getString(R.string.fill_gap));
                dBinding.etReminderSubject.requestFocus();
                return;
            }

            long targetTime = calendar.getTimeInMillis();
            if (targetTime <= System.currentTimeMillis()) {
                Toast.makeText(requireContext(), getString(R.string.error_past_time), Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Bazaga saqlash
            long id = dbHelper.addReminder(subject, note, targetTime);

            // 2. Bildirishnomalarni rejalashtirish (✅ note qo‘shildi)
            NotificationHelper.scheduleTaskReminders(
                    requireContext(),
                    (int) id,
                    subject,
                    note,
                    targetTime
            );

            // 3. UI va Badge-ni yangilash
            loadReminders();

            dialog.dismiss();
            Toast.makeText(requireContext(), getString(R.string.success_alarm), Toast.LENGTH_SHORT).show();
        });


        dialog.show();
    }

    /**
     * MainActivity'dagi qizil nuqtani yangilash uchun xabar yuboradi
     */
    private void updateMainBadge() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateNotificationBadge();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}