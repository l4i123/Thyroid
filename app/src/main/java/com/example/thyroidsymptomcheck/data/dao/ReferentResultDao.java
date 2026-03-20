package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.ReferentResult;

import java.util.Collection;
import java.util.List;
@Dao
public interface ReferentResultDao {

    @Insert
    long insertReferentResult(ReferentResult result);

    @Update
    int updateReferentResult(ReferentResult result);

    @Delete
    int deleteReferentResult(ReferentResult result);

    @Query("SELECT * FROM referent_result " +
            "WHERE paramId = :paramId " +
            "AND gender = :gender " +
            "AND minAge <= :age " +
            "AND maxAge >= :age " +
            "LIMIT 1")
    ReferentResult getReferentForUser(int paramId, String gender, int age);

    @Query("SELECT * FROM referent_result")
    List<ReferentResult> getAll();

}

