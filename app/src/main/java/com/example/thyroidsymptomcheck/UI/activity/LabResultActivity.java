package com.example.thyroidsymptomcheck.UI.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.UI.adapter.LabResultAdapter;
import com.example.thyroidsymptomcheck.data.ViewModel.LabViewModel;
import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.entities.LabParameter;
import com.example.thyroidsymptomcheck.data.entities.LabResult;
import com.example.thyroidsymptomcheck.data.entities.User;

import java.util.ArrayList;
import java.util.List;

public class LabResultActivity extends AppCompatActivity {

    private LabViewModel labViewModel;
    private RecyclerView recyclerView;
    private LabResultAdapter adapter;

    private int userId;
    private String gender;
    private int age;

    private List<LabParameter> allParameters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_result);

        recyclerView = findViewById(R.id.recyclerLabResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        AppDatabase db = AppDatabase.getInstance(this);
        labViewModel = new LabViewModel(db);

        // 1) Взимаме userId
        userId = getSharedPreferences("app_prefs", MODE_PRIVATE)
                .getInt("logged_user_id", -1);

        // 2) Зареждаме User
        User user = db.userDao().getUserById(userId);
        gender = user.gender;
        age = user.age;

        // 3) Зареждаме параметрите ПРЕДИ да се отвори диалога
        allParameters = db.labParameterDao().getAllParameters();

        loadLabResults();

        Button btnAdd = findViewById(R.id.btnAddLabResult);
        btnAdd.setOnClickListener(v -> showAddDialog());
        //да махна после
        Log.d("DEBUG", "LabResultActivity started");
        Log.d("DEBUG", "Loading lab results...");



    }

    private void loadLabResults() {
        Log.d("DEBUG", "gender=" + gender + " age=" + age);

        AppDatabase db = AppDatabase.getInstance(this);
        Log.d("DEBUG", "Params=" + db.labParameterDao().getAllParameters().size());
        Log.d("DEBUG", "Refs=" + db.referentResultDao().getAll().size());
        List<LabResultFullInfo> results =
                labViewModel.getLabResultsWithReference(userId, gender, age);

        Log.d("DEBUG", "Results count=" + results.size());
        Log.d("DEBUG", "DAO returning " + results.size() + " results");
        /*List<LabResultFullInfo> results =
                labViewModel.getLabResultsWithReference(userId, gender, age);*/

        adapter = new LabResultAdapter(results,
                this::showEditDialog,
                this::deleteResult);

        recyclerView.setAdapter(adapter);

    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        var view = inflater.inflate(R.layout.dialog_add_lab_result, null);

        Spinner spinner = view.findViewById(R.id.spinnerParameters);
        EditText etValue = view.findViewById(R.id.etLabValue);

        // Списък с имена на параметри
        List<String> names = new ArrayList<>();
        for (LabParameter p : allParameters) {
            names.add(p.name);
        }

        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, names);
        spinner.setAdapter(adapterSpinner);

        builder.setView(view)
                .setPositiveButton("Запази", (dialog, which) -> {

                    int selectedIndex = spinner.getSelectedItemPosition();
                    LabParameter selectedParam = allParameters.get(selectedIndex);

                    LabResult result = new LabResult();
                    result.userId = userId;
                    result.paramId = selectedParam.parameterId;
                    result.value = Double.parseDouble(etValue.getText().toString());
                    result.date = String.valueOf(System.currentTimeMillis());

                    labViewModel.insertLabResult(result);
                    loadLabResults();
                })
                .setNegativeButton("Отказ", null)
                .show();
    }

    private void showEditDialog(LabResult result) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        var view = inflater.inflate(R.layout.dialog_add_lab_result, null);

        EditText etValue = view.findViewById(R.id.etLabValue);
        etValue.setText(String.valueOf(result.value));

        builder.setView(view)
                .setPositiveButton("Обнови", (dialog, which) -> {

                    // 1) Взимаме новата стойност
                    double newValue = Double.parseDouble(etValue.getText().toString());

                    // 2) Обновяваме само value
                    result.value = newValue;

                    // 3) НЕ пипаме userId, paramId, date
                    //    (те вече са подадени правилно от адаптера)

                    // 4) Правим update
                    labViewModel.updateLabResult(result);

                    // 5) Презареждаме списъка
                    loadLabResults();
                })
                .setNegativeButton("Отказ", null)
                .show();
    }


    private void deleteResult(LabResult result) {
        labViewModel.deleteLabResult(result);
        loadLabResults();
        Toast.makeText(this, "Изтрито!", Toast.LENGTH_SHORT).show();
    }

}
