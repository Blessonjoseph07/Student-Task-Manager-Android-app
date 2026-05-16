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
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class UpdateTaskActivity extends AppCompatActivity {
    private TextInputEditText editTextTitle;
    private TextInputEditText editTextSubject;
    private TextInputEditText editTextDescription;
    private TextInputEditText editTextDueDate;
    private Spinner spinnerPriority;
    private MaterialCheckBox checkBoxCompleted;
    private DBHelper dbHelper;
    private int taskId;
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

        setContentView(R.layout.activity_update_task);

        dbHelper = new DBHelper(this);
        taskId = getIntent().getIntExtra(ViewTaskActivity.EXTRA_TASK_ID, -1);

        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextSubject = findViewById(R.id.editTextSubject);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextDueDate = findViewById(R.id.editTextDueDate);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        checkBoxCompleted = findViewById(R.id.checkBoxCompleted);
        MaterialButton buttonUpdateTask = findViewById(R.id.buttonUpdateTask);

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

        buttonUpdateTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateTask();
            }
        });

        loadTask();
    }

    private void loadTask() {
        if (taskId == -1) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Task task = dbHelper.getTaskById(taskId, userId);
        if (task == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editTextTitle.setText(task.getTitle());
        editTextSubject.setText(task.getSubject());
        editTextDescription.setText(task.getDescription());
        editTextDueDate.setText(task.getDueDate());
        spinnerPriority.setSelection(getPriorityIndex(task.getPriority()));
        checkBoxCompleted.setChecked(task.isCompleted());
    }

    private void updateTask() {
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

        String status = checkBoxCompleted.isChecked() ? Task.STATUS_COMPLETED : Task.STATUS_PENDING;
        Task task = new Task(taskId, title, subject, description, dueDate, status, priority, userId);

        if (dbHelper.updateTask(task)) {
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Could not update task", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        String savedDate = getText(editTextDueDate);

        if (!TextUtils.isEmpty(savedDate)) {
            String[] parts = savedDate.split("-");
            if (parts.length == 3) {
                try {
                    calendar.set(Calendar.YEAR, Integer.parseInt(parts[0]));
                    calendar.set(Calendar.MONTH, Integer.parseInt(parts[1]) - 1);
                    calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(parts[2]));
                } catch (NumberFormatException ignored) {
                    // Keep today's date if the saved text is not a valid yyyy-MM-dd date.
                }
            }
        }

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
    }

    private int getPriorityIndex(String priority) {
        if (Task.PRIORITY_HIGH.equalsIgnoreCase(priority)) {
            return 0;
        }
        if (Task.PRIORITY_LOW.equalsIgnoreCase(priority)) {
            return 2;
        }
        return 1;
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
