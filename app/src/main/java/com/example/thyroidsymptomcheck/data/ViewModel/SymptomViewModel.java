package com.example.thyroidsymptomcheck.data.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.repository.SymptomRepository;

import java.util.List;

public class SymptomViewModel extends AndroidViewModel {

    private final LiveData<List<Symptom>> allSymptoms;

    public SymptomViewModel(@NonNull Application app) {
        super(app);
        AppDatabase db = AppDatabase.getInstance(app);
        SymptomRepository repo = new SymptomRepository(db);
        
        // Сега директно взимаме LiveData от репозиторито. 
        // Room автоматично ще обнови този списък веднага щом данните се появят в базата.
        this.allSymptoms = repo.getAllSymptomsLiveData();
    }

    public LiveData<List<Symptom>> getAllSymptoms() {
        return allSymptoms;
    }
}
