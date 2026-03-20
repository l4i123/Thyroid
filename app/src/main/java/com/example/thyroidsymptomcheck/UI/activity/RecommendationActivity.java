package com.example.thyroidsymptomcheck.UI.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.RecommendationResult;
import com.example.thyroidsymptomcheck.data.ViewModel.RecommendationViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.model.ConditionType;

import java.util.List;

public class RecommendationActivity extends AppCompatActivity {

    private RecommendationViewModel viewModel;

    private TextView tvConditionSummary;
    private TextView tvMedsList;
    private TextView tvExplanation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        tvConditionSummary = findViewById(R.id.tvConditionSummary);
        tvMedsList = findViewById(R.id.tvMedsList);
        tvExplanation = findViewById(R.id.tvExplanation);

        AppDatabase db = AppDatabase.getInstance(this);
        viewModel = new RecommendationViewModel(db);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        String gender = prefs.getString("logged_user_gender", "female");
        int age = prefs.getInt("logged_user_age", 30);

        // 1) Анализ
        RecommendationResult result = viewModel.analyze(userId, gender, age);

        // 2) Препоръки (само последните симптоми)
        List<Medicine> recommendedMeds = viewModel.recommend(userId, gender, age);

        // --- СЪСТОЯНИЕ ---
        String conditionText = "";
        if (result.topCondition != null) {
            ConditionType c = result.topCondition.condition;
            switch (c) {
                case HYPOTHYROIDISM:
                    conditionText = "Най-вероятно състояние: хипотиреоидизъм";
                    break;
                case HYPERTHYROIDISM:
                    conditionText = "Най-вероятно състояние: хипертиреоидизъм";
                    break;
                case VITAMIN_D_DEFICIENCY:
                    conditionText = "Най-вероятно състояние: дефицит на витамин D";
                    break;
                case CALCIUM_DEFICIENCY:
                    conditionText = "Най-вероятно състояние: дефицит на калций";
                    break;
                case MAGNESIUM_DEFICIENCY:
                    conditionText = "Най-вероятно състояние: дефицит на магнезий";
                    break;
            }
            conditionText += " (оценка: " + result.topCondition.score + ")";
        } else {
            conditionText = "Няма достатъчно данни за оценка.";
        }

        tvConditionSummary.setText(conditionText);

        // --- ЛЕКАРСТВА ---
        StringBuilder medsSb = new StringBuilder();
        if (recommendedMeds != null && !recommendedMeds.isEmpty()) {
            for (Medicine m : recommendedMeds) {
                medsSb.append("• ").append(m.medName).append("\n");
            }
        } else {
            medsSb.append("Няма конкретни препоръки за лекарства.");
        }
        tvMedsList.setText(medsSb.toString());

        // --- ОБЯСНЕНИЕ ---
        tvExplanation.setText(result.explanation);
    }


}
