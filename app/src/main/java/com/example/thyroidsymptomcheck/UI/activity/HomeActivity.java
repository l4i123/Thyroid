package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.User;


public class HomeActivity extends AppCompatActivity {

    private UserViewModel userViewModel;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = AppDatabase.getInstance(this);
        userViewModel = new UserViewModel(db);

        int userId = getLoggedUserId();

        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        User user = userViewModel.getUser(userId);
        Button btnSymptoms = findViewById(R.id.btnSymptoms);
        btnSymptoms.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, SymptomsActivity.class);
            startActivity(i);
        });
        Button btnLabResult = findViewById(R.id.btnLabResults);
        btnLabResult.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, LabResultActivity.class);
            startActivity(i);
        });
                Button btnMedicine = findViewById(R.id.btnMedicines);
        btnMedicine.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, MedicineActivity.class);
            startActivity(i);
        });
        Button btn = findViewById(R.id.btnRecommendations);

        btn.setOnClickListener(v -> {
            Intent intent = new Intent(this, RecommendationActivity.class);
            startActivity(intent);
        });
        Button btnProfile = findViewById(R.id.btnProfile);

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });



        // тук показваш името, пола, възрастта и т.н.
    }

    private int getLoggedUserId() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        return prefs.getInt("logged_user_id", -1);//Ако няма записан user → върни -1.
        //ключ стойност
    }

}
