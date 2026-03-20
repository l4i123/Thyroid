package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
@Entity(
        tableName = "user_meds",
        foreignKeys = {
                @ForeignKey(entity = User.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Medicine.class,
                        parentColumns = "medicineId",
                        childColumns = "medicineId",
                        onDelete = ForeignKey.CASCADE)
        }
)
public class UserMed {

    @PrimaryKey(autoGenerate = true)
    public int userMedId;

    public int userId;   // FK към User
    public int medicineId;    // FK към Medicine

    public double dose;  // например 75 µg
    public String startDate;
    public String endDate; // може да е null ако е ongoing
}