package com.example.thyroidsymptomcheck.data.ViewModel;
import  com.example.thyroidsymptomcheck.data.model.ConditionScore;

import androidx.lifecycle.ViewModel;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;
import com.example.thyroidsymptomcheck.data.repository.LabRepository;
import com.example.thyroidsymptomcheck.data.repository.MedicineRepository;
import com.example.thyroidsymptomcheck.data.repository.SymptomRepository;
import com.example.thyroidsymptomcheck.data.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;import  com.example.thyroidsymptomcheck.data.model.ConditionScore;


public class RecommendationViewModel extends ViewModel {

    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final LabRepository labRepository;
    private final SymptomRepository symptomRepository;

    public RecommendationViewModel(AppDatabase db) {
        this.userRepository = new UserRepository(db);
        this.medicineRepository = new MedicineRepository(db);
        this.labRepository = new LabRepository(db);
        this.symptomRepository = new SymptomRepository(db);
    }

    public List<Medicine> recommend(int userId, String gender, int age) {

        List<String> dates = userRepository.getAllSymptomDates(userId);
        String lastDate = dates.isEmpty() ? null : dates.get(0);

        List<UserSymptomWithDetails> symptoms =
                userRepository.getSymptomsForUserByDateWithDetails(userId, lastDate);

        List<LabResultFullInfo> labs =
                labRepository.getLabResultsWithReference(userId, gender, age);

        List<Medicine> allMeds =
                medicineRepository.searchMedicinesByName();

        List<MedSymptom> medSymptoms =
                symptomRepository.getAllMedSymptoms(); // трябва да добавим този метод

        List<MedLabEffect> medLabEffects =
                labRepository.getAllMedLabEffects(); // трябва да добавим този метод

        return OptimizationSolver.solve(
                allMeds,
                symptoms,
                labs,
                medSymptoms,
                medLabEffects
        );



    }
    public RecommendationResult analyze(int userId, String gender, int age) {

        // 1) Взимаме последната дата
        List<String> dates = userRepository.getAllSymptomDates(userId);
        if (dates.isEmpty()) {
            return new RecommendationResult(null, new ArrayList<>(), "Няма данни за анализ.");
        }
        String lastDate = dates.get(0);

        // 2) Взимаме симптомите само за последната дата
        List<UserSymptomWithDetails> symptoms =
                userRepository.getLatestSymptoms(userId);


        // 3) Лабораторни
        List<LabResultFullInfo> labs =
                labRepository.getLabResultsWithReference(userId, gender, age);

        // 4) Анализ
        List<ConditionScore> conditions = MedicalReasoning.evaluate(symptoms, labs);
        ConditionScore top = conditions.get(0);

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

        // 6) Обяснение
        String explanation = MedicalReasoning.explain(top, symptoms, labs);

        return new RecommendationResult(top, meds, explanation);
    }
}
