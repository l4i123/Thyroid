package com.example.thyroidsymptomcheck.data.ViewModel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.repository.MedicineRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MedicineViewModel extends AndroidViewModel {
    private final MedicineRepository repo;
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    private final MutableLiveData<List<Medicine>> allMedicines = new MutableLiveData<>();

    public MedicineViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        repo = new MedicineRepository(db);
        refreshMedicines();

    }

    public LiveData<List<Medicine>> getAllMedicines() {
        return allMedicines;
    }

    public void refreshMedicines() {
        executorService.execute(() -> {
            allMedicines.postValue(repo.searchMedicinesByName());
        });
    }

    // Добавяме този метод, за да връщаме ID-то на новото лекарство
    public long insertMedicineSync(Medicine m) {
        return repo.insertMedicine(m);
    }

    public void insertMedicine(Medicine m) {
        executorService.execute(() -> {
            repo.insertMedicine(m);
            refreshMedicines();
        });
    }

    public void updateMedicine(Medicine m) {
        executorService.execute(() -> {
            repo.updateMedicine(m);
            refreshMedicines();
        });
    }

    public void deleteMedicine(Medicine m) {
        executorService.execute(() -> {
            repo.deleteMedicine(m);
            refreshMedicines();
        });
    }
}
