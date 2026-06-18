package com.example.thyroidsymptomcheck;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

import com.example.thyroidsymptomcheck.data.ViewModel.OptimizationSolver;
import com.example.thyroidsymptomcheck.data.dto.*;
import com.example.thyroidsymptomcheck.data.entities.*;

public class OptimizationSolverTest {

    @Test
    public void testOptimizationSolverRecommendsCorrectMedicines() {

        // 1) Фалшиви лекарства
        Medicine m1 = new Medicine();
        m1.medicineId = 1;
        m1.medName = "Лекарство А";

        Medicine m2 = new Medicine();
        m2.medicineId = 2;
        m2.medName = "Лекарство Б";

        List<Medicine> meds = Arrays.asList(m1, m2);

        // 2) Фалшив симптом
        UserSymptomWithDetails s1 = new UserSymptomWithDetails();
        s1.symptomId = 10;
        s1.symptomName = "умора";

        List<UserSymptomWithDetails> symptoms = Arrays.asList(s1);

        // 3) Фалшив лабораторен резултат
        LabResultFullInfo lab = new LabResultFullInfo();
        lab.parameterId = 5;
        lab.name = "TSH";
        lab.value = 6.0;
        lab.min = 0.3;
        lab.max = 4.2;

        List<LabResultFullInfo> labs = Arrays.asList(lab);

        // 4) Връзки лекарство → симптом
        MedSymptom ms1 = new MedSymptom();
        ms1.medId = 1;
        //произволно фалшио число
        ms1.symptomId = 10;
        ms1.probability = "high";   // +5 точки

        MedSymptom ms2 = new MedSymptom();
        ms2.medId = 2;
        ms2.symptomId = 10;
        ms2.probability = "low";    // +1 точка

        List<MedSymptom> medSymptoms = Arrays.asList(ms1, ms2);

        // -----------------------------
        // 5) Връзки лекарство → лабораторен ефект
        // -----------------------------
        MedLabEffect eff1 = new MedLabEffect();
        eff1.medId = 1;
        eff1.parameterId = 5;
        eff1.effect = "decrease";   // TSH е висок → decrease = +10

        MedLabEffect eff2 = new MedLabEffect();
        eff2.medId = 2;
        eff2.parameterId = 5;
        eff2.effect = "increase";   // TSH е висок → increase = -20

        List<MedLabEffect> medLabEffects = Arrays.asList(eff1, eff2);

        // 6) Извикваме OptimizationSolver
        List<Medicine> result = OptimizationSolver.solve(
                meds,
                symptoms,
                labs,
                medSymptoms,
                medLabEffects
        );
        // 7) Проверки
        assertNotNull(result);
        assertFalse(result.isEmpty());

        // Лекарство А трябва да е първо
        assertEquals("Лекарство А", result.get(0).medName);

        // Лекарство Б НЕ трябва да бъде препоръчано
        assertEquals(1, result.size());
    }
}