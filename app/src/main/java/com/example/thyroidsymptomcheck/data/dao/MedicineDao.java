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
    //вкарване на медикамнти
    @Insert long insertMedicine(Medicine medicine);
    //промяна и ъпдейтане
    @Update int updateMedicine(Medicine medicine);
    //изтриване на медикаменти
    @Delete int deleteMedicine(Medicine medicine);
    //изписване на всички лекарства
    @Query("SELECT * FROM medicine")
    List<Medicine> getAllMedicines();

    //изписване на определено лекарство
    @Query("SELECT * FROM medicine WHERE medicineId = :id")
    Medicine getMedicineById(int id);
    //функция за търсака Лев=>Левотироксин т.е търси по име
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
