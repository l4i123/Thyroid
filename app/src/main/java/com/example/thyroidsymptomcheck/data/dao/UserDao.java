package com.example.thyroidsymptomcheck.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.User;

import java.util.List;
@Dao
public interface UserDao {
    @Insert long insertUser(User user);
    @Update int updateUser(User user);
    @Delete int deleteUser(User user);


    @Query("SELECT * FROM user") List<User> getAllUsers();
    @Query("SELECT * FROM user WHERE userId = :id LIMIT 1")// селектира потребителите
    User getUserById(int id);
    @Query("SELECT * FROM user WHERE diagnosticType = :type")//селектира по диагноза
    List<User> getUsersByDiagnosticType(String type);
    @Query("SELECT * FROM user WHERE gender = :gender")//връща пол
    List<User> getUsersByGender(String gender);
    @Query("SELECT * FROM user WHERE surgery = 1")//връща дали е имало операция
    List<User> getUsersWithSurgery();
    @Query("SELECT * FROM User WHERE email = :email LIMIT 1")
    LiveData<User> getUserByEmail(String email);//за логин




}
