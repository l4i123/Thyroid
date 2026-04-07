package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "medicine")
public class Medicine {
    @PrimaryKey (autoGenerate = true)
    public int medicineId;
    public String medName;
    public String description;

    public Medicine() {}

    @Ignore
    public Medicine(String medName, String description) {
        this.medName = medName;
        this.description = description;
    }
}
