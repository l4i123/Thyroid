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

    public int userId;
    public int medicineId;

    public String dose;  // Променено на String за гъвкавост (напр. "50 mg")
    public String startDate;
    public String endDate;

    public String reminderTime;
    public boolean isReminderEnabled;
}
