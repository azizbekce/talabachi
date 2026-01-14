package com.ce.talabachi.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    public static String formatDateTime(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM, HH:mm", new Locale("uz"));
        return sdf.format(new Date(millis));
    }
}