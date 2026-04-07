package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.thyroidsymptomcheck.data.entities.SymptomLabLink;

import java.util.List;

@Dao
public interface SymptomLabLinkDao {
    @Insert
    long insert(SymptomLabLink link);

    @Query("SELECT * FROM symptom_lab_link")
    List<SymptomLabLink> getAll();
}
