package com.ce.talabachi.models;

public class Lesson {
    public int id;
    public String subject;     // Fan nomi
    public String type;        // Ma'ruza, Amaliy va h.k.
    public int pairNumber;     // Para raqami (1, 2, 3...)
    public String teacher;     // O'qituvchi ismi
    public String room;        // Xona raqami
    public long dateMillis;    // Dars sanasi (millisekundda)

    public Lesson() {
        // Bo'sh konstruktor SQLite uchun kerak
    }
}