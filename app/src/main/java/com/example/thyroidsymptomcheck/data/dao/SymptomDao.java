package com.example.thyroidsymptomcheck.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.thyroidsymptomcheck.data.entities.Symptom;

import java.util.List;

@Dao
public interface SymptomDao {

    @Insert
    long insertSymptom(Symptom symptom);

    @Query("SELECT * FROM symptom ORDER BY symptomName ASC")
    LiveData<List<Symptom>> getAllSymptomsLiveData();

    @Query("SELECT * FROM symptom ORDER BY symptomName ASC")
    List<Symptom> getAllSymptomsSync();

    @Query("SELECT * FROM symptom WHERE symptomId = :symptomId LIMIT 1")
    Symptom findSymptomById(int symptomId);
}
