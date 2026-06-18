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
import com.example.thyroidsymptomcheck.util.ReminderHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserViewModel extends AndroidViewModel {

    private final UserRepository repo;
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    private final LabParameterDao labParameterDao;
    private final LabResultDao labResultDao;
    private final Application application;

    public UserViewModel(@NonNull Application app) {
        super(app);
        this.application = app;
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

    public void insertUserMed(UserMed userMed, String medName) {
        executorService.execute(() -> {
            long id = repo.insertUserMed(userMed);
            if (userMed.isReminderEnabled && userMed.reminderTime != null) {
                ReminderHelper.scheduleReminder(application, (int) id, medName, userMed.reminderTime);
            }
        });
    }

    public void updateUserMed(UserMed userMed, String medName) {
        executorService.execute(() -> {
            repo.updateUserMed(userMed);
            if (userMed.isReminderEnabled && userMed.reminderTime != null) {
                ReminderHelper.scheduleReminder(application, userMed.userMedId, medName, userMed.reminderTime);
            } else {
                ReminderHelper.cancelReminder(application, userMed.userMedId);
            }
        });
    }

    public void deleteUserMed(UserMed userMed) {
        executorService.execute(() -> {
            ReminderHelper.cancelReminder(application, userMed.userMedId);
            repo.deleteUserMed(userMed);
        });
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

    public void getUserByEmailSync(String email, OnUserFoundListener listener) {
        executorService.execute(() -> {
            User user = repo.getUserByEmailSync(email);
            if (listener != null) {
                listener.onUserFound(user);
            }
        });
    }

    public interface OnUserFoundListener {
        void onUserFound(User user);
    }

    public interface OnUserInsertedListener {
        void onInserted(long id);
    }

    public void insertUser(User user, OnUserInsertedListener callback) {
        executorService.execute(() -> {
            long id = repo.insertUser(user);
            user.userId = (int) id;
            if (callback != null) {
                callback.onInserted(id);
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
