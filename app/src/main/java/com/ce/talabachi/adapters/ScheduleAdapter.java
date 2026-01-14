package com.ce.talabachi.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.ce.talabachi.R;
import com.ce.talabachi.databinding.ItemScheduleBinding;
import com.ce.talabachi.models.Lesson;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private final List<Lesson> lessonList;

    public ScheduleAdapter(List<Lesson> lessonList) {
        this.lessonList = lessonList;
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScheduleBinding binding = ItemScheduleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ScheduleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        Lesson lesson = lessonList.get(position);

        var context = holder.itemView.getContext();

        // Asosiy ma'lumotlarni o'rnatish
        holder.binding.tvLessonName.setText(lesson.subject);
        holder.binding.tvLessonType.setText(lesson.type);
        holder.binding.tvTeacher.setText(context.getString(R.string.teachr) + " " + lesson.teacher);
        holder.binding.tvRoom.setText(context.getString(R.string.rum)+ " " + lesson.room);

        // Para raqamiga qarab vaqt va rangni belgilash
        setParaDetails(holder, lesson.pairNumber);
    }

    private void setParaDetails(ScheduleViewHolder holder, int pairNumber) {
        String time;
        int colorRes;

        var context = holder.itemView.getContext();

        switch (pairNumber) {
            case 1:
                time = context.getString(R.string.pa1);
                colorRes = R.color.para_1; // colors.xml dagi ranglar
                break;
            case 2:
                time = context.getString(R.string.pa2);
                colorRes = R.color.para_2;
                break;
            case 3:
                time = context.getString(R.string.pa3);
                colorRes = R.color.para_3;
                break;
            case 4:
                time = context.getString(R.string.pa4);
                colorRes = R.color.para_4;
                break;
            default:
                time = pairNumber + context.getString(R.string.pa);
                colorRes = R.color.md_theme_primary;
                break;
        }

        holder.binding.tvParaTime.setText(time);
        holder.binding.paraColorIndicator.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.getContext(), colorRes)
        );
    }

    @Override
    public int getItemCount() {
        return lessonList.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        final ItemScheduleBinding binding;

        public ScheduleViewHolder(ItemScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}