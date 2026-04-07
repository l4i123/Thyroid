package com.example.thyroidsymptomcheck.data.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "symptom")
public class Symptom {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "symptomId")
    public int symptomId;

    @ColumnInfo(name = "symptomName")
    public String symptomName;

    @ColumnInfo(name = "possibleCause")
    public String possibleCause; // Променено на малка буква
}
