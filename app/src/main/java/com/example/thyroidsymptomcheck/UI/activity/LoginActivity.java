package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.User;

import com.example.thyroidsymptomcheck.R;
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;

    private UserViewModel userViewModel;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {// зарежда layout,инициализира базата, създава viewmodel
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);
        userViewModel = new UserViewModel(db);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);//свързва бутоните, едит текст, слушатели
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        btnGoToRegister.setOnClickListener(v -> goToRegister());
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Моля, попълни email и парола", Toast.LENGTH_SHORT).show();
            return;
        }

        // Тук извикваме ViewModel-а
        User user = userViewModel.getUserByEmail(email);// взима усър от базата

        if (user == null) {
            Toast.makeText(this, "Няма регистриран потребител с този email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!user.password.equals(password)) {
            Toast.makeText(this, "Грешна парола", Toast.LENGTH_SHORT).show();
            return;
        }

        // Успешен вход → запазваме userId и минаваме към Home
        saveLoggedUserId(user.userId);
        goToHome();
    }

    private void saveLoggedUserId(int userId) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);//запазва потребител на устройство
        prefs.edit().putInt("logged_user_id", userId).apply();
    }

    private void goToHome() {
        Intent intent = new Intent(this, HomeActivity.class);//„Искам да отворя друг екран. this = login want - homeActivity
        startActivity(intent);//startirane
        finish(); // да не се връща назад към login
        //Затваря текущата Activity (LoginActivity).
    }

    private void goToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
}
