package com.example.thyroidsymptomcheck.data.repository;

import androidx.lifecycle.LiveData;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;

import com.example.thyroidsymptomcheck.data.dao.MedicineDao;
import com.example.thyroidsymptomcheck.data.dao.MedLabEffectDao;
import com.example.thyroidsymptomcheck.data.dao.MedSymptomDao;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;

import com.example.thyroidsymptomcheck.data.dto.MedicineLabEffectDetails;
import com.example.thyroidsymptomcheck.data.dto.MedicineSideEffect;

import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Medicine;


import java.util.List;

public class MedicineRepository {
    private final MedicineDao medicineDao;
    private final MedLabEffectDao medLabEffectDao;
    private final MedSymptomDao medSymptomDao;


    public MedicineRepository(AppDatabase db) {
        this.medicineDao = db.medicineDao();
        this.medLabEffectDao = db.medLabEffectDao();
        this.medSymptomDao = db.medSymptomDao();
    }

    public  long insertMedicine(Medicine medicine){
        return medicineDao.insertMedicine(medicine);
    }
   public int updateMedicine(Medicine medicine){
        return medicineDao.updateMedicine(medicine);
   }
   public int deleteMedicine(Medicine medicine){
        return medicineDao.deleteMedicine(medicine);
   }
    public Medicine getMedicine(int id){
        return medicineDao.getMedicineById(id);
    }


    public List<Medicine> searchMedicinesByName() {
        return medicineDao.getAllMedicines();
    }


    public List<Medicine> searchMedicinesByName(String keyword){
        return medicineDao.searchMedicinesByName(keyword);
    }

    public List<MedicineSideEffect> getSideEffectsForMedicine(int medId){
        return medicineDao.getSideEffectsForMedicine(medId);
    }

    public List<MedLabEffect> getMedicinesAffectingParameter(int paramId){
        return medLabEffectDao.getMedicinesAffectingParameter(paramId);
    }
    public long insertMedLabEffect(MedLabEffect effect){
        return medLabEffectDao.insertMedLabEffect(effect);
    }
    public int deleteMedLabEffect(MedLabEffect effect){
        return medLabEffectDao.deleteMedLabEffect(effect);
    }

    public List<MedSymptom> getMedicinesForSymptom(int symptomId){
        return medSymptomDao.getMedicinesForSymptom(symptomId);
    }
    public List<Medicine> getAllMedicines(){
        return medicineDao.getAllMedicines();
    }

}



