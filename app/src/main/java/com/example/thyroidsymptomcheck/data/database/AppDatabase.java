package com.example.thyroidsymptomcheck.data.database;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.thyroidsymptomcheck.data.dao.*;
import com.example.thyroidsymptomcheck.data.entities.*;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {
        User.class, LabParameter.class, LabResult.class, Medicine.class,
        MedLabEffect.class, MedSymptom.class, ReferentResult.class,
        Symptom.class, UserMed.class, UserSymptom.class, SymptomLabLink.class
}, version = 23)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;


    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {

                    RoomDatabase.Builder<AppDatabase> builder =
                            Room.databaseBuilder(
                                            context.getApplicationContext(),
                                            AppDatabase.class,
                                            "thyroid_db"
                                    )
                                    .fallbackToDestructiveMigration()
                                    .allowMainThreadQueries();


                    if (!isRunningTest()) {
                        builder.addCallback(seedCallback);
                    }

                    INSTANCE = builder.build();
                }
            }
        }
        return INSTANCE;
    }

    public static boolean isRunningTest() {
        return Build.FINGERPRINT.contains("robolectric")
                || Build.FINGERPRINT.contains("generic")
                || Build.FINGERPRINT.contains("sdk_gphone"); // ← ДОБАВИ ТОВА
    }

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
    public abstract SymptomLabLinkDao symptomLabLinkDao();

    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            databaseExecutor.execute(() -> {
                AppDatabase database = INSTANCE;
                if (database == null) return;

                try {
                    //Ако базата вече има симптоми, не пълним нищо
                    if (!database.symptomDao().getAllSymptomsSync().isEmpty()) return;

                    Log.d("AppDatabase", "Smart Seeding Started...");

                    // 1. СИМПТОМИ С ОПИСАНИЯ
                    addSymptom(database, "Умора", "Намалена енергия, често при хипотиреоидизъм и дефицит на витамин D.");
                    addSymptom(database, "Студени крайници", "Забавен метаболизъм при хипотиреоидизъм.");
                    addSymptom(database, "Косопад", "Хормонален дисбаланс, често при хипотиреоидизъм.");
                    addSymptom(database, "Суха кожа", "Недостатъчни щитовидни хормони или дефицит на витамин D.");
                    addSymptom(database, "Запек", "Забавена перисталтика при хипотиреоидизъм.");
                    addSymptom(database, "Надебеляване", "Забавен метаболизъм при хипотиреоидизъм.");
                    addSymptom(database, "Подуване на лице", "Задържане на течности при хипотиреоидизъм.");

                    addSymptom(database, "Отслабване", "Ускорен метаболизъм при хипертиреоидизъм.");
                    addSymptom(database, "Учестено сърцебиене", "Повишена сърдечна активност при хипертиреоидизъм.");
                    addSymptom(database, "Тревожност", "Свръхактивна щитовидна жлеза.");
                    addSymptom(database, "Безсъние", "Хормонален дисбаланс или магнезиев дефицит.");
                    addSymptom(database, "Треперене", "Повишена нервна възбудимост при хипертиреоидизъм.");
                    addSymptom(database, "Изпотяване", "Повишен метаболизъм при хипертиреоидизъм.");

                    addSymptom(database, "Мускулни крампи", "Дефицит на магнезий или калций.");
                    addSymptom(database, "Нервност", "Често при магнезиев дефицит.");
                    addSymptom(database, "Слабост", "Електролитен дисбаланс, често при калциев дефицит.");
                    addSymptom(database, "Изтръпване", "Може да е признак на калциев дефицит.");
                    addSymptom(database, "Мравучкане", "Често усещане при ниски нива на калций.");
                    addSymptom(database, "Чупливи нокти", "Възможен дефицит на калций.");
                    addSymptom(database, "Мускулни спазми", "Често при сериозен дефицит на калций.");

                    addSymptom(database, "Депресия", "Често при дефицит на витамин D.");
                    addSymptom(database, "Болки в кости", "Нисък витамин D.");

                    addSymptom(database, "Главоболие", "Може да е свързано с магнезиев дефицит.");
                    addSymptom(database, "Сухи очи", "Възможен дефицит на витамин D или автоимунен процес.");

                    List<Symptom> allS = database.symptomDao().getAllSymptomsSync();

                    int fatigue = findId(allS, "Умора");
                    int cold = findId(allS, "Студени крайници");
                    int hair = findId(allS, "Косопад");
                    int drySkin = findId(allS, "Суха кожа");
                    int constipation = findId(allS, "Запек");
                    int weightLoss = findId(allS, "Отслабване");
                    int weightGain = findId(allS, "Надебеляване");
                    int faceSwelling = findId(allS, "Подуване на лице");

                    int palpitations = findId(allS, "Учестено сърцебиене");
                    int anxiety = findId(allS, "Тревожност");
                    int insomnia = findId(allS, "Безсъние");
                    int tremor = findId(allS, "Треперене");
                    int sweating = findId(allS, "Изпотяване");

                    int cramps = findId(allS, "Мускулни крампи");
                    int nervousness = findId(allS, "Нервност");
                    int weakness = findId(allS, "Слабост");
                    int tingling = findId(allS, "Изтръпване");
                    int prickling = findId(allS, "Мравучкане");
                    int brittleNails = findId(allS, "Чупливи нокти");
                    int muscleSpasms = findId(allS, "Мускулни спазми");

                    int depression = findId(allS, "Депресия");
                    int bonePain = findId(allS, "Болки в кости");


                    int headache = findId(allS, "Главоболие");
                    int dryEyes = findId(allS, "Сухи очи");

                    // 2. ЛАБОРАТОРНИ ПАРАМЕТРИ
                    long tsh = insertLabParam(database, "TSH", "µIU/mL", "Тиреостимулиращ хормон.");
                    long ft4 = insertLabParam(database, "FT4", "pmol/L", "Свободен тироксин.");
                    long ft3 = insertLabParam(database, "FT3", "pmol/L", "Свободен трийодтиронин.");
                    long totalT3 = insertLabParam(database, "Total T3", "nmol/L", "Общ трийодтиронин.");
                    long totalT4 = insertLabParam(database, "Total T4", "nmol/L", "Общ тироксин.");
                    long antiTPO = insertLabParam(database, "Anti-TPO", "IU/mL", "Антитела срещу TPO.");
                    long antiTG = insertLabParam(database, "Anti-TG", "IU/mL", "Антитела срещу TG.");
                    long vitD = insertLabParam(database, "Vitamin D", "ng/mL", "Витамин D 25-OH.");
                    long calcium = insertLabParam(database, "Calcium", "mmol/L", "Калций.");
                    long magnesium = insertLabParam(database, "Magnesium", "mmol/L", "Магнезий.");

                    // 3. РЕФЕРЕНТНИ СТОЙНОСТИ
                    // TSH
                    insertRef(database, (int)tsh, "female", 18, 99, 0.4, 4.0);
                    insertRef(database, (int)tsh, "male",   18, 99, 0.4, 4.0);

                    // FT4
                    insertRef(database, (int)ft4, "female", 18, 99, 12, 22);
                    insertRef(database, (int)ft4, "male",   18, 99, 12, 22);

                    // FT3
                    insertRef(database, (int)ft3, "female", 18, 99, 3.1, 6.8);
                    insertRef(database, (int)ft3, "male",   18, 99, 3.1, 6.8);

                    // Total T3
                    insertRef(database, (int)totalT3, "female", 18, 99, 1.2, 2.8);
                    insertRef(database, (int)totalT3, "male",   18, 99, 1.1, 2.7);

                    // Total T4
                    insertRef(database, (int)totalT4, "female", 18, 99, 60, 120);
                    insertRef(database, (int)totalT4, "male",   18, 99, 55, 110);

                    // Anti-TPO
                    insertRef(database, (int)antiTPO, "female", 18, 99, 0, 35);
                    insertRef(database, (int)antiTPO, "male",   18, 99, 0, 35);

                    // Anti-TG
                    insertRef(database, (int)antiTG, "female", 18, 99, 0, 40);
                    insertRef(database, (int)antiTG, "male",   18, 99, 0, 40);

                    // Vitamin D
                    insertRef(database, (int)vitD, "female", 18, 99, 30, 100);
                    insertRef(database, (int)vitD, "male",   18, 99, 30, 100);

                    // Calcium
                    insertRef(database, (int)calcium, "female", 18, 99, 2.1, 2.6);
                    insertRef(database, (int)calcium, "male",   18, 99, 2.1, 2.6);

                    // Magnesium
                    insertRef(database, (int)magnesium, "female", 18, 99, 0.65, 1.05);
                    insertRef(database, (int)magnesium, "male",   18, 99, 0.70, 1.10);

                    // 4. ЛЕКАРСТВА
                    long levo = database.medicineDao().insertMedicine(new Medicine("Levothyroxine", "Синтетичен T4 хормон."));
                    long thiamazole = database.medicineDao().insertMedicine(new Medicine("Thiamazole", "Тиреостатик."));
                    long iodine = database.medicineDao().insertMedicine(new Medicine("Iodine", "Необходим за синтез на T3/T4."));
                    long magSupplement = database.medicineDao().insertMedicine(new Medicine("Magnesium supplement", "Попълва магнезий."));
                    long calciumSupplement = database.medicineDao().insertMedicine(new Medicine("Calcium supplement", "Попълва калций."));

                    // Логика за OptimizationSolver
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)levo, fatigue, "treatment"));
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)levo, weightGain, "treatment"));
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)thiamazole, palpitations, "treatment"));
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)magSupplement, cramps, "treatment"));
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)calciumSupplement, weakness, "treatment"));
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)calciumSupplement, muscleSpasms, "treatment"));
                    database.medSymptomDao().insertMedSymptom(new MedSymptom((int)calciumSupplement, tingling, "treatment"));

                    // Лекарство
                    database.medLabEffectDao().insertMedLabEffect(new MedLabEffect((int)levo, (int)tsh, "decrease"));
                    database.medLabEffectDao().insertMedLabEffect(new MedLabEffect((int)levo, (int)ft4, "increase"));
                    database.medLabEffectDao().insertMedLabEffect(new MedLabEffect((int)magSupplement, (int)magnesium, "increase"));
                    database.medLabEffectDao().insertMedLabEffect(new MedLabEffect((int)calciumSupplement, (int)calcium, "increase"));

                    // 5. УМНИ ВРЪЗКИ
                    addSymptomLabLink(database, fatigue, (int)tsh, "high");
                    addSymptomLabLink(database, drySkin, (int)tsh, "high");
                    addSymptomLabLink(database, cold, (int)tsh, "high");
                    addSymptomLabLink(database, weightGain, (int)tsh, "high");
                    addSymptomLabLink(database, hair, (int)tsh, "high");
                    addSymptomLabLink(database, constipation, (int)tsh, "high");
                    addSymptomLabLink(database, faceSwelling, (int)tsh, "high");


                    addSymptomLabLink(database, weightLoss, (int)tsh, "low");
                    addSymptomLabLink(database, palpitations, (int)ft3, "high");
                    addSymptomLabLink(database, anxiety, (int)ft3, "high");
                    addSymptomLabLink(database, tremor, (int)ft3, "high");
                    addSymptomLabLink(database, sweating, (int)ft3, "high");
                    addSymptomLabLink(database, hair, (int)ft4, "low");
                    addSymptomLabLink(database, constipation, (int)ft4, "low");

                    addSymptomLabLink(database, fatigue, (int)vitD, "low");
                    addSymptomLabLink(database, drySkin, (int)vitD, "low");
                    addSymptomLabLink(database, depression, (int)vitD, "low");
                    addSymptomLabLink(database, bonePain, (int)vitD, "low");
                    addSymptomLabLink(database, headache, (int)magnesium, "low");
                    addSymptomLabLink(database, dryEyes, (int)vitD, "low");

                    addSymptomLabLink(database, nervousness, (int)ft3, "high");
                    addSymptomLabLink(database, nervousness, (int)magnesium, "low");
                    addSymptomLabLink(database, cramps, (int)magnesium, "low");
                    addSymptomLabLink(database, cramps, (int)calcium, "low");
                    addSymptomLabLink(database, weakness, (int)calcium, "low");
                    addSymptomLabLink(database, tingling, (int)calcium, "low");
                    addSymptomLabLink(database, prickling, (int)calcium, "low");
                    addSymptomLabLink(database, brittleNails, (int)calcium, "low");
                    addSymptomLabLink(database, muscleSpasms, (int)calcium, "low");

                    addSymptomLabLink(database, insomnia, (int)magnesium, "low");
                    addSymptomLabLink(database, insomnia, (int)ft3, "high");

                    Log.d("AppDatabase", "Smart Seed Complete!");

                } catch (Exception e) {
                    Log.e("AppDatabase", "Error seeding database", e);
                }
            });
        }
    };

    private static void addSymptom(AppDatabase db, String name, String cause) {
        Symptom s = new Symptom();
        s.symptomName = name; s.possibleCause = cause;
        db.symptomDao().insertSymptom(s);
    }

    private static int findId(List<Symptom> list, String name) {
        for (Symptom s : list) {
            if (s.symptomName.equalsIgnoreCase(name)) {
                return s.symptomId;
            }
        }
        throw new RuntimeException("Symptom not found in DB: " + name);
    }

    private static long insertLabParam(AppDatabase db, String name, String unit, String desc) {
        LabParameter p = new LabParameter();
        p.name = name; p.unit = unit; p.description = desc;
        return db.labParameterDao().insertLabParameter(p);
    }

    private static void insertRef(AppDatabase db, int paramId, String gender, int minAge, int maxAge, double min, double max) {
        ReferentResult r = new ReferentResult();
        r.paramId = paramId; r.gender = gender; r.minAge = minAge; r.maxAge = maxAge; r.min = min; r.max = max;
        db.referentResultDao().insertReferentResult(r);
    }

    private static void addSymptomLabLink(AppDatabase database, int symptomId, int paramId, String relation) {
        SymptomLabLink link = new SymptomLabLink();
        link.symptomId = symptomId; link.paramId = paramId; link.relation = relation;
        database.symptomLabLinkDao().insert(link);
    }
}
