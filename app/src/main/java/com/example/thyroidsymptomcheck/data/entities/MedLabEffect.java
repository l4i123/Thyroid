package com.example.thyroidsymptomcheck.data.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;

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

    public int medId;
    public int parameterId;
    public String effect;
    public String note;

    public MedLabEffect() {}

    @Ignore
    public MedLabEffect(int medId, int parameterId, String effect) {
        this.medId = medId;
        this.parameterId = parameterId;
        this.effect = effect;
        this.note = "";
    }

    @Ignore
    public MedLabEffect(int medId, int parameterId, String effect, String note) {
        this.medId = medId;
        this.parameterId = parameterId;
        this.effect = effect;
        this.note = note;
    }
}
