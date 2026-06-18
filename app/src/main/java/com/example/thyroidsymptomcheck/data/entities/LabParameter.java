package com.example.thyroidsymptomcheck.data.entities;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "lab_parameter")
public class LabParameter {

    @PrimaryKey(autoGenerate = true)
    public int parameterId;

    public String name;
    public String unit;
    public String description;
}
