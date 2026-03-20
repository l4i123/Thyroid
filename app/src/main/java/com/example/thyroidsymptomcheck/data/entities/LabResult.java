package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
@Entity(
        tableName = "lab_results",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "userId",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE
        )
)
public class LabResult {

    @PrimaryKey(autoGenerate = true)
    public int labId;

    public int userId;
    public int paramId;   // FK към LabParameter
    public String date;
    public double value;  // стойност на TSH, FT4, Calcium...
}

