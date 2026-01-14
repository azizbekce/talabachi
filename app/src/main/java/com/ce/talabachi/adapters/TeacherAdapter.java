package com.ce.talabachi.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ce.talabachi.R;
import com.ce.talabachi.databinding.ItemTeacherBinding;
import com.ce.talabachi.models.Teacher;
import java.util.List;

public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {

    private final List<Teacher> teacherList;
    private final Context context;
    private final OnTeacherDeleteListener deleteListener;

    public interface OnTeacherDeleteListener {
        void onDelete(Teacher teacher);
    }

    public TeacherAdapter(List<Teacher> teacherList, Context context, OnTeacherDeleteListener deleteListener) {
        this.teacherList = teacherList;
        this.context = context;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTeacherBinding binding = ItemTeacherBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TeacherViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
        Teacher teacher = teacherList.get(position);

        // Ma'lumotlarni o'rnatish
        holder.binding.tvTeacherName.setText(teacher.name);
        holder.binding.tvSubject.setText(context.getString(R.string.sbjct) + " " + teacher.subject + " (" + teacher.type + ")");
        holder.binding.tvPhone.setText(teacher.phone);

        // Telefon qilish logikasi
        holder.binding.btnCall.setOnClickListener(v -> {
            if (teacher.phone != null && !teacher.phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + teacher.phone));
                context.startActivity(intent);
            } else {
                Toast.makeText(context, context.getString(R.string.phne), Toast.LENGTH_SHORT).show();
            }
        });

        // O'chirish logikasi
        holder.binding.btnDeleteTeacher.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(teacher);
            }
        });
    }

    @Override
    public int getItemCount() {
        return teacherList.size();
    }

    static class TeacherViewHolder extends RecyclerView.ViewHolder {
        final ItemTeacherBinding binding;

        public TeacherViewHolder(ItemTeacherBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}