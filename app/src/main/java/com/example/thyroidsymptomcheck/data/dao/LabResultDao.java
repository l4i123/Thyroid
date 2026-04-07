package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.dto.LabResultWithParameter;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;

import java.util.List;

@Dao
public interface LabResultDao {

    @Insert
    long insertLabResult(LabResult result);

    @Update
    int updateLabResult(LabResult result);

    @Delete
    int deleteLabResult(LabResult result);

    @Query("SELECT * FROM lab_results WHERE userId = :userId")
    List<LabResult> getResultsForUser(int userId);

    @Query("SELECT * FROM lab_results WHERE userId = :userId AND paramId = :paramId")
    List<LabResult> getResultsForUserByParameter(int userId, int paramId);

    @Query("SELECT lr.labId, lr.date, lr.value, lp.name, lp.unit " +
            "FROM lab_results AS lr " +
            "JOIN lab_parameter AS lp ON lr.paramId = lp.parameterId " +
            "WHERE lr.userId = :userId")
    List<LabResultWithParameter> getLabResultsWithDetails(int userId);

    /**
     * Връща САМО ПОСЛЕДНИТЕ въведени резултати за всеки параметър на потребителя.
     * Използва подзаявка, за да намери максималното labId за всеки paramId.
     */
    @Query("SELECT lr.labId, " +
            "lp.parameterId AS parameterId, " +
            "lr.userId AS userId, " +
            "lr.date, " +
            "lr.value, " +
            "lp.name, " +
            "lp.unit, " +
            "rr.min, " +
            "rr.max " +
            "FROM lab_results AS lr " +
            "JOIN lab_parameter AS lp ON lr.paramId = lp.parameterId " +
            "LEFT JOIN referent_result AS rr ON rr.paramId = lp.parameterId " +
            "AND rr.gender = :gender " +
            "AND rr.minAge <= :age " +
            "AND rr.maxAge >= :age " +
            "WHERE lr.userId = :userId " +
            "AND lr.labId IN (SELECT MAX(labId) FROM lab_results WHERE userId = :userId GROUP BY paramId)")
    List<LabResultFullInfo> getLabResultsWithReference(int userId, String gender, int age );

}
