package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;

import java.util.List;
@Dao
public interface MedLabEffectDao {

    @Insert
    long insertMedLabEffect(MedLabEffect effect);

    @Delete
    int deleteMedLabEffect(MedLabEffect effect);



    @Query("SELECT * FROM med_lab_effect WHERE parameterId = :paramId")
    List<MedLabEffect> getMedicinesAffectingParameter(int paramId);
    @Query("SELECT * FROM med_lab_effect")
    List<MedLabEffect> getAll();

}
