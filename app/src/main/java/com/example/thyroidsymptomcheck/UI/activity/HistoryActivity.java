package com.example.thyroidsymptomcheck.UI.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicalReasoning;
import com.example.thyroidsymptomcheck.data.ViewModel.RecommendationViewModel;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private UserViewModel userViewModel;
    private RecommendationViewModel recommendationViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        AppDatabase db = AppDatabase.getInstance(this);
        userViewModel = new UserViewModel(db);
        recommendationViewModel = new RecommendationViewModel(db);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        String gender = prefs.getString("logged_user_gender", "female");
        int age = prefs.getInt("logged_user_age", 30);

        LinearLayout container = findViewById(R.id.historyContainer);

        List<String> dates = userViewModel.getAllSymptomDates(userId);

        for (String date : dates) {

            // ✔ ВЗИМАМЕ СИМПТОМИТЕ С ДЕТАЙЛИ
            List<UserSymptomWithDetails> symptoms =
                    userViewModel.getSymptomsForUserByDateWithDetails(userId, date);

            // ✔ ЛАБОРАТОРНИ
            List<LabResultFullInfo> labs =
                    userViewModel.getUserLabs(userId, gender, age);

            // ✔ АНАЛИЗ
            ConditionScore score =
                    MedicalReasoning.evaluate(symptoms, labs).get(0);

            // ✔ UI
            TextView tv = new TextView(this);
            tv.setTextSize(18);
            tv.setPadding(0, 20, 0, 20);

            StringBuilder sb = new StringBuilder();
            sb.append(date)
                    .append(" — ")
                    .append(score.condition)
                    .append(" (")
                    .append(score.score)
                    .append(")\n");

            for (UserSymptomWithDetails s : symptoms) {
                sb.append("• ").append(s.symptomName).append("\n");
            }

            tv.setText(sb.toString());
            container.addView(tv);
        }
    }
}
