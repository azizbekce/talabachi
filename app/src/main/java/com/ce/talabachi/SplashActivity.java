package com.ce.talabachi;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;
import java.util.Random;

public class SplashActivity extends AppCompatActivity {

    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- 1. SOZLAMALARNI YUKLASH (super.onCreate dan oldin!) ---
        applySettings();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        RelativeLayout container = findViewById(R.id.iconsContainer);
        View centerContent = findViewById(R.id.centerContent);
        ImageView imgLogo = findViewById(R.id.imgLogo);
        TextView tvCE21 = findViewById(R.id.tvCE21);
        TextView tvAzizbekce = findViewById(R.id.tvAzizbekce);

        int logoRes = R.drawable.logo;

        // --- 2. LOGO ALPHA HOLATINI ANIQLASH ---
        // Bu yerda biz MainActivity-da qo'llagan rejimni hisobga olamiz
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNightNow = (currentNightMode == Configuration.UI_MODE_NIGHT_YES);

        imgLogo.setScaleX(2.0f);
        imgLogo.setScaleY(2.0f);

        // Fon ikonlar animatsiyasi
        for (int i = 0; i < 14; i++) {
            ImageView img = new ImageView(this);
            img.setImageResource(logoRes);

            // Siz aytgan alpha sozlamasi
            if (isNightNow) {
                img.setAlpha(0.12f);
            } else {
                img.setAlpha(0.05f);
            }

            int size = toPx(getRandomInt(30, 60));
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(size, size);
            params.leftMargin = getRandomInt(0, getResources().getDisplayMetrics().widthPixels);
            params.topMargin = getRandomInt(0, getResources().getDisplayMetrics().heightPixels);
            img.setLayoutParams(params);
            container.addView(img);

            ObjectAnimator animY = ObjectAnimator.ofFloat(img, "translationY", 0f, getRandomFloat(-80, 80));
            ObjectAnimator animX = ObjectAnimator.ofFloat(img, "translationX", 0f, getRandomFloat(-50, 50));

            long duration = getRandomLong(3000, 6000);
            animY.setDuration(duration);
            animY.setRepeatMode(ObjectAnimator.REVERSE);
            animY.setRepeatCount(ObjectAnimator.INFINITE);
            animX.setDuration(duration);
            animX.setRepeatMode(ObjectAnimator.REVERSE);
            animX.setRepeatCount(ObjectAnimator.INFINITE);

            AnimatorSet animSet = new AnimatorSet();
            animSet.playTogether(animY, animX);
            animSet.start();
        }

        // Markaziy kontent animatsiyasi
        centerContent.setScaleX(0.7f);
        centerContent.setScaleY(0.7f);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(centerContent, "alpha", 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(centerContent, "scaleX", 0.7f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(centerContent, "scaleY", 0.7f, 1f);

        AnimatorSet centerSet = new AnimatorSet();
        centerSet.playTogether(fadeIn, scaleX, scaleY);
        centerSet.setDuration(1500);
        centerSet.setInterpolator(new AccelerateDecelerateInterpolator());
        centerSet.start();

        tvCE21.setAlpha(0f);
        tvCE21.setTranslationY(30f);
        tvAzizbekce.setAlpha(0f);
        tvAzizbekce.setTranslationY(30f);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            tvCE21.animate().alpha(1f).translationY(0f).setDuration(800).start();
            tvAzizbekce.animate().alpha(1f).translationY(0f).setDuration(800).start();
        }, 500);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 3000);
    }

    // --- 3. SOZLAMALARNI QO'LLASH METODI ---
    private void applySettings() {
        SharedPreferences prefs = getSharedPreferences("TalabachiPrefs", Context.MODE_PRIVATE);

        // Dark/Light rejimini aniqlash
        if (!prefs.contains("night_mode")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } else {
            boolean isNight = prefs.getBoolean("night_mode", false);
            AppCompatDelegate.setDefaultNightMode(isNight ?
                    AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        }

        // Tilni o'rnatish
        String lang = prefs.getString("lang_code", Locale.getDefault().getLanguage());
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Resources res = getResources();
        Configuration config = res.getConfiguration();
        config.setLocale(locale);
        res.updateConfiguration(config, res.getDisplayMetrics());
    }

    private int toPx(int dp) { return (int) (dp * getResources().getDisplayMetrics().density); }
    private int getRandomInt(int min, int max) { return random.nextInt(max - min) + min; }
    private float getRandomFloat(int min, int max) { return min + random.nextFloat() * (max - min); }
    private long getRandomLong(long min, long max) { return min + (long) (random.nextDouble() * (max - min)); }
}