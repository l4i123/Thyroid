package com.example.thyroidsymptomcheck.data.entities;
import androidx.room.ForeignKey;
import androidx.room.Entity;
import androidx.room.Index;

@Entity(
        tableName = "med_symptom",
        primaryKeys = {"medId", "symptomId"},
        foreignKeys = {
                @ForeignKey(entity = Medicine.class,
                        parentColumns = "medicineId",
                        childColumns = "medId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Symptom.class,
                        parentColumns = "symptomId",
                        childColumns = "symptomId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("medId"),
                @Index("symptomId")
        }
)
public class MedSymptom {
    public int medId;
    public int symptomId;
    public String probability;

    public MedSymptom(long levothyroxineId, int palpitationsId, String high) {
        this.medId = medId;
        this.symptomId = symptomId;
        this.probability = probability;
    }
    public MedSymptom() {} // Room-friendly empty constructor

}

