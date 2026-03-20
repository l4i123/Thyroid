package com.example.thyroidsymptomcheck.data.ViewModel;

import androidx.lifecycle.ViewModel;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.MedicineSideEffect;

import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.repository.MedicineRepository;

import com.example.thyroidsymptomcheck.data.dao.MedicineDao;

import java.util.List;

public class MedicineViewModel extends ViewModel {

    private final MedicineRepository repo;

    public MedicineViewModel(AppDatabase db) { //взима моята Room база
        repo = new MedicineRepository(db);// получава достъп до базата
    }

    public long insertMedicine(Medicine medicine){
        return repo.insertMedicine(medicine);
    }

    public int updateMedicine(Medicine medicine){
        return repo.updateMedicine(medicine);
    }

    public int deleteMedicine(Medicine medicine){
        return repo.deleteMedicine(medicine);
    }
    public List<Medicine> getAllMedicines() {
        return repo.searchMedicinesByName();
    }//върти всички от базата

    public Medicine getMedicine(int id) {
        return repo.getMedicine(id);
    }//ще върне точно от базата на точно ид
    public List<Medicine> searchMedicinesByName(String keyword){
        return repo.searchMedicinesByName(keyword);
    }

    public List<MedicineSideEffect> getSideEffectsForMedicine(int medId){
        return repo.getSideEffectsForMedicine(medId);
    }

    public List<MedLabEffect> getMedicinesAffectingParameter(int paramId){
        return repo.getMedicinesAffectingParameter(paramId);
    }
    public List<MedSymptom> getMedicinesForSymptom(int symptomId){
        return repo.getMedicinesForSymptom(symptomId);
    }
    public List<Medicine> getAll() {
        return repo.getAllMedicines();
    }

}
