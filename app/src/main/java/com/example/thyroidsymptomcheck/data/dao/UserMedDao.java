package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.UserMed;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;
import java.util.List;

@Dao
public interface UserMedDao {
    @Insert
    long insertUserMed(UserMed userMed);
    
    @Update
    int updateUserMed(UserMed userMed);
    
    @Delete
    int deleteUserMed(UserMed userMed);
    
    @Query("SELECT um.userMedId, um.medicineId, um.dose, um.startDate, um.endDate, um.reminderTime, um.isReminderEnabled, " +
            "m.medName, m.description " +
            "FROM user_meds AS um " +
            "JOIN medicine AS m ON um.medicineId = m.medicineId " +
            "WHERE um.userId = :userId")
    List<UserMedWithDetails> getUserMedsWithDetails(int userId);

    @Query("SELECT um.userMedId, um.medicineId, um.dose, um.startDate, um.endDate, um.reminderTime, um.isReminderEnabled, " +
            "m.medName, m.description " +
            "FROM user_meds AS um " +
            "JOIN medicine AS m ON um.medicineId = m.medicineId " +
            "WHERE um.isReminderEnabled = 1")
    List<UserMedWithDetails> getAllActiveReminders();
}
