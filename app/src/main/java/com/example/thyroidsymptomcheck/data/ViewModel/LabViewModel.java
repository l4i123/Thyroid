package com.example.thyroidsymptomcheck.data.ViewModel;

import androidx.lifecycle.ViewModel;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.LabResultWithParameter;
import com.example.thyroidsymptomcheck.data.dto.MedicineLabEffectDetails;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.repository.LabRepository;

import java.util.List;

public class LabViewModel extends ViewModel {

    private final LabRepository repo;

    public LabViewModel(AppDatabase db) {
        repo = new LabRepository(db);
    }

    public List<LabResultWithParameter> getLabResultsWithDetails(int userId) {
        return repo.getLabResultsWithDetails(userId);
    }

    public long insertLabResult(LabResult result){
        return repo.insertLabResult(result);
    }

    public int updateLabResult(LabResult result){
        return repo.updateLabResult(result);
    }

    public int deleteLabResult(LabResult result){
        return repo.deleteLabResult(result);
    }
    public List<LabResultFullInfo> getLabResultsWithReference(int userId, String gender, int age) {
        return repo.getLabResultsWithReference(userId, gender, age);
    }
}
