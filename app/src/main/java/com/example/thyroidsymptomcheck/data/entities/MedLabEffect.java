package com.example.thyroidsymptomcheck.data.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        tableName = "med_lab_effect",
        primaryKeys = {"medId", "parameterId"},
        foreignKeys = {
                @ForeignKey(
                        entity = Medicine.class,
                        parentColumns = "medicineId",
                        childColumns = "medId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = LabParameter.class,
                        parentColumns = "parameterId",
                        childColumns = "parameterId",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class MedLabEffect {



    public int medId;          // FK към Medicine
    public int parameterId;    // FK към LabParameter

    public String effect;      // пример: "INCREASE", "DECREASE", "NO_CHANGE"
    public String note;        // допълнителна информация, примерно "само при висока доза"

    public MedLabEffect() {
        this.medId = medId;
        this.parameterId = parameterId;
        this.effect = effect;
        this.note = note;
    }
}
