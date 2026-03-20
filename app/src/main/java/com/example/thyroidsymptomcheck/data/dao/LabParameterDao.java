package com.example.thyroidsymptomcheck.data.dao;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.LabParameter;

import java.util.List;
@Dao
public interface LabParameterDao {

    @Insert
    long insertLabParameter(LabParameter parameter);

    @Update
    int updateLabParameter(LabParameter parameter);

    @Delete
    int deleteLabParameter(LabParameter parameter);

    @Query("SELECT * FROM lab_parameter")
    List<LabParameter> getAllParameters();

    @Query("SELECT * FROM lab_parameter WHERE parameterId = :id")
    LabParameter getParameterById(int id);
}
