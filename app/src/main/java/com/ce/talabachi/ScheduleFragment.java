package com.ce.talabachi;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ce.talabachi.adapters.ScheduleAdapter;
import com.ce.talabachi.databinding.DialogAddLessonBinding;
import com.ce.talabachi.databinding.FragmentScheduleBinding;
import com.ce.talabachi.models.Lesson;
import com.ce.talabachi.utils.DatabaseHelper;
import com.ce.talabachi.utils.NotificationHelper;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ScheduleFragment extends Fragment {

    private FragmentScheduleBinding binding;
    private DatabaseHelper dbHelper;
    private Calendar currentWeekCalendar = Calendar.getInstance();
    private Calendar selectedDay = Calendar.getInstance();

    // Locale.getDefault() - bu telefon qaysi tilda bo'lsa, o'sha tilga avtomatik moslashadi
    private final SimpleDateFormat weekFormat = new SimpleDateFormat("d MMMM", Locale.getDefault());
    private final SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEE", Locale.getDefault());
    private final SimpleDateFormat dayNumFormat = new SimpleDateFormat("d", Locale.getDefault());

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = new DatabaseHelper(requireContext());

        // RecyclerView sozlamalari
        binding.recyclerLessons.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Haftalik UI ni chizish
        updateWeekUI();

        // Tugmalar logikasi
        binding.btnPrevWeek.setOnClickListener(v -> {
            currentWeekCalendar.add(Calendar.WEEK_OF_YEAR, -1);
            updateWeekUI();
        });

        binding.btnNextWeek.setOnClickListener(v -> {
            currentWeekCalendar.add(Calendar.WEEK_OF_YEAR, 1);
            updateWeekUI();
        });

        binding.fabAddLesson.setOnClickListener(v -> showAddLessonDialog());
    }

    private void updateWeekUI() {
        if (binding == null) return;
        binding.layoutWeekDays.removeAllViews();

        // 1. Haftani dushanbadan boshlashga majburlash (Xavfsiz usul)
        Calendar tempCal = (Calendar) currentWeekCalendar.clone();
        tempCal.setFirstDayOfWeek(Calendar.MONDAY);
        while (tempCal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            tempCal.add(Calendar.DAY_OF_WEEK, -1);
        }

        // Hafta oralig'ini yozish (Sarlavha)
        String startDateStr = formatAndCapitalize(tempCal); // weekFormat.format o'rniga shuni yozasiz

        // 3. 7 kunni yaratish
        for (int i = 0; i < 7; i++) {
            View dayView = getLayoutInflater().inflate(R.layout.item_day_toggle, binding.layoutWeekDays, false);

            TextView tvName = dayView.findViewById(R.id.tv_day_name);
            TextView tvNum = dayView.findViewById(R.id.tv_day_number);
            MaterialCardView card = dayView.findViewById(R.id.card_day);

            String dayName = dayNameFormat.format(tempCal.getTime());
            tvName.setText(dayName.substring(0, 1).toUpperCase(Locale.getDefault()) + dayName.substring(1));

            tvNum.setText(dayNumFormat.format(tempCal.getTime()));

            final Calendar dayClone = (Calendar) tempCal.clone();

            // Tanlangan kun stili
            if (isSameDay(dayClone, selectedDay)) {
                card.setCardBackgroundColor(getResources().getColor(R.color.md_theme_primary));
                tvName.setTextColor(Color.WHITE);
                tvNum.setTextColor(Color.WHITE);
                card.setStrokeWidth(0);
            } else {
                card.setCardBackgroundColor(Color.TRANSPARENT);
                tvName.setTextColor(getResources().getColor(R.color.text_secondary));
                tvNum.setTextColor(getResources().getColor(R.color.text_primary));
                card.setStrokeWidth(2);
            }

            dayView.setOnClickListener(v -> {
                selectedDay = dayClone;
                updateWeekUI();
                loadLessonsForSelectedDay();
            });

            binding.layoutWeekDays.addView(dayView);
            tempCal.add(Calendar.DAY_OF_MONTH, 1);
        }

        // Hafta tugash sanasini aniqlash
        tempCal.add(Calendar.DAY_OF_MONTH, -1);
        String endDateStr = formatAndCapitalize(tempCal);
        String range = startDateStr + " – " + endDateStr;
        binding.tvWeekRange.setText(range);

        loadLessonsForSelectedDay();
    }

    private String formatAndCapitalize(Calendar cal) {
        String date = weekFormat.format(cal.getTime());
        StringBuilder sb = new StringBuilder();
        boolean foundFirstLetter = false;

        for (char c : date.toCharArray()) {
            if (!foundFirstLetter && Character.isLetter(c)) {
                sb.append(Character.toUpperCase(c));
                foundFirstLetter = true;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void loadLessonsForSelectedDay() {
        if (binding == null) return;
        List<Lesson> lessons = dbHelper.getLessonsByDate(selectedDay.getTimeInMillis());

        if (lessons == null || lessons.isEmpty()) {
            binding.layoutEmptyState.setVisibility(View.VISIBLE);
            binding.recyclerLessons.setVisibility(View.GONE);
        } else {
            binding.layoutEmptyState.setVisibility(View.GONE);
            binding.recyclerLessons.setVisibility(View.VISIBLE);
            binding.recyclerLessons.setAdapter(new ScheduleAdapter(lessons));
        }
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private void showAddLessonDialog() {
        DialogAddLessonBinding dBinding = DialogAddLessonBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dBinding.getRoot())
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dBinding.btnPickDate.setOnClickListener(v -> {
            new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                selectedDay.set(year, month, dayOfMonth);
                dBinding.btnPickDate.setText(dayOfMonth + "." + (month + 1) + "." + year);
            }, selectedDay.get(Calendar.YEAR), selectedDay.get(Calendar.MONTH), selectedDay.get(Calendar.DAY_OF_MONTH)).show();
        });

        dBinding.btnSaveLesson.setOnClickListener(v -> {
            String subject = dBinding.etLessonName.getText().toString().trim();
            String teacher = dBinding.etTeacherName.getText().toString().trim();
            String room = dBinding.etRoom.getText().toString().trim();

            if (subject.isEmpty()) {
                dBinding.etLessonName.setError(getString(R.string.fill_subject_name));
                dBinding.etLessonName.requestFocus();
                return;
            }

            if (teacher.isEmpty()) {
                dBinding.etTeacherName.setError(getString(R.string.fill_teacher_name));
                dBinding.etTeacherName.requestFocus();
                return;
            }

            if (room.isEmpty()) {
                dBinding.etRoom.setError(getString(R.string.fill_room_number));
                dBinding.etRoom.requestFocus();
                return;
            }

            int pairNumber = dBinding.spinnerPara.getSelectedItemPosition() + 1;

            // 2. Checkbox holatini olish (Nusxalash uchun)
            boolean isRepeat = dBinding.cbRepeat2Weeks.isChecked();
            int count = isRepeat ? 2 : 1; // Agar belgilangan bo'lsa 2 marta, aks holda 1 marta saqlaydi
            long weekOffset = 7L * 24 * 60 * 60 * 1000; // 7 kunni millisekundga aylantirish

            // --- TEKSHIRUV SIKLI ---
            for (int i = 0; i < count; i++) {
                long targetDate = selectedDay.getTimeInMillis() + (i * weekOffset);

                if (dbHelper.isPairOccupied(targetDate, pairNumber)) {
                    String weekText = (i == 0) ? getString(R.string.this_week) : getString(R.string.next_week);
                    Toast.makeText(requireContext(),
                            weekText + pairNumber + getString(R.string.error_pair_busy),
                            Toast.LENGTH_LONG).show();
                    return; // Agar bittasi band bo'lsa ham, jarayonni to'xtatamiz
                }
            }

            // 3. Sikl orqali saqlash
            for (int i = 0; i < count; i++) {
                Lesson lesson = new Lesson();
                lesson.subject = subject;
                lesson.teacher = teacher;
                lesson.room = room;
                lesson.type = dBinding.spinnerLessonType.getSelectedItem().toString();
                lesson.pairNumber = dBinding.spinnerPara.getSelectedItemPosition() + 1;

                // Agar i=0 bo'lsa tanlangan kun, i=1 bo'lsa tanlangan kun + 7 kun
                lesson.dateMillis = selectedDay.getTimeInMillis() + (i * weekOffset);

                dbHelper.addLesson(lesson); // Bazaga saqlash
                setLessonNotifications(lesson); // Bildirishnomani o'rnatish
            }

            updateWeekUI();
            dialog.dismiss();
            Toast.makeText(requireContext(), isRepeat ? getString(R.string.success_lesson_two_weeks) : getString(R.string.success_lesson_saved), Toast.LENGTH_SHORT).show();
        });

        dBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void setLessonNotifications(Lesson lesson) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(lesson.dateMillis);

        // Para vaqtlarini belgilash (O'zingizga moslab soatni o'zgartirishingiz mumkin)
        int startHour = 8, startMin = 30;
        switch (lesson.pairNumber) {
            case 2: startHour = 10; startMin = 0; break;
            case 3: startHour = 12; startMin = 0; break;
            case 4: startHour = 13; startMin = 30; break;
            case 5: startHour = 15; startMin = 0; break;
        }
        cal.set(Calendar.HOUR_OF_DAY, startHour);
        cal.set(Calendar.MINUTE, startMin);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // ✅ SHU QATOR QO'SHILDI: O'tib ketgan vaqtga bildirishnoma qo'yilmaydi
        if (cal.getTimeInMillis() < System.currentTimeMillis()) return;

        // Unik ID yaratish (ID bir xil bo'lib qolmasligi uchun vaqt ham qo'shilgan)
        int baseId = (lesson.subject + lesson.dateMillis + lesson.pairNumber).hashCode();

        NotificationHelper.scheduleLessons(
                requireContext(),
                baseId,
                lesson.subject,
                lesson.teacher,
                lesson.room,
                cal.getTimeInMillis()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Xotira oqib ketishining oldini oladi
    }
}