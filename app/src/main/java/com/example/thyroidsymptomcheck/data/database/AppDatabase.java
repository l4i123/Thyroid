package com.example.thyroidsymptomcheck.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.thyroidsymptomcheck.data.dao.LabParameterDao;
import com.example.thyroidsymptomcheck.data.dao.LabResultDao;
import com.example.thyroidsymptomcheck.data.dao.MedLabEffectDao;
import com.example.thyroidsymptomcheck.data.dao.MedSymptomDao;
import com.example.thyroidsymptomcheck.data.dao.MedicineDao;
import com.example.thyroidsymptomcheck.data.dao.SymptomDao;
import com.example.thyroidsymptomcheck.data.dao.UserMedDao;
import com.example.thyroidsymptomcheck.data.dao.UserSymptomDao;
import com.example.thyroidsymptomcheck.data.dao.ReferentResultDao;
import com.example.thyroidsymptomcheck.data.dao.UserDao;

import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.entities.ReferentResult;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.User;
import com.example.thyroidsymptomcheck.data.entities.UserMed;
import com.example.thyroidsymptomcheck.data.entities.UserSymptom;

import java.util.List;
import java.util.concurrent.Executors;

@Database(entities = {
        User.class,
        LabParameter.class,
        LabResult.class,
        Medicine.class,
        MedLabEffect.class,
        MedSymptom.class,
        ReferentResult.class,
        Symptom.class,
        UserMed.class,
        UserSymptom.class
}, version =4)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase INSTANCE;

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "thyroid_db"
                    )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .addCallback(seedCallback)   // ← ВАЖНО!
                    .build();
        }
        return INSTANCE;
    }

    // DAO-та
    public abstract UserDao userDao();
    public abstract UserSymptomDao userSymptomDao();
    public abstract UserMedDao userMedDao();
    public abstract LabResultDao labResultDao();
    public abstract ReferentResultDao referentResultDao();
    public abstract MedicineDao medicineDao();
    public abstract MedLabEffectDao medLabEffectDao();
    public abstract MedSymptomDao medSymptomDao();
    public abstract LabParameterDao labParameterDao();
    public abstract SymptomDao symptomDao();

    // SEED CALLBACK – добавя начални симптоми при първо стартиране
    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            Executors.newSingleThreadExecutor().execute(() -> {

                AppDatabase database = INSTANCE;

                // =====================
                // SEED: SYMPTOMS
                // =====================
                String[] symptoms = {
                        "Умора",
                        "Студени крайници",
                        "Косопад",
                        "Суха кожа",
                        "Запек",
                        "Отслабване",
                        "Надебеляване",
                        "Учестено сърцебиене",
                        "Тревожност"
                };

                for (String s : symptoms) {
                    Symptom symptom = new Symptom();
                    symptom.symptomName = s;
                    database.symptomDao().insertSymptom(symptom);
                }

                // Взимаме ID-тата
                List<Symptom> allSymptoms = database.symptomDao().getAllSymptoms();

                int fatigueId = 0, coldId = 0, hairId = 0, drySkinId = 0, constipationId = 0,
                        weightLossId = 0, weightGainId = 0, palpitationsId = 0, anxietyId = 0;

                for (Symptom s : allSymptoms) {
                    switch (s.symptomName) {
                        case "Умора": fatigueId = s.symptomId; break;
                        case "Студени крайници": coldId = s.symptomId; break;
                        case "Косопад": hairId = s.symptomId; break;
                        case "Суха кожа": drySkinId = s.symptomId; break;
                        case "Запек": constipationId = s.symptomId; break;
                        case "Отслабване": weightLossId = s.symptomId; break;
                        case "Надебеляване": weightGainId = s.symptomId; break;
                        case "Учестено сърцебиене": palpitationsId = s.symptomId; break;
                        case "Тревожност": anxietyId = s.symptomId; break;
                    }
                }

                // =====================
                // SEED: LAB PARAMETERS
                // =====================
                LabParameter p1 = new LabParameter();
                p1.name = "TSH"; p1.unit = "µIU/mL";
                p1.description = "Thyroid Stimulating Hormone";
                database.labParameterDao().insertLabParameter(p1);

                LabParameter p2 = new LabParameter();
                p2.name = "FT4"; p2.unit = "pmol/L";
                p2.description = "Free Thyroxine";
                database.labParameterDao().insertLabParameter(p2);

                LabParameter p3 = new LabParameter();
                p3.name = "FT3"; p3.unit = "pmol/L";
                p3.description = "Free Triiodothyronine";
                database.labParameterDao().insertLabParameter(p3);

                LabParameter p4 = new LabParameter();
                p4.name = "Total T3"; p4.unit = "nmol/L";
                p4.description = "Total Triiodothyronine";
                database.labParameterDao().insertLabParameter(p4);

                LabParameter p5 = new LabParameter();
                p5.name = "Total T4"; p5.unit = "nmol/L";
                p5.description = "Total Thyroxine";
                database.labParameterDao().insertLabParameter(p5);

                LabParameter p6 = new LabParameter();
                p6.name = "Anti-TPO"; p6.unit = "IU/mL";
                p6.description = "Anti Thyroid Peroxidase Antibodies";
                database.labParameterDao().insertLabParameter(p6);

                LabParameter p7 = new LabParameter();
                p7.name = "Anti-TG"; p7.unit = "IU/mL";
                p7.description = "Anti Thyroglobulin Antibodies";
                database.labParameterDao().insertLabParameter(p7);

                LabParameter p8 = new LabParameter();
                p8.name = "Vitamin D"; p8.unit = "ng/mL";
                p8.description = "Vitamin D 25-OH";
                database.labParameterDao().insertLabParameter(p8);

                LabParameter p9 = new LabParameter();
                p9.name = "Calcium"; p9.unit = "mmol/L";
                p9.description = "Calcium Level";
                database.labParameterDao().insertLabParameter(p9);

                LabParameter p10 = new LabParameter();
                p10.name = "Magnesium"; p10.unit = "mmol/L";
                p10.description = "Magnesium Level";
                database.labParameterDao().insertLabParameter(p10);

                // =====================
                // SEED: REFERENT VALUES
                // =====================
                class RefInserter {
                    void insert(int paramId, String gender, int minAge, int maxAge, double min, double max) {
                        ReferentResult r = new ReferentResult();
                        r.paramId = paramId;
                        r.gender = gender;
                        r.minAge = minAge;
                        r.maxAge = maxAge;
                        r.min = min;
                        r.max = max;
                        database.referentResultDao().insertReferentResult(r);
                    }
                }
                RefInserter ref = new RefInserter();

                ref.insert(1, "female", 18, 60, 0.4, 4.0);
                ref.insert(1, "male", 18, 60, 0.3, 3.8);

                ref.insert(2, "female", 18, 60, 12, 22);
                ref.insert(2, "male", 18, 60, 10, 20);

                ref.insert(3, "female", 18, 60, 3.1, 6.8);
                ref.insert(3, "male", 18, 60, 3.0, 6.5);

                ref.insert(4, "female", 18, 60, 1.2, 2.8);
                ref.insert(4, "male", 18, 60, 1.1, 2.7);

                ref.insert(5, "female", 18, 60, 60, 120);
                ref.insert(5, "male", 18, 60, 55, 110);

                ref.insert(6, "female", 18, 60, 0, 35);
                ref.insert(6, "male", 18, 60, 0, 35);

                ref.insert(7, "female", 18, 60, 0, 40);
                ref.insert(7, "male", 18, 60, 0, 40);

                ref.insert(8, "female", 18, 60, 20, 50);
                ref.insert(8, "male", 18, 60, 20, 50);

                ref.insert(9, "female", 18, 60, 2.1, 2.6);
                ref.insert(9, "male", 18, 60, 2.1, 2.6);

                ref.insert(10, "female", 18, 60, 0.65, 1.05);
                ref.insert(10, "male", 18, 60, 0.70, 1.10);

                // =====================
                // SEED: MEDICINES
                // =====================
                Medicine m1 = new Medicine();
                m1.medName = "Levothyroxine";
                m1.description = "Синтетичен T4 хормон. Използва се при хипотиреоидизъм.";
                long levothyroxineId = database.medicineDao().insertMedicine(m1);

                Medicine m2 = new Medicine();
                m2.medName = "Vitamin D";
                m2.description = "Подпомага костите, имунитета и калциевия баланс.";
                long vitaminDId = database.medicineDao().insertMedicine(m2);

                Medicine m3 = new Medicine();
                m3.medName = "Calcium";
                m3.description = "Минерал, важен за нерви, мускули и кости.";
                long calciumId = database.medicineDao().insertMedicine(m3);

                Medicine m4 = new Medicine();
                m4.medName = "Iodine";
                m4.description = "Необходим за синтез на T3 и T4.";
                long iodineId = database.medicineDao().insertMedicine(m4);

                Medicine m5 = new Medicine();
                m5.medName = "Magnesium";
                m5.description = "Минерал, важен за нервната система и мускулите.";
                long magnesiumId = database.medicineDao().insertMedicine(m5);

                // =====================
                // SEED: MED → SYMPTOM
                // =====================
                database.medSymptomDao().insertMedSymptom(new MedSymptom(levothyroxineId, palpitationsId, "high"));
                database.medSymptomDao().insertMedSymptom(new MedSymptom(levothyroxineId, anxietyId, "medium"));
                database.medSymptomDao().insertMedSymptom(new MedSymptom(levothyroxineId, weightLossId, "medium"));

                database.medSymptomDao().insertMedSymptom(new MedSymptom(vitaminDId, fatigueId, "low"));
                database.medSymptomDao().insertMedSymptom(new MedSymptom(vitaminDId, drySkinId, "low"));

                database.medSymptomDao().insertMedSymptom(new MedSymptom(calciumId, constipationId, "medium"));
                database.medSymptomDao().insertMedSymptom(new MedSymptom(calciumId, fatigueId, "low"));

                database.medSymptomDao().insertMedSymptom(new MedSymptom(iodineId, palpitationsId, "medium"));
                database.medSymptomDao().insertMedSymptom(new MedSymptom(iodineId, anxietyId, "medium"));

                database.medSymptomDao().insertMedSymptom(new MedSymptom(magnesiumId, fatigueId, "low"));
                database.medSymptomDao().insertMedSymptom(new MedSymptom(magnesiumId, coldId, "low"));


            });
        }
    };

}
