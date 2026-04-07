package com.example.thyroidsymptomcheck.data.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.thyroidsymptomcheck.data.dao.LabParameterDao;
import com.example.thyroidsymptomcheck.data.dao.LabResultDao;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.SymptomLabLink;
import com.example.thyroidsymptomcheck.data.entities.User;
import com.example.thyroidsymptomcheck.data.entities.UserMed;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;
import com.example.thyroidsymptomcheck.data.repository.UserRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserViewModel extends AndroidViewModel {

    private final UserRepository repo;
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    private final LabParameterDao labParameterDao;
    private final LabResultDao labResultDao;

    public UserViewModel(@NonNull Application app) {
        super(app);
        AppDatabase db = AppDatabase.getInstance(app);
        repo = new UserRepository(db);

        labParameterDao = db.labParameterDao();
        labResultDao = db.labResultDao();
    }

    public User getUser(int id) {
        return repo.getUserById(id);
    }

    public List<LabParameter> getAllParams() {
        return labParameterDao.getAllParameters();
    }

    public List<LabResult> getStats(int userId, int paramId) {
        return labResultDao.getResultsForUserByParameter(userId, paramId);
    }
    public List<UserSymptomWithDetails> getUserSymptoms(int id) {
        return repo.getUserSymptomsWithDetails(id);
    }

    public List<LabResultFullInfo> getUserLabs(int userId, String gender, int age) {
        return repo.getLabResultsWithReference(userId, gender, age);
    }

    public void deleteUser(User user) {
        executorService.execute(() -> repo.deleteUser(user));
    }

    public void insertUserMed(UserMed userMed) {
        executorService.execute(() -> repo.insertUserMed(userMed));
    }

    public void deleteUserMed(UserMed userMed) {
        executorService.execute(() -> repo.deleteUserMed(userMed));
    }

    public List<UserMed> getMedsForUser(int userId) {
        return repo.getMedsForUser(userId);
    }

    public List<UserMed> getUserMedication(int userId, int medicineId) {
        return repo.getUserMedication(userId, medicineId);
    }

    public List<UserMedWithDetails> getUserMedsWithDetails(int userId) {
        return repo.getUserMedsWithDetails(userId);
    }

    public void insertUserSymptom(UserSymptom userSymptom) {
        executorService.execute(() -> repo.insertUserSymptom(userSymptom));
    }

    public void deleteUserSymptom(UserSymptom userSymptom) {
        executorService.execute(() -> repo.deleteUserSymptom(userSymptom));
    }

    public List<UserSymptom> getSymptomsForUserByDate(int userId, String date) {
        return repo.getSymptomsForUserByDate(userId, date);
    }

    public List<String> getAllSymptomDates(int userId) {
        return repo.getAllSymptomDates(userId);
    }

    public List<UserSymptom> getUserSymptomHistory(int userId, int symptomId) {
        return repo.getUserSymptomHistory(userId, symptomId);
    }

    public LiveData<User> getUserByEmail(String email) {
        return repo.getUserByEmail(email);
    }

    public void insertUser(User user, Runnable onSuccess) {
        executorService.execute(() -> {
            repo.insertUser(user);
            if (onSuccess != null) {
                onSuccess.run();
            }
        });
    }

    public int exists(int userId, int symptomId) {
        return repo.exists(userId, symptomId);
    }

    public List<UserSymptomWithDetails> getSymptomsForUserByDateWithDetails(int userId, String date) {
        return repo.getSymptomsForUserByDateWithDetails(userId, date);
    }

    public List<UserSymptomWithDetails> getLatestSymptoms(int userId) {
        return repo.getLatestSymptoms(userId);
    }

    public List<SymptomLabLink> getAllSymptomLabLinks() {
        return repo.getAllSymptomLabLinks();
    }


}
