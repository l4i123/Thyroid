package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "symptom_lab_link")
public class SymptomLabLink {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int symptomId;
    public int paramId;      // към LabParameter
    public String relation;  // "high", "low"
}