package com.example.thyroidsymptomcheck.UI.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.data.ViewModel.UserViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.entities.User;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword,etGender, etConfirm, etName, etAge;
    private UserViewModel userViewModel;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AppDatabase.getInstance(this);
        userViewModel = new UserViewModel(db);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etGender = findViewById(R.id.etGender);
        etConfirm = findViewById(R.id.etConfirmPassword);
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);

        findViewById(R.id.btnRegister).setOnClickListener(v -> register());
    }

   /* private void register() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Паролите не съвпадат", Toast.LENGTH_SHORT).show();
            return;
        }

        User existing = userViewModel.getUserByEmail(email);
        if (existing != null) {
            Toast.makeText(this, "Този email вече е регистриран", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User();
        user.email = email;
        user.password = pass;
        user.age = Integer.parseInt(etAge.getText().toString().trim());

        userViewModel.insertUser(user);

        Toast.makeText(this, "Успешна регистрация!", Toast.LENGTH_SHORT).show();
        finish();
    }*/private void register() {
       String email = etEmail.getText().toString().trim();
       String pass = etPassword.getText().toString().trim();
       String confirm = etConfirm.getText().toString().trim();

       if (!pass.equals(confirm)) {
           Toast.makeText(this, "Паролите не съвпадат", Toast.LENGTH_SHORT).show();
           return;
       }

       User existing = userViewModel.getUserByEmail(email);
       if (existing != null) {
           Toast.makeText(this, "Този email вече е регистриран", Toast.LENGTH_SHORT).show();
           return;
       }

       User user = new User();
       user.email = email;
       user.password = pass;
       user.age = Integer.parseInt(etAge.getText().toString().trim());
       user.gender = etGender.getText().toString().trim();   // ← ТОВА ЛИПСВАШЕ

       userViewModel.insertUser(user);

       Toast.makeText(this, "Успешна регистрация!", Toast.LENGTH_SHORT).show();
       finish();
   }

}
