package com.example.studenttaskmanager;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {
    private TextInputEditText editTextTitle;
    private TextInputEditText editTextSubject;
    private TextInputEditText editTextDescription;
    private TextInputEditText editTextDueDate;
    private Spinner spinnerPriority;
    private DBHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        SharedPreferences preferences = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        userId = preferences.getInt(LoginActivity.KEY_USER_ID, -1);
        if (userId == -1) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_add_task);

        dbHelper = new DBHelper(this);
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextSubject = findViewById(R.id.editTextSubject);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextDueDate = findViewById(R.id.editTextDueDate);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        MaterialButton buttonSaveTask = findViewById(R.id.buttonSaveTask);

        setupPrioritySpinner();

        topAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        editTextDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });

        buttonSaveTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveTask();
            }
        });
    }

    private void saveTask() {
        String title = getText(editTextTitle);
        String subject = getText(editTextSubject);
        String description = getText(editTextDescription);
        String dueDate = getText(editTextDueDate);
        String priority = spinnerPriority.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            editTextTitle.setError("Title is required");
            return;
        }

        if (TextUtils.isEmpty(subject)) {
            editTextSubject.setError("Subject is required");
            return;
        }

        if (TextUtils.isEmpty(dueDate)) {
            editTextDueDate.setError("Due date is required");
            return;
        }

        if (TextUtils.isEmpty(description)) {
            description = "No description added.";
        }

        long result = dbHelper.addTask(title, subject, description, dueDate, priority, userId);
        if (result == -1) {
            Toast.makeText(this, "Could not save task", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
                        String selectedDate = String.format(
                                Locale.getDefault(),
                                "%04d-%02d-%02d",
                                year,
                                month + 1,
                                dayOfMonth
                        );
                        editTextDueDate.setText(selectedDate);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void setupPrioritySpinner() {
        String[] priorities = {Task.PRIORITY_HIGH, Task.PRIORITY_MEDIUM, Task.PRIORITY_LOW};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, priorities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setSelection(1);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
