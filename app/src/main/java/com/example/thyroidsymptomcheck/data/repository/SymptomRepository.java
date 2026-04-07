package com.example.thyroidsymptomcheck.data.repository;

import androidx.lifecycle.LiveData;

import com.example.thyroidsymptomcheck.data.dao.MedSymptomDao;
import com.example.thyroidsymptomcheck.data.dao.SymptomDao;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Symptom;

import java.util.List;

public class SymptomRepository {
    private final MedSymptomDao medSymptomDao;
    private final SymptomDao symptomDao;

    public SymptomRepository(AppDatabase db){
        this.symptomDao = db.symptomDao();
        this.medSymptomDao = db.medSymptomDao();
    }
    
    public long insertSymptom(Symptom symptom){
        return symptomDao.insertSymptom(symptom);
    }
    
    public LiveData<List<Symptom>> getAllSymptomsLiveData(){
        return symptomDao.getAllSymptomsLiveData();
    }

    public List<Symptom> getAllSymptomsSync(){
        return symptomDao.getAllSymptomsSync();
    }
    
    public Symptom getSymptomById(int id){
        // Обновихме името на метода, за да съответства на DAO-то
        return symptomDao.findSymptomById(id);
    }
    
    public List<MedSymptom> getSymptomsForMedicine(int medId){
        return medSymptomDao.getSymptomsForMedicine(medId);
    }
    
    public List<MedSymptom> getAllMedSymptoms() {
        return medSymptomDao.getAll();
    }
}
