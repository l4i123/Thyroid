package com.example.thyroidsymptomcheck.data.ViewModel;

import androidx.lifecycle.ViewModel;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.User;
import com.example.thyroidsymptomcheck.data.entities.UserMed;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;
import com.example.thyroidsymptomcheck.data.repository.UserRepository;

import java.util.List;

public class UserViewModel extends ViewModel {

    private final UserRepository repo;


    public UserViewModel(AppDatabase db) {
        repo = new UserRepository(db);
    }

    public User getUser(int id) {
        return repo.getUserById(id);
    }

    public List<UserSymptomWithDetails> getUserSymptoms(int id) {
        return repo.getUserSymptomsWithDetails(id);
    }

    public List<LabResultFullInfo> getUserLabs(int userId, String gender, int age) {
        return repo.getLabResultsWithReference(userId, gender, age);
    }
    public int deleteUser(User user){
        return repo.deleteUser(user);
    }//да си изтрие акаунта
    public long insertUserMed(UserMed userMed) {
        return repo.insertUserMed(userMed);
    }//da si vkara lekarstvata
    public int deleteUserMed(UserMed userMed){
        return repo.deleteUserMed(userMed);
    }//да махне тези които вече не ползва

    public List<UserMed> getMedsForUser(int userId){
        return repo.getMedsForUser(userId);
    }//да прегледа какво ползва
    public List<UserMed>getUserMedication(int userId, int medicineId){
        return repo.getUserMedication(userId,medicineId);
    }//да вземе точно определен
    public   List<UserMedWithDetails> getUserMedsWithDetails(int userId){
        return  repo.getUserMedsWithDetails(userId);
    }//да ги прегледа с детайлите
    public long insertUserSymptom(UserSymptom userSymptom){
        return repo.insertUserSymptom(userSymptom);
    }//да си вкара симптома
    public int deleteUserSymptom(UserSymptom userSymptom){
        return repo.deleteUserSymptom(userSymptom);
    }//симптома е отминал
    public List<UserSymptom> getSymptomsForUserByDate(int userId, String date){
        return  repo.getSymptomsForUserByDate(userId,date);
    }
    public List<String> getAllSymptomDates(int userId){
        return repo.getAllSymptomDates(userId);
    }
    //да ги прослети симптома по дата
    public  List<UserSymptom> getUserSymptomHistory(int userId, int symptomId){
        return repo.getUserSymptomHistory(userId,symptomId);
    }//да провери историята
    public User getUserByEmail(String email) {
        return repo.getUserByEmail(email);
    }
    public long insertUser(User user){
        return repo.insertUser(user);
    }


    public int exists(int userId, int symptomId, String date) {
        return repo.exists(userId, symptomId, date);
    }
    public List<UserSymptomWithDetails> getSymptomsForUserByDateWithDetails(int userId, String date) {
        return repo.getSymptomsForUserByDateWithDetails(userId, date);
    }
    public List<UserSymptomWithDetails> getLatestSymptoms(int userId) {
        return repo.getLatestSymptoms(userId);
    }





}
