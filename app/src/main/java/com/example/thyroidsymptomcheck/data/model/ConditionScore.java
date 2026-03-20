package com.example.thyroidsymptomcheck.data.model;


public class ConditionScore {
    public ConditionType condition;
    public int score;

    public ConditionScore(ConditionType condition, int score) {
        this.condition = condition;
        this.score = score;
    }
}
