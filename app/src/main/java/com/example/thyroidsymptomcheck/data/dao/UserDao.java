package com.example.thyroidsymptomcheck.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.entities.User;

import java.util.List;

@Dao
public interface UserDao {
    @Insert
    long insertUser(User user);

    @Update
    int updateUser(User user);

    @Delete
    int deleteUser(User user);

    @Query("SELECT * FROM user")
    List<User> getAllUsers();

    @Query("SELECT * FROM user WHERE userId = :id LIMIT 1")
    User getUserById(int id);

    @Query("SELECT * FROM user WHERE diagnosticType = :type")
    List<User> getUsersByDiagnosticType(String type);

    @Query("SELECT * FROM user WHERE gender = :gender")
    List<User> getUsersByGender(String gender);

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    LiveData<User> getUserByEmail(String email);

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    User getUserByEmailSync(String email);
}
