package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Symptom;

import java.util.List;

@Dao
public interface SymptomDao {

    @Insert
    long insertSymptom(Symptom symptom);

    @Query("SELECT * FROM symptom")
    List<Symptom> getAllSymptoms();

    @Query("SELECT * FROM symptom WHERE symptomId = :id")
    Symptom getSymptomById(int id);


}
