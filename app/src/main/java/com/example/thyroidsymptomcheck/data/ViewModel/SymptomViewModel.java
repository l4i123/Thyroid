package com.example.thyroidsymptomcheck.data.ViewModel;

import androidx.lifecycle.ViewModel;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.repository.SymptomRepository;

import java.util.List;

public class SymptomViewModel extends ViewModel {

    private final SymptomRepository repo;

    public SymptomViewModel(AppDatabase db) {
        repo = new SymptomRepository(db);
    }

    public List<Symptom> getAllSymptoms() {
        return repo.getAllSymptoms();
    }
    public List<MedSymptom> getSymptomsForMedicine(int medId){
        return repo.getSymptomsForMedicine(medId);
    }
    public long insertSymptom(Symptom symptom){
        return repo.insertSymptom(symptom);
    }
    public long insertMedSymptom(MedSymptom medSymptom){
        return repo.insertMedSymptom(medSymptom);
    }
}
