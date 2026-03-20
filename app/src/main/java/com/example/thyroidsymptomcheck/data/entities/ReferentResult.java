package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room. ForeignKey;
@Entity(
        tableName = "referent_result",
        foreignKeys = @ForeignKey(
                entity = LabParameter.class,
                parentColumns = "parameterId",
                childColumns = "paramId",
                onDelete = ForeignKey.CASCADE
        )
)
public class ReferentResult {

    @PrimaryKey(autoGenerate = true)
    public int refResId;

    public int paramId;   // FK към LabParameter

    public String gender; // "male" / "female"
    public int minAge;
    public int maxAge;

    public double min;    // минимална референтна стойност
    public double max;    // максимална референтна стойност
}

