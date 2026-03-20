package com.example.thyroidsymptomcheck.data.repository;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;

import com.example.thyroidsymptomcheck.data.dao.SymptomDao;
import com.example.thyroidsymptomcheck.data.dao.MedSymptomDao;

import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;

import java.util.List;

public class SymptomRepository {
    private final MedSymptomDao medSymptomDao;
    private final SymptomDao sypmtomDao;

    public SymptomRepository(AppDatabase db){
        this.sypmtomDao = db.symptomDao();
        this.medSymptomDao = db.medSymptomDao();
    }
    public long insertSymptom(Symptom symptom){
        return sypmtomDao.insertSymptom(symptom);
    }
    public long insertMedSymptom(MedSymptom medSymptom){
        return medSymptomDao.insertMedSymptom(medSymptom);
    }

    int deleteMedSymptom(MedSymptom medSymptom){
        return medSymptomDao.deleteMedSymptom(medSymptom);
    }

    public List<Symptom> getAllSymptoms(){
        return sypmtomDao.getAllSymptoms();
    }
   public Symptom getSymptomById(int id){
        return sypmtomDao.getSymptomById(id);
   }
   public List<MedSymptom> getSymptomsForMedicine(int medId){
        return medSymptomDao.getSymptomsForMedicine(medId);
   }
    public List<MedSymptom> getAllMedSymptoms() {
        return medSymptomDao.getAll();
    }
    public List<MedSymptom> getAll(){
        return medSymptomDao.getAll();
    }


}
