package com.example.thyroidsymptomcheck.data.repository;

import androidx.lifecycle.LiveData;

import com.example.thyroidsymptomcheck.data.dao.ReferentResultDao;
import com.example.thyroidsymptomcheck.data.dao.UserDao;
import com.example.thyroidsymptomcheck.data.dao.UserSymptomDao;
import com.example.thyroidsymptomcheck.data.dao.UserMedDao;
import com.example.thyroidsymptomcheck.data.dao.LabResultDao;
import com.example.thyroidsymptomcheck.data.dao.SymptomLabLinkDao;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;

import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.ReferentResult;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.SymptomLabLink;
import com.example.thyroidsymptomcheck.data.entities.User;
import com.example.thyroidsymptomcheck.data.entities.UserMed;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;

import java.util.List;

public class UserRepository {
    private final UserDao userDao;
    private final UserSymptomDao userSymptomDao;
    private final UserMedDao userMedDao;
    private final LabResultDao labResultDao;
    private final ReferentResultDao referentResultDao;
    private final SymptomLabLinkDao symptomLabLinkDao;

    public UserRepository(AppDatabase db) {
        this.userDao = db.userDao();
        this.userSymptomDao = db.userSymptomDao();
        this.userMedDao = db.userMedDao();
        this.labResultDao = db.labResultDao();
        this.referentResultDao = db.referentResultDao();
        this.symptomLabLinkDao = db.symptomLabLinkDao();
    } // Тук ще добавяме методи един по един
    public long insertUser(User user){
        return userDao.insertUser(user);
    }
    public int updateUser(User user){
        return userDao.updateUser(user);
    }
    public int deleteUser(User user){
        return userDao.deleteUser(user);
    }
    public List<User> getAllUsers(){
        return userDao.getAllUsers();//може и да не ми трябва но за всеки случай
    }

    public List<LabResult> getResultsForUserByParameter(int userId, int paramId){
        return labResultDao.getResultsForUserByParameter(userId,paramId);
    }
    public ReferentResult getReferentForUser(int paramId, String gender, int age){
        return referentResultDao.getReferentForUser(paramId, gender, age);
    }
    public User getUserById (int id){
        return  userDao.getUserById(id);
    }
    public List<User> getUsersByDiagnosticType(String type){
        return userDao.getUsersByDiagnosticType(type);
    }
    public List<User> getUsersByGender(String gender){
        return userDao.getUsersByGender(gender);
    }
    public List<User> getUsersWithSurgery(){
        return userDao.getUsersWithSurgery();
    }
    public long insertUserMed(UserMed userMed) {
        return userMedDao.insertUserMed(userMed);
    }
    public int deleteUserMed(UserMed userMed){
        return userMedDao.deleteUserMed(userMed);
    }
    public List<UserMed> getMedsForUser(int userId){
        return userMedDao.getMedsForUser(userId);
    }
   public List<UserMed>getUserMedication(int userId, int medicineId){
        return userMedDao.getUserMedication(userId,medicineId);
   }
  public   List<UserMedWithDetails> getUserMedsWithDetails(int userId){
        return  userMedDao.getUserMedsWithDetails(userId);
  }
   public long insertUserSymptom(UserSymptom userSymptom){
        return userSymptomDao.insertUserSymptom(userSymptom);
    }
   public int deleteUserSymptom(UserSymptom userSymptom){
        return userSymptomDao.deleteUserSymptom(userSymptom);
   }
   public List<UserSymptom> getSymptomsForUserByDate(int userId, String date){
        return  userSymptomDao.getSymptomsForUserByDate(userId,date);
   }
   public  List<UserSymptom> getUserSymptomHistory(int userId, int symptomId){
        return userSymptomDao.getUserSymptomHistory(userId,symptomId);
   }
   public  List<UserSymptomWithDetails> getUserSymptomsWithDetails(int userId){
        return userSymptomDao.getUserSymptomsWithDetails(userId);
   }
    public  List<LabResultFullInfo> getLabResultsWithReference(int userId, String gender, int age){
        return labResultDao.getLabResultsWithReference(userId,gender,age);
    }
    public LiveData<User> getUserByEmail(String email) {
        return userDao.getUserByEmail(email);
    }
    public int exists(int userId, int symptomId) {
        return userSymptomDao.exists(userId, symptomId);
    }

    public List<String> getAllSymptomDates(int userId){
        return userSymptomDao.getAllSymptomDates(userId);
    }
    public List<UserSymptomWithDetails> getSymptomsForUserByDateWithDetails(int userId, String date) {
        return userSymptomDao.getSymptomsForUserByDateWithDetails(userId, date);
    }
    public List<UserSymptomWithDetails> getLatestSymptoms(int userId) {
        return userSymptomDao.getLatestSymptoms(userId);
    }
    public List<SymptomLabLink> getAllSymptomLabLinks() {
        return symptomLabLinkDao.getAll();
    }



}
