package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity (tableName = "user")
public class User {
    @PrimaryKey (autoGenerate = true)
    public int userId;
    public int age;
    public String gender;
    public boolean surgery;
    public String diagnosticType;
    public String email;
    public String password;
    public String salt;

}
