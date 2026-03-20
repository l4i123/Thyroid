package com.example.thyroidsymptomcheck.data.entities;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "lab_parameter")
public class LabParameter {

    @PrimaryKey(autoGenerate = true)
    public int parameterId;   // уникален идентификатор

    public String name;       // TSH, FT4, Calcium
    public String unit;       // µIU/mL, pmol/L, mg/dL
    public String description; // кратко описание на показателя, примерно "Thyroid stimulating hormone"
}
