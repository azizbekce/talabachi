package com.ce.talabachi;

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

import com.ce.talabachi.adapters.TeacherAdapter;
import com.ce.talabachi.databinding.DialogAddTeacherBinding; // 's' olib tashlandi
import com.ce.talabachi.databinding.FragmentTeachersBinding;
import com.ce.talabachi.models.Teacher;
import com.ce.talabachi.utils.DatabaseHelper;

import java.util.List;

public class TeachersFragment extends Fragment {

    private FragmentTeachersBinding binding;
    private DatabaseHelper dbHelper;
    private TeacherAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Fragment layoutini bog'lash
        binding = FragmentTeachersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = new DatabaseHelper(requireContext());

        setupRecyclerView();
        loadTeachers();

        // FAB - Yangi o'qituvchi qo'shish
        binding.fabAddTeacher.setOnClickListener(v -> showAddTeacherDialog());
    }

    private void setupRecyclerView() {
        binding.recyclerTeachers.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void loadTeachers() {
        List<Teacher> teachers = dbHelper.getAllTeachers();

        if (teachers.isEmpty()) {
            binding.tvNoTeachers.setVisibility(View.VISIBLE);
            binding.recyclerTeachers.setVisibility(View.GONE);
        } else {
            binding.tvNoTeachers.setVisibility(View.GONE);
            binding.recyclerTeachers.setVisibility(View.VISIBLE);

            // Adapterga ma'lumotlarni berish va o'chirish logikasi
            adapter = new TeacherAdapter(teachers, requireContext(), teacher -> {
                dbHelper.deleteTeacher(teacher.id);
                loadTeachers();
                Toast.makeText(requireContext(), getString(R.string.teacher_deleted), Toast.LENGTH_SHORT).show();
            });
            binding.recyclerTeachers.setAdapter(adapter);
        }
    }

    private void showAddTeacherDialog() {
        // Dialog layoutini ViewBinding orqali yuklash (XML nomiga mos: dialog_add_teacher)
        DialogAddTeacherBinding dBinding = DialogAddTeacherBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dBinding.getRoot())
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Fokus o'zgarganda prefixni boshqarish
        dBinding.etPhone.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus || dBinding.etPhone.getText().length() > 0) {
                dBinding.tilPhone.setPrefixText("+998 ");
            } else {
                dBinding.tilPhone.setPrefixText(null);
            }
        });

        // Bekor qilish tugmasi
        dBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Saqlash tugmasi
        dBinding.btnSaveTeacher.setOnClickListener(v -> {
            String name = dBinding.etTeacherName.getText().toString().trim();
            String subject = dBinding.etSubject.getText().toString().trim();
            // 1. Avval EditText ichidagi sof raqamni olamiz
            String rawPhone = dBinding.etPhone.getText().toString().trim();
            String type = dBinding.spinnerTeacherType.getSelectedItem().toString();

            // Ism va fan tekshiruvi (o'zgarishsiz)
            if (name.isEmpty()) {
                dBinding.etTeacherName.setError(getString(R.string.fill_teacher_name));
                dBinding.etTeacherName.requestFocus();
                return;
            }
            if (subject.isEmpty()) {
                dBinding.etSubject.setError(getString(R.string.fill_subject_name));
                dBinding.etSubject.requestFocus();
                return;
            }

            // --- TELEFON RAQAMI TEKSHIRUVI ---

            // Agar foydalanuvchi hech narsa yozmagan bo'lsa (faqat +998 turgan bo'lsa)
            if (rawPhone.isEmpty()) {
                dBinding.etPhone.setError(getString(R.string.fill_phone_number));
                dBinding.etPhone.requestFocus();
                return;
            }

            // Agar foydalanuvchi yozgan bo'lsa-yu, lekin 9 tadan kam bo'lsa
            if (rawPhone.length() < 9) {
                dBinding.etPhone.setError(getString(R.string.enter_full_phone_number));
                dBinding.etPhone.requestFocus();
                return;
            }

            // Agar hamma tekshiruvdan o'tsa, keyin bazaga saqlash uchun to'liq raqamni yasaymiz
            String phone = "+998" + rawPhone;

            // Modelga yuklash
            Teacher teacher = new Teacher();
            teacher.name = name;
            teacher.subject = subject;
            teacher.phone = phone;
            teacher.type = type;

            // Bazaga yozish
            dbHelper.addTeacher(teacher);

            loadTeachers();
            dialog.dismiss();
            Toast.makeText(requireContext(), getString(R.string.sv), Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}