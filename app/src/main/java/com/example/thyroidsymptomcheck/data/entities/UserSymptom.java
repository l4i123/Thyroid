package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "user_symptom",
        foreignKeys = {
                @ForeignKey(entity = User.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Symptom.class,
                        parentColumns = "symptomId",
                        childColumns = "symptomId",
                        onDelete = ForeignKey.CASCADE)
        }
)
public class UserSymptom {
    @PrimaryKey(autoGenerate = true)
    public int userSymptomId;

    public int userId;
    public int symptomId;
    public String date;
}
