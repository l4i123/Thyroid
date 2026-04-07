package com.example.thyroidsymptomcheck.data.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.SymptomLabLink;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;
import com.example.thyroidsymptomcheck.data.repository.LabRepository;
import com.example.thyroidsymptomcheck.data.repository.MedicineRepository;
import com.example.thyroidsymptomcheck.data.repository.SymptomRepository;
import com.example.thyroidsymptomcheck.data.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RecommendationViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final LabRepository labRepository;
    private final SymptomRepository symptomRepository;
    private final ExecutorService executorService = AppDatabase.databaseExecutor; // Използваме глобалния Executor

    private final MutableLiveData<RecommendationResult> recommendationResult = new MutableLiveData<>();

    public RecommendationViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        this.userRepository = new UserRepository(db);
        this.medicineRepository = new MedicineRepository(db);
        this.labRepository = new LabRepository(db);
        this.symptomRepository = new SymptomRepository(db);
    }

    public LiveData<RecommendationResult> getRecommendationResult() {
        return recommendationResult;
    }

    public void runAnalysis(int userId, String gender, int age) {
        executorService.execute(() -> {
            // 1) Взимаме последната дата
            List<String> dates = userRepository.getAllSymptomDates(userId);
            if (dates.isEmpty()) {
                recommendationResult.postValue(new RecommendationResult(null, new ArrayList<>(), "Няма данни за анализ."));
                return;
            }

            // 2) Взимаме последните симптоми
            List<UserSymptomWithDetails> symptoms = userRepository.getLatestSymptoms(userId);

            // 3) Лабораторни
            List<LabResultFullInfo> labs = labRepository.getLabResultsWithReference(userId, gender, age);

            // 4) Анализ
            List<ConditionScore> conditions = MedicalReasoning.evaluate(symptoms, labs);
            ConditionScore top = (conditions != null && !conditions.isEmpty()) ? conditions.get(0) : null;

            // 5) Препоръки
            List<Medicine> allMeds = medicineRepository.searchMedicinesByName();
            List<MedSymptom> medSymptoms = symptomRepository.getAllMedSymptoms();
            List<MedLabEffect> medLabEffects = labRepository.getAllMedLabEffects();

            List<Medicine> meds = OptimizationSolver.solve(
                    allMeds,
                    symptoms,
                    labs,
                    medSymptoms,
                    medLabEffects
            );

            // 6) Обяснение (ОПРАВЕНО: Подаваме всички нужни параметри)
            List<SymptomLabLink> links = userRepository.getAllSymptomLabLinks();
            List<Symptom> allSymptoms = symptomRepository.getAllSymptomsSync();
            
            String explanation = MedicalReasoning.explain(top, symptoms, labs, links, allSymptoms);

            recommendationResult.postValue(new RecommendationResult(top, meds, explanation));
        });
    }

    public static class RecommendationResult {
        public final ConditionScore topCondition;
        public final List<Medicine> recommendedMeds;
        public final String explanation;

        public RecommendationResult(ConditionScore topCondition, List<Medicine> recommendedMeds, String explanation) {
            this.topCondition = topCondition;
            this.recommendedMeds = recommendedMeds;
            this.explanation = explanation;
        }
    }
}
