package com.ce.talabachi.models;

public class Reminder {
    public int id;
    public String subject;          // Eslatma sarlavhasi
    public String note;             // Izoh yoki tafsilotlar
    public long dateTimeMillis;     // Eslatma o'rnatilgan vaqt

    public Reminder() {
    }
}