package com.example.thyroidsymptomcheck.UI.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.R;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Правилният начин за инициализация на ViewModel
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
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

        // Наблюдаваме LiveData резултата от базата данни (асинхронно)
        userViewModel.getUserByEmail(email).observe(this, user -> {
            if (user == null) {
                Toast.makeText(this, "Няма регистриран потребител с този email", Toast.LENGTH_SHORT).show();
            } else if (!user.password.equals(password)) {
                Toast.makeText(this, "Грешна парола", Toast.LENGTH_SHORT).show();
            } else {
                // Успешен вход
                saveLoggedUserId(user.userId);
                goToHome();
            }
        });
    }

    private void saveLoggedUserId(int userId) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().putInt("logged_user_id", userId).apply();
    }

    private void goToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

    private void goToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
}