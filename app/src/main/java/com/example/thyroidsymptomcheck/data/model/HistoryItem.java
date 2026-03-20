package com.example.thyroidsymptomcheck.data.model;

import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;

import java.util.List;

public class HistoryItem {
    public String date;
    public ConditionScore condition;
    public List<UserSymptomWithDetails> symptoms;

    public HistoryItem(String date, ConditionScore condition, List<UserSymptomWithDetails> symptoms) {
        this.date = date;
        this.condition = condition;
        this.symptoms = symptoms;
    }
}
