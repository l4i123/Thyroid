package com.example.thyroidsymptomcheck.data.dto;

public class UserMedWithDetails {
    public int userMedId;
    public int medicineId;
    public String dose; // Променено на String
    public String startDate;
    public String endDate;
    public String reminderTime;
    public boolean isReminderEnabled;

    public String medName;
    public String description;
}
