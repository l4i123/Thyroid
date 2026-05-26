package com.example.thyroidsymptomcheck.UI.activity;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.MedicalReasoning;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private UserViewModel userViewModel;
    private LinearLayout container;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        container = findViewById(R.id.historyContainer);
        progressBar = findViewById(R.id.progressBar);

        loadHistory();
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        String gender = prefs.getString("logged_user_gender", "female");
        int age = prefs.getInt("logged_user_age", 30);

        if (userId == -1) return;
        if (progressBar != null) progressBar.setVisibility(ProgressBar.VISIBLE);

        Executors.newSingleThreadExecutor().execute(() -> {
            List<String> dates = userViewModel.getAllSymptomDates(userId);
            List<HistoryItem> historyData = new ArrayList<>();

            for (String date : dates) {
                List<UserSymptomWithDetails> symptoms = userViewModel.getSymptomsForUserByDateWithDetails(userId, date);
                List<LabResultFullInfo> labs = userViewModel.getUserLabs(userId, gender, age);
                
                List<ConditionScore> scores = MedicalReasoning.evaluate(symptoms, labs);
                ConditionScore topScore = (scores != null && !scores.isEmpty()) ? scores.get(0) : null;

                historyData.add(new HistoryItem(date, symptoms, labs, topScore));
            }

            runOnUiThread(() -> {
                if (progressBar != null) progressBar.setVisibility(ProgressBar.GONE);
                displayHistory(historyData);
            });
        });
    }

    private void displayHistory(List<HistoryItem> items) {
        container.removeAllViews();
        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Няма открита история.");
            container.addView(empty);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

        for (HistoryItem item : items) {
            // ФОРМАТИРАНЕ НА ДАТАТА
            String displayDate = item.date;
            try {
                long ts = Long.parseLong(item.date);
                displayDate = sdf.format(new Date(ts));
            } catch (Exception e) {
                // Ако не е число, оставяме оригиналния стринг
            }

            // ДАТА View
            TextView tvDate = new TextView(this);
            tvDate.setText("ЗАПИС ОТ: " + displayDate);
            tvDate.setTextSize(18);
            tvDate.setPadding(0, 30, 0, 10);
            tvDate.setTypeface(null, Typeface.BOLD);
            tvDate.setTextColor(getResources().getColor(R.color.black));
            container.addView(tvDate);

            StringBuilder sb = new StringBuilder();
            if (item.score != null && item.score.score > 0) {
                sb.append("АНАЛИЗ: ").append(MedicalReasoning.translateCondition(item.score.condition))
                  .append("\nВЕРОЯТНОСТ: ").append(item.score.score >= 12 ? "Висока" : (item.score.score >= 6 ? "Средна" : "Ниска"))
                  .append("\n\n");
            }

            sb.append("СИМПТОМИ:\n");
            if (item.symptoms.isEmpty()) {
                sb.append(" • Няма записи\n");
            } else {
                for (UserSymptomWithDetails s : item.symptoms) {
                    sb.append(" • ").append(s.symptomName).append("\n");
                }
            }

            sb.append("\nИЗСЛЕДВАНИЯ:\n");
            if (item.labs.isEmpty()) {
                sb.append(" • Няма въведени данни.\n");
            } else {
                for (LabResultFullInfo lab : item.labs) {
                    sb.append(" • ").append(lab.name).append(": ").append(lab.value).append(" ").append(lab.unit).append("\n");
                }
            }
            sb.append("\n------------------------------------------");

            TextView tvDetails = new TextView(this);
            tvDetails.setText(sb.toString());
            tvDetails.setTextSize(14);
            tvDetails.setPadding(0, 0, 0, 20);
            container.addView(tvDetails);
        }
    }

    private static class HistoryItem {
        String date;
        List<UserSymptomWithDetails> symptoms;
        List<LabResultFullInfo> labs;
        ConditionScore score;

        HistoryItem(String date, List<UserSymptomWithDetails> symptoms, List<LabResultFullInfo> labs, ConditionScore score) {
            this.date = date;
            this.symptoms = symptoms;
            this.labs = labs;
            this.score = score;
        }
    }
}
