package com.example.thyroidsymptomcheck;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

import com.example.thyroidsymptomcheck.data.ViewModel.MedicalReasoning;
import com.example.thyroidsymptomcheck.data.dto.*;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;
import com.example.thyroidsymptomcheck.data.model.ConditionType;

public class MedicalReasoningTest {
//проверява дали работи правилно ако има симптом умора
    @Test
    public void TestHypoTheriodismHighTSH() {

        // 1) Фалшив симптом
        UserSymptomWithDetails symptom = new UserSymptomWithDetails();
        symptom.symptomName = "умора";

        List<UserSymptomWithDetails> symptoms = new ArrayList<>();
        symptoms.add(symptom);

        // 2) Фалшив лабораторен резултат
        LabResultFullInfo tsh = new LabResultFullInfo();
        tsh.name = "TSH";   // ти каза, че полето е name
        tsh.value = 5.0;
        tsh.min = 0.300;
        tsh.max = 4.200;

        List<LabResultFullInfo> labs = new ArrayList<>();
        labs.add(tsh);

        // 3) Извикваме evaluate()
        List<ConditionScore> result = MedicalReasoning.evaluate(symptoms, labs);

        // 4) Проверки
        assertNotNull(result);
        assertFalse(result.isEmpty());

        ConditionScore score = result.get(0);

        assertEquals(ConditionType.HYPOTHYROIDISM, score.condition);
        assertEquals(4, score.score);
    }
}
