package com.example.thyroidsymptomcheck.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.thyroidsymptomcheck.data.dto.MedicineLabEffectDetails;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.dto.MedicineSideEffect;

import java.util.List;

@Dao
public interface MedicineDao {
    
    @Insert
    long insertMedicine(Medicine medicine);

    @Update
    int updateMedicine(Medicine medicine);

    @Delete
    int deleteMedicine(Medicine medicine);

    @Query("SELECT * FROM Medicine")
    List<Medicine> getAllMedicines();


    @Query("SELECT * FROM medicine WHERE medicineId = :id")
    Medicine getMedicineById(int id);

    @Query("SELECT * FROM medicine WHERE medName LIKE '%' || :keyword || '%'")
    List<Medicine> searchMedicinesByName(String keyword);

    @Query("SELECT m.medName, s.symptomName, ms.probability " +
            "FROM med_symptom AS ms " +
            "JOIN medicine AS m ON ms.medId = m.medicineId " +
            "JOIN symptom AS s ON ms.symptomId = s.symptomId " +
            "WHERE ms.medId = :medId")
    List<MedicineSideEffect> getSideEffectsForMedicine(int medId);

    @Query("SELECT m.medName, lp.name, mle.effect, mle.note " +
            "FROM med_lab_effect AS mle " +
            "JOIN medicine AS m ON mle.medId = m.medicineId " +
            "JOIN lab_parameter AS lp ON mle.parameterId = lp.parameterId " +
            "WHERE mle.medId = :medId")
    List<MedicineLabEffectDetails> getLabEffectsForMedicine(int medId);
}
