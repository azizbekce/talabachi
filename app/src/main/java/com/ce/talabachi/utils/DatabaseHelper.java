package com.ce.talabachi.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ce.talabachi.models.Lesson;
import com.ce.talabachi.models.Reminder;
import com.ce.talabachi.models.Teacher;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "talabachi.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Jadvallarni yaratish
        db.execSQL("CREATE TABLE lessons (id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT, type TEXT, pair INTEGER, teacher TEXT, room TEXT, date LONG)");
        db.execSQL("CREATE TABLE teachers (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, subject TEXT, type TEXT, phone TEXT)");
        db.execSQL("CREATE TABLE reminders (id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT, note TEXT, time LONG)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS lessons");
        db.execSQL("DROP TABLE IF EXISTS teachers");
        db.execSQL("DROP TABLE IF EXISTS reminders");
        onCreate(db);
    }

    // --- LESSONS (DARS JADVALI) METODLARI ---

    public void addLesson(Lesson lesson) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("subject", lesson.subject);
        v.put("type", lesson.type);
        v.put("pair", lesson.pairNumber);
        v.put("teacher", lesson.teacher);
        v.put("room", lesson.room);
        v.put("date", lesson.dateMillis);
        db.insert("lessons", null, v);
        db.close();
    }

    /**
     * Tanlangan kundagi darslarni olish uchun metod
     */
    public List<Lesson> getLessonsByDate(long dateMillis) {
        List<Lesson> lessonList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Kun chegaralarini aniqlash (00:00:00 - 23:59:59)
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateMillis);

        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long endOfDay = cal.getTimeInMillis();

        String selection = "date >= ? AND date <= ?";
        String[] selectionArgs = {String.valueOf(startOfDay), String.valueOf(endOfDay)};

        // "pair ASC" orqali darslar 1, 2, 3-para tartibida chiqadi
        Cursor c = db.query("lessons", null, selection, selectionArgs, null, null, "pair ASC");

        if (c.moveToFirst()) {
            do {
                Lesson l = new Lesson();
                l.id = c.getInt(0);
                l.subject = c.getString(1);
                l.type = c.getString(2);
                l.pairNumber = c.getInt(3);
                l.teacher = c.getString(4);
                l.room = c.getString(5);
                l.dateMillis = c.getLong(6);
                lessonList.add(l);
            } while (c.moveToNext());
        }
        c.close();
        return lessonList;
    }

    public List<Lesson> getAllLessons() {
        List<Lesson> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM lessons ORDER BY date ASC, pair ASC", null);
        if (c.moveToFirst()) {
            do {
                Lesson l = new Lesson();
                l.id = c.getInt(0);
                l.subject = c.getString(1);
                l.type = c.getString(2);
                l.pairNumber = c.getInt(3);
                l.teacher = c.getString(4);
                l.room = c.getString(5);
                l.dateMillis = c.getLong(6);
                list.add(l);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void deleteLesson(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("lessons", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // --- TEACHERS METODLARI ---

    public void addTeacher(Teacher teacher) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", teacher.name);
        v.put("subject", teacher.subject);
        v.put("type", teacher.type);
        v.put("phone", teacher.phone);
        db.insert("teachers", null, v);
        db.close();
    }

    public List<Teacher> getAllTeachers() {
        List<Teacher> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM teachers", null);
        if (c.moveToFirst()) {
            do {
                Teacher t = new Teacher();
                t.id = c.getInt(0);
                t.name = c.getString(1);
                t.subject = c.getString(2);
                t.type = c.getString(3);
                t.phone = c.getString(4);
                list.add(t);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void deleteTeacher(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("teachers", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // --- REMINDERS METODLARI ---

    public long addReminder(String subject, String note, long time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("subject", subject);
        v.put("note", note);
        v.put("time", time);
        long id = db.insert("reminders", null, v);
        db.close();
        return id;
    }

    public List<Reminder> getAllReminders() {
        List<Reminder> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM reminders ORDER BY time ASC", null);
        if (c.moveToFirst()) {
            do {
                Reminder r = new Reminder();
                r.id = c.getInt(0);
                r.subject = c.getString(1);
                r.note = c.getString(2);
                r.dateTimeMillis = c.getLong(3);
                list.add(r);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void deleteReminder(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("reminders", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getActiveRemindersCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTime = System.currentTimeMillis();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM reminders WHERE time > ?",
                new String[]{String.valueOf(currentTime)});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public boolean isPairOccupied(long dateMillis, int pairNumber) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Bizga faqat yil, oy va kun muhim (soat/minutni hisobga olmaslik uchun)
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateMillis);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long endOfDay = cal.getTimeInMillis();

        String query = "SELECT * FROM lessons WHERE pair = ? AND date BETWEEN ? AND ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(pairNumber), String.valueOf(startOfDay), String.valueOf(endOfDay)});

        boolean occupied = cursor.getCount() > 0;
        cursor.close();
        return occupied;
    }

    // --- UMUMIY ---

    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM lessons");
        db.execSQL("DELETE FROM teachers");
        db.execSQL("DELETE FROM reminders");
        db.close();
    }
}