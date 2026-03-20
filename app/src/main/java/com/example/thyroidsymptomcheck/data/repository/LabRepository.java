package com.example.thyroidsymptomcheck.data.repository;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Update;

import com.example.thyroidsymptomcheck.data.dao.MedLabEffectDao;
import com.example.thyroidsymptomcheck.data.dao.MedicineDao;
import com.example.thyroidsymptomcheck.data.dao.LabParameterDao;
import com.example.thyroidsymptomcheck.data.dao.LabResultDao;

import com.example.thyroidsymptomcheck.data.dao.ReferentResultDao;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;

import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.LabResultWithParameter;
import com.example.thyroidsymptomcheck.data.dto.MedicineLabEffectDetails;

import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.entities.ReferentResult;

import java.util.List;


public class LabRepository {
    private final LabResultDao labResultDao;
    private final LabParameterDao labParameterDao;
    private final MedicineDao medicineDao;
    private final MedLabEffectDao medLabEffectDao;
    private final ReferentResultDao referentResultDao;
    public LabRepository(AppDatabase db){
        this.labResultDao = db.labResultDao();
        this.labParameterDao = db.labParameterDao();
        this.medicineDao = db.medicineDao();
        this.medLabEffectDao = db.medLabEffectDao();
        this.referentResultDao = db.referentResultDao();

    }
    public long insertLabParameter(LabParameter parameter){
        return labParameterDao.insertLabParameter(parameter);
    }
   public  int updateLabParameter(LabParameter parameter){
        return labParameterDao.updateLabParameter(parameter);
   }
    public int deleteLabParameter(LabParameter parameter){
        return labParameterDao.deleteLabParameter(parameter);
    }
    public List<LabParameter> getAllParameters(){
        return labParameterDao.getAllParameters();
    }// да излизат всички като списък
    public LabParameter getParameterById(int id){
        return labParameterDao.getParameterById(id);
    }
    public long insertLabResult(LabResult result){
        return labResultDao.insertLabResult(result);
    }//да ако са кръвните не референтни стойности
    public int updateLabResult(LabResult result){
        return labResultDao.updateLabResult(result);
    }//да за да променя стойностите които вече следи
    public int deleteLabResult(LabResult result){
        return labResultDao.deleteLabResult(result);
    }//да ако вече не се интересува от тях


   public List<MedicineLabEffectDetails> getLabEffectsForMedicine(int medId){
        return medicineDao.getLabEffectsForMedicine(medId);
   }
    public List<MedLabEffect> getAllMedLabEffects() {
        return medLabEffectDao.getAll();
    }


    public List<LabResultFullInfo> getLabResultsWithReference(int userId, String gender, int age) {
        return labResultDao.getLabResultsWithReference(userId, gender, age);
    }

    public List<LabResultWithParameter> getLabResultsWithDetails(int userId){
        return labResultDao.getLabResultsWithDetails(userId);
    }
    public long insertReferentResult(ReferentResult result){
        return referentResultDao.insertReferentResult(result);
    }
    public int updateReferentResult(ReferentResult result){
        return referentResultDao.updateReferentResult(result);
    }
    public int deleteReferentResult(ReferentResult result){
        return referentResultDao.deleteReferentResult(result);
    }



}
