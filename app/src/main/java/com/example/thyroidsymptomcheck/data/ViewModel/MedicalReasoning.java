package com.example.thyroidsymptomcheck.data.ViewModel;

import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.SymptomLabLink;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;
import com.example.thyroidsymptomcheck.data.model.ConditionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MedicalReasoning {

    private static final Map<String, Map<ConditionType, Integer>> symptomWeights = new HashMap<>();

    static {
        // Хипотиреоидизъм
        add("умора", ConditionType.HYPOTHYROIDISM, 1);
        add("студени крайници", ConditionType.HYPOTHYROIDISM, 1);
        add("косопад", ConditionType.HYPOTHYROIDISM, 1);
        add("суха кожа", ConditionType.HYPOTHYROIDISM, 2);
        add("запек", ConditionType.HYPOTHYROIDISM, 2);
        add("надебеляване", ConditionType.HYPOTHYROIDISM, 2);
        add("подуване на лице", ConditionType.HYPOTHYROIDISM, 2);

        // Хипертиреоидизъм
        add("отслабване", ConditionType.HYPERTHYROIDISM, 2);
        add("учестено сърцебиене", ConditionType.HYPERTHYROIDISM, 2);
        add("тревожност", ConditionType.HYPERTHYROIDISM, 1);
        add("безсъние", ConditionType.HYPERTHYROIDISM, 1);
        add("треперене", ConditionType.HYPERTHYROIDISM, 2);
        add("изпотяване", ConditionType.HYPERTHYROIDISM, 2);

        // Магнезий
        add("мускулни крампи", ConditionType.MAGNESIUM_DEFICIENCY, 2);
        add("крампи", ConditionType.MAGNESIUM_DEFICIENCY, 2);
        add("безсъние", ConditionType.MAGNESIUM_DEFICIENCY, 2);
        add("нервност", ConditionType.MAGNESIUM_DEFICIENCY, 1);

        // Витамин D
        add("умора", ConditionType.VITAMIN_D_DEFICIENCY, 1);
        add("депресия", ConditionType.VITAMIN_D_DEFICIENCY, 2);
        add("болки в кости", ConditionType.VITAMIN_D_DEFICIENCY, 2);
        add("суха кожа", ConditionType.VITAMIN_D_DEFICIENCY, 1);

        // Калций
        add("слабост", ConditionType.CALCIUM_DEFICIENCY, 1);
        add("мускулни крампи", ConditionType.CALCIUM_DEFICIENCY, 2);
        add("изтръпване", ConditionType.CALCIUM_DEFICIENCY, 3);
        add("мравучкане", ConditionType.CALCIUM_DEFICIENCY, 3);
        add("чупливи нокти", ConditionType.CALCIUM_DEFICIENCY, 2);
        add("мускулни спазми", ConditionType.CALCIUM_DEFICIENCY, 3);
    }

    private static void add(String symptom, ConditionType type, int weight) {
        symptomWeights
                .computeIfAbsent(symptom.toLowerCase(), k -> new HashMap<>())
                .put(type, weight);
    }

    public static List<ConditionScore> evaluate(List<UserSymptomWithDetails> symptoms,
                                                List<LabResultFullInfo> labs) {

        Map<ConditionType, Integer> scores = new HashMap<>();
        for (ConditionType type : ConditionType.values()) {
            scores.put(type, 0);
        }

        //  Симптоми
        for (UserSymptomWithDetails s : symptoms) {
            if (s.symptomName == null) continue;
            String name = s.symptomName.toLowerCase();

            for (Map.Entry<String, Map<ConditionType, Integer>> entry : symptomWeights.entrySet()) {
                if (name.contains(entry.getKey())) {
                    for (Map.Entry<ConditionType, Integer> weightEntry : entry.getValue().entrySet()) {
                        ConditionType type = weightEntry.getKey();
                        Integer current = scores.get(type);
                        if (current != null) {
                            scores.put(type, current + weightEntry.getValue());
                        }
                    }
                }
            }

            // (Наказания за несъвместими симптоми)
            if (name.contains("надебеляване")) {
                Integer sHyp = scores.get(ConditionType.HYPERTHYROIDISM);
                if (sHyp != null) scores.put(ConditionType.HYPERTHYROIDISM, sHyp - 2);
            }
            if (name.contains("отслабване")) {
                Integer sHypo = scores.get(ConditionType.HYPOTHYROIDISM);
                if (sHypo != null) scores.put(ConditionType.HYPOTHYROIDISM, sHypo - 2);
            }
        }

        // Лаборатории
        for (LabResultFullInfo lab : labs) {
            if (lab.name == null) continue;
            if (lab.value < 0) {
                throw new IllegalArgumentException("Лабораторният резултат не може да бъде отрицателен: " + lab.name);
            }
            String param = lab.name.toUpperCase();
            boolean low = lab.value < lab.min;
            boolean high = lab.value > lab.max;

            if (param.equals("TSH")) {
                if (high) increment(scores, ConditionType.HYPOTHYROIDISM, 3);
                if (low) increment(scores, ConditionType.HYPERTHYROIDISM, 3);
            } else if (param.equals("FT4")) {
                if (low) increment(scores, ConditionType.HYPOTHYROIDISM, 3);
                if (high) increment(scores, ConditionType.HYPERTHYROIDISM, 3);
            } else if (param.equals("FT3")) {
                if (high) increment(scores, ConditionType.HYPERTHYROIDISM, 3);
            } else if (param.equals("ANTI-TPO") || param.equals("ANTI-TG")) {
                if (high) increment(scores, ConditionType.HYPOTHYROIDISM, 2);
            } else if (param.contains("VITAMIN D")) {
                if (low) increment(scores, ConditionType.VITAMIN_D_DEFICIENCY, 4);
            } else if (param.equals("CALCIUM")) {
                if (low) increment(scores, ConditionType.CALCIUM_DEFICIENCY, 5);
            } else if (param.equals("MAGNESIUM")) {
                if (low) increment(scores, ConditionType.MAGNESIUM_DEFICIENCY, 4);
            }
        }

        //  Сортиране
        List<ConditionScore> result = new ArrayList<>();
        for (Map.Entry<ConditionType, Integer> entry : scores.entrySet()) {
            result.add(new ConditionScore(entry.getKey(), Math.max(0, entry.getValue())));
        }

        result.sort((a, b) -> Integer.compare(b.score, a.score));
        return result;
    }

    private static void increment(Map<ConditionType, Integer> scores, ConditionType type, int val) {
        Integer current = scores.get(type);
        if (current != null) scores.put(type, current + val);
    }

    public static String explain(ConditionScore top,
                                 List<UserSymptomWithDetails> symptoms,
                                 List<LabResultFullInfo> labs,
                                 List<SymptomLabLink> links,
                                 List<Symptom> allSymptoms) {

        if (top == null || top.score == 0) {
            return "Няма достатъчно данни за категорично заключение.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("АНАЛИЗ: ").append(translateCondition(top.condition)).append("\n");

        // Вероятност
        String probability = top.score >= 12 ? "Висока" : (top.score >= 6 ? "Средна" : "Ниска");
        sb.append("Вероятност: ").append(probability).append("\n\n");
        sb.append("ОСНОВНИ ФАКТОРИ:\n");

        //  Симптоми
        for (UserSymptomWithDetails s : symptoms) {
            if (s.symptomName == null) continue;
            String name = s.symptomName.toLowerCase();
            boolean matched = false;
            for (Map.Entry<String, Map<ConditionType, Integer>> entry : symptomWeights.entrySet()) {
                if (name.contains(entry.getKey())) {
                    Map<ConditionType, Integer> weights = entry.getValue();
                    if (weights.containsKey(top.condition)) {
                        matched = true;
                        break;
                    }
                }
            }
            if (matched) {
                sb.append("- Симптомът '").append(s.symptomName).append("' съответства на това състояние.\n");
            }
        }

        //  Лаборатории
        for (LabResultFullInfo lab : labs) {
            boolean low = lab.value < lab.min;
            boolean high = lab.value > lab.max;
            if (high || low) {
                sb.append("- ").append(lab.name).append(" е извън нормата (")
                        .append(lab.value).append(" ").append(lab.unit != null ? lab.unit : "")
                        .append("). Реф. граници: ").append(lab.min).append("-").append(lab.max).append("\n");
            }
        }

        return sb.toString();
    }

    public static String translateCondition(ConditionType type) {
        if (type == null) return "Неизвестно";
        switch (type) {
            case HYPOTHYROIDISM: return "ХИПОТИРЕОИДИЗЪМ";
            case HYPERTHYROIDISM: return "ХИПЕРТИРЕОИДИЗЪМ";
            case VITAMIN_D_DEFICIENCY: return "ДЕФИЦИТ НА ВИТАМИН D";
            case CALCIUM_DEFICIENCY: return "ДЕФИЦИТ НА КАЛЦИЙ";
            case MAGNESIUM_DEFICIENCY: return "ДЕФИЦИТ НА МАГНЕЗИЙ";
            default: return type.name();
        }
    }
}
