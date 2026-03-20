package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "symptom")

public class Symptom {
    @PrimaryKey(autoGenerate = true)
    public int symptomId;
    public String symptomName;
    public String PossibleCause;
}
