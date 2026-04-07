package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;

import java.util.List;
@Dao
public interface UserSymptomDao {

    @Insert
    long insertUserSymptom(UserSymptom userSymptom);

    @Delete
    int deleteUserSymptom(UserSymptom userSymptom);

    @Query("SELECT * FROM user_symptom WHERE userId = :userId AND date = :date")
    List<UserSymptom> getSymptomsForUserByDate(int userId, String date);

    @Query("SELECT * FROM user_symptom WHERE userId = :userId AND symptomId = :symptomId")
    List<UserSymptom> getUserSymptomHistory(int userId, int symptomId);
    //от Pojo класа дто защото ползваме две различни таблици за заявката
    //
    @Query("SELECT us.userSymptomId, us.date,s.symptomId, s.symptomName, s.PossibleCause " +
            "FROM user_symptom AS us " +
            "JOIN symptom AS s ON us.symptomId = s.symptomId " +
            "WHERE us.userId = :userId")
    List<UserSymptomWithDetails> getUserSymptomsWithDetails(int userId);
    /*@Query("SELECT COUNT(*) FROM user_symptom WHERE userId = :userId AND symptomId = :symptomId AND date = :date")
    int exists(int userId, int symptomId, String date);*/
    @Query("SELECT COUNT(*) FROM user_symptom WHERE userId = :userId AND symptomId = :symptomId")
    int exists(int userId, int symptomId);

    @Query("SELECT DISTINCT date FROM user_symptom WHERE userId = :userId ORDER BY date DESC")
    List<String> getAllSymptomDates(int userId);
/*for now*/
@Query("SELECT us.userSymptomId, us.date, s.symptomId, s.symptomName, s.PossibleCause " +
        "FROM user_symptom AS us " +
        "JOIN symptom AS s ON us.symptomId = s.symptomId " +
        "WHERE us.userId = :userId AND us.date = :date")
List<UserSymptomWithDetails> getSymptomsForUserByDateWithDetails(int userId, String date);

    @Query("SELECT us.userSymptomId, us.date, s.symptomId, s.symptomName, s.PossibleCause " +
            "FROM user_symptom AS us " +
            "JOIN symptom AS s ON us.symptomId = s.symptomId " +
            "WHERE us.userId = :userId AND us.date = (" +
            "   SELECT date FROM user_symptom WHERE userId = :userId ORDER BY date DESC LIMIT 1" +
            ")")
    List<UserSymptomWithDetails> getLatestSymptoms(int userId);
}
