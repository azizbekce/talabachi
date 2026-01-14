package com.ce.talabachi;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.ce.talabachi.databinding.ActivityMainBinding;
import com.ce.talabachi.models.Reminder;
import com.ce.talabachi.utils.DatabaseHelper;
import com.google.android.material.badge.BadgeDrawable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Sozlamalarni yuklash (super.onCreate dan oldin bo'lishi shart!)
        applySettings();

        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Navigation Controller sozlamalari
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
        }

        requestAllPermissions();
        updateNotificationBadge();

        // 2. Bildirishnomadan kelgan intentni qayta ishlash
        handleIntent(getIntent());
    }

    /**
     * Ilova ochiq vaqtda bildirishnoma bosilsa ishlaydi
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    /**
     * Bildirishnomadan kelgan ma'lumotga qarab fragmentga yo'naltirish
     */
    private void handleIntent(Intent intent) {
        if (intent != null && intent.hasExtra("navigate_to")) {
            String destination = intent.getStringExtra("navigate_to");
            if (navController != null) {
                if ("schedule".equals(destination)) {
                    navController.navigate(R.id.nav_schedule);
                } else if ("reminders".equals(destination)) {
                    navController.navigate(R.id.nav_reminders);
                }
            }
        }
    }

    private void applySettings() {
        SharedPreferences prefs = getSharedPreferences("TalabachiPrefs", Context.MODE_PRIVATE);

        // --- DARK MODE SINXRONIZATSIYA ---
        if (!prefs.contains("night_mode")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } else {
            boolean isNight = prefs.getBoolean("night_mode", false);
            AppCompatDelegate.setDefaultNightMode(isNight ?
                    AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        }

        // --- TIL SINXRONIZATSIYA ---
        String defaultLang = Locale.getDefault().getLanguage();
        String lang = prefs.getString("lang_code", defaultLang);
        setAppLocale(lang);
    }

    private void setAppLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    // Ilovani to'liq restart qilish (Settingsda Clear Data uchun kerak)
    public void restartApp() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
    }

    private void requestAllPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(android.Manifest.permission.CALL_PHONE);
        }
        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), 200);
        }
    }

    public void updateNotificationBadge() {
        try {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            List<Reminder> reminders = dbHelper.getAllReminders();
            int activeCount = 0;
            long currentTime = System.currentTimeMillis();
            for (Reminder r : reminders) {
                if (r.dateTimeMillis > currentTime) activeCount++;
            }
            BadgeDrawable badge = binding.bottomNavigation.getOrCreateBadge(R.id.nav_reminders);
            if (activeCount > 0) {
                badge.setVisible(true);
                badge.setNumber(activeCount);
            } else {
                badge.setVisible(false);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}