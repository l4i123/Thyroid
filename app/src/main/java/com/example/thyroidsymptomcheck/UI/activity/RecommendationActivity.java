package com.example.thyroidsymptomcheck.UI.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.RecommendationViewModel;
import com.example.thyroidsymptomcheck.data.entities.Medicine;
import com.example.thyroidsymptomcheck.data.model.ConditionType;

public class RecommendationActivity extends AppCompatActivity {

    private RecommendationViewModel viewModel;
    private TextView tvConditionSummary, tvMedsList, tvExplanation;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        // UI елементи
        tvConditionSummary = findViewById(R.id.tvConditionSummary);
        tvMedsList = findViewById(R.id.tvMedsList);
        tvExplanation = findViewById(R.id.tvExplanation);
        progressBar = findViewById(R.id.progressBar); // Увери се, че имаш такъв в layout-а

        // Инициализация на ViewModel
        viewModel = new ViewModelProvider(this).get(RecommendationViewModel.class);

        // Наблюдаване на резултата
        viewModel.getRecommendationResult().observe(this, result -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            displayResult(result);
        });

        // Стартиране на анализа
        loadDataAndRun();
    }

    private void loadDataAndRun() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        String gender = prefs.getString("logged_user_gender", "female");
        int age = prefs.getInt("logged_user_age", 30);

        if (userId == -1) {
            tvConditionSummary.setText("Грешка: Не сте влезли в профила си.");
            return;
        }

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        viewModel.runAnalysis(userId, gender, age);
    }

    private void displayResult(RecommendationViewModel.RecommendationResult result) {
        // --- СЪСТОЯНИЕ ---
        StringBuilder conditionText = new StringBuilder();
        if (result.topCondition != null) {
            ConditionType c = result.topCondition.condition;
            switch (c) {
                case HYPOTHYROIDISM: conditionText.append("Хипотиреоидизъм"); break;
                case HYPERTHYROIDISM: conditionText.append("Хипертиреоидизъм"); break;
                case VITAMIN_D_DEFICIENCY: conditionText.append("Дефицит на витамин D"); break;
                case CALCIUM_DEFICIENCY: conditionText.append("Дефицит на калций"); break;
                case MAGNESIUM_DEFICIENCY: conditionText.append("Дефицит на магнезий"); break;
                default: conditionText.append("Неизвестно състояние");
            }
            conditionText.append(" (оценка: ").append(result.topCondition.score).append(")");
        } else {
            conditionText.append("Няма достатъчно данни за оценка.");
        }
        tvConditionSummary.setText(conditionText.toString());

        // --- ЛЕКАРСТВА ---
        StringBuilder medsSb = new StringBuilder();
        if (result.recommendedMeds != null && !result.recommendedMeds.isEmpty()) {
            for (Medicine m : result.recommendedMeds) {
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
