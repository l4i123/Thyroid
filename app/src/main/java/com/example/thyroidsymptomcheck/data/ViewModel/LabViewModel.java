package com.example.thyroidsymptomcheck.data.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.repository.LabRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LabViewModel extends AndroidViewModel {

    private final LabRepository repo;
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    private final MutableLiveData<List<LabResultFullInfo>> labResults = new MutableLiveData<>();
    private final MutableLiveData<List<LabParameter>> allParameters = new MutableLiveData<>();

    public LabViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        repo = new LabRepository(db);
    }

    public LiveData<List<LabResultFullInfo>> getLabResults() {
        return labResults;
    }

    public LiveData<List<LabParameter>> getAllParameters() {
        return allParameters;
    }

    public void loadData(int userId, String gender, int age) {
        executorService.execute(() -> {
            List<LabResultFullInfo> results = repo.getLabResultsWithReference(userId, gender, age);
            labResults.postValue(results);
            
            List<LabParameter> params = repo.getAllParameters();
            allParameters.postValue(params);
        });
    }

    public void insertLabResult(LabResult result, Runnable onSuccess) {
        executorService.execute(() -> {
            repo.insertLabResult(result);
            if (onSuccess != null) onSuccess.run();
        });
    }

    public void updateLabResult(LabResult result, Runnable onSuccess) {
        executorService.execute(() -> {
            repo.updateLabResult(result);
            if (onSuccess != null) onSuccess.run();
        });
    }

    public void deleteLabResult(LabResult result, Runnable onSuccess) {
        executorService.execute(() -> {
            repo.deleteLabResult(result);
            if (onSuccess != null) onSuccess.run();
        });
    }
}
