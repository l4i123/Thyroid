package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.Index;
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
        },
        indices = {
                @Index("userId"),
                @Index("medicineId")
        }
)
public class UserMed {

    @PrimaryKey(autoGenerate = true)
    public int userMedId;

    public int userId;
    public int medicineId;

    public String dose;
    public String startDate;
    public String endDate;

    public String reminderTime;
    public boolean isReminderEnabled;
}
