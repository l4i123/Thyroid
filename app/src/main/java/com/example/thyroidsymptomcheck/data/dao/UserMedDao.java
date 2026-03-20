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
    @Insert//вкарва потребителя медикаменти
    long insertUserMed(UserMed userMed);
    @Delete//изтрива  медикаменти
    int deleteUserMed(UserMed userMed);
   //всички  лекарство за потребител
    @Query("SELECT * FROM user_meds WHERE userId = :userId")
    List<UserMed> getMedsForUser(int userId);
    //конкретно лекарство за потребител
    @Query("SELECT * FROM user_meds WHERE userId = :userId AND medicineId = :medicineId")
    List<UserMed>getUserMedication(int userId, int medicineId);

    @Query("SELECT um.userMedId, um.dose, um.startDate, um.endDate, " +
            "m.medName, m.description " +
            "FROM user_meds AS um " +
            "JOIN medicine AS m ON um.medicineId = m.medicineId " +
            "WHERE um.userId = :userId")
    List<UserMedWithDetails> getUserMedsWithDetails(int userId);

}
