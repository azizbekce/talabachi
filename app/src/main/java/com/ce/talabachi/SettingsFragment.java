package com.ce.talabachi;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.ce.talabachi.databinding.FragmentSettingsBinding;
import com.ce.talabachi.utils.DatabaseHelper;
import com.ce.talabachi.utils.NotificationHelper;

import java.util.Locale;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SharedPreferences prefs;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = requireActivity().getSharedPreferences("TalabachiPrefs", Context.MODE_PRIVATE);

        // 1. Tungi rejimni sozlash
        setupNightMode();

        // 2. Til tanlashni sozlash
        setupLanguageToggle();

        // 3. Ma'lumotlarni tozalash (Full reset)
        setupClearDataButton();
    }

    private void setupNightMode() {
        // Agar foydalanuvchi tanlamagan bo'lsa, tizim holatini aniqlash
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isSystemNight = (currentNightMode == Configuration.UI_MODE_NIGHT_YES);

        // Saqlangan qiymatni olish, agar yo'q bo'lsa tizimnikini ishlatish
        boolean isNightMode = prefs.getBoolean("night_mode", isSystemNight);
        binding.switchNightMode.setChecked(isNightMode);

        binding.switchNightMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("night_mode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    private void setupLanguageToggle() {
        // Tizim tilini default sifatida olish
        String systemLang = Locale.getDefault().getLanguage();
        String savedLang = prefs.getString("lang_code", systemLang);

        // UI holatini yangilash
        if (savedLang.equals("uz")) binding.toggleLanguage.check(R.id.btn_uz);
        else if (savedLang.equals("ru")) binding.toggleLanguage.check(R.id.btn_ru);
        else binding.toggleLanguage.check(R.id.btn_en);

        binding.toggleLanguage.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                String langCode = "en";
                if (checkedId == R.id.btn_uz) langCode = "uz";
                else if (checkedId == R.id.btn_ru) langCode = "ru";

                // Agar tanlangan til saqlanganidan farq qilsa, saqlash va yangilash
                if (!langCode.equals(prefs.getString("lang_code", ""))) {
                    prefs.edit().putString("lang_code", langCode).apply();
                    setLocale(langCode);
                }
            }
        });
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());

        // Fragment o'zgarishi darhol ko'rinishi uchun activityni recreate qilish
        requireActivity().recreate();
    }

    private void setupClearDataButton() {
        binding.btnClearData.setOnClickListener(v -> {
            AlertDialog dialog = new AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.clear_data))
                    .setMessage(getString(R.string.attention))
                    .setPositiveButton(getString(R.string.yes), (d, which) -> {
                        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());

                        // ✅ 1-QADAM: Avval bildirishnomalarni bekor qilish (Baza o'chishidan oldin!)
                        NotificationHelper.cancelAllAlarms(requireContext());

                        // ✅ 2-QADAM: Keyin bazani tozalash
                        dbHelper.clearAllData();

                        // 3. SOZLAMALARNI TOZALASH
                        prefs.edit().clear().apply();

                        Toast.makeText(requireContext(), getString(R.string.cleared_succ), Toast.LENGTH_SHORT).show();

                        // 4. Ilovani RESTART qilish
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).restartApp();
                        }
                    })
                    .setNegativeButton(getString(R.string.no), null)
                    .create(); // Builder-dan dialog obyektini olamiz

            // 2. Dialogni ekranga chiqaramiz
            dialog.show();

            // 3. Tugma rangini o'zgartiramiz (show() dan keyin bo'lishi shart!)
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(ContextCompat.getColor(requireContext(), R.color.md_theme_error));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}