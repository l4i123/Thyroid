package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.MedSymptom;

import java.util.List;
@Dao
public interface MedSymptomDao {

    @Insert
    long insertMedSymptom(MedSymptom medSymptom);

    @Delete
    int deleteMedSymptom(MedSymptom medSymptom);

    @Query("SELECT * FROM med_symptom WHERE medId = :medId")
    List<MedSymptom> getSymptomsForMedicine(int medId);

    @Query("SELECT * FROM med_symptom WHERE symptomId = :symptomId")
    List<MedSymptom> getMedicinesForSymptom(int symptomId);

    @Query("SELECT * FROM med_symptom")
    List<MedSymptom> getAll();   // ← добавихме това
}
