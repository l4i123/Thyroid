package com.example.thyroidsymptomcheck.data.ViewModel;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import  com.example.thyroidsymptomcheck.data.model.ConditionScore;

import java.util.List;

public class RecommendationResult {
    public ConditionScore topCondition;
    public List<Medicine> recommendedMeds;
    public String explanation;

    public RecommendationResult(ConditionScore topCondition, List<Medicine> recommendedMeds, String explanation) {
        this.topCondition = topCondition;
        this.recommendedMeds = recommendedMeds;
        this.explanation = explanation;
    }
}
