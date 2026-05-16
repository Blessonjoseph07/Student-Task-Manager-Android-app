package com.example.studenttaskmanager;

import android.content.Intent;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ViewTaskActivity extends AppCompatActivity {
    public static final String EXTRA_TASK_ID = "task_id";

    private DBHelper dbHelper;
    private TextView textTitle;
    private TextView textSubject;
    private TextView textDueDate;
    private TextView textDescription;
    private TextView textStatus;
    private TextView textPriority;
    private MaterialButton buttonMarkCompleted;
    private int taskId;
    private int userId;
    private Task currentTask;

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

        setContentView(R.layout.activity_view_task);

        dbHelper = new DBHelper(this);
        taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);

        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        textTitle = findViewById(R.id.textTitle);
        textSubject = findViewById(R.id.textSubject);
        textDueDate = findViewById(R.id.textDueDate);
        textDescription = findViewById(R.id.textDescription);
        textStatus = findViewById(R.id.textStatus);
        textPriority = findViewById(R.id.textPriority);
        buttonMarkCompleted = findViewById(R.id.buttonMarkCompleted);
        MaterialButton buttonEdit = findViewById(R.id.buttonEdit);
        MaterialButton buttonDelete = findViewById(R.id.buttonDelete);

        topAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ViewTaskActivity.this, UpdateTaskActivity.class);
                intent.putExtra(EXTRA_TASK_ID, taskId);
                startActivity(intent);
            }
        });

        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDelete();
            }
        });

        buttonMarkCompleted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                markCompleted();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            loadTask();
        }
    }

    private void loadTask() {
        if (taskId == -1) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentTask = dbHelper.getTaskById(taskId, userId);
        if (currentTask == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        textTitle.setText(currentTask.getTitle());
        textSubject.setText("Subject: " + currentTask.getSubject());
        textDueDate.setText("Due date: " + currentTask.getDueDate());
        textDescription.setText(currentTask.getDescription());
        textStatus.setText(currentTask.getStatus());
        textPriority.setText(currentTask.getPriority() + " Priority");
        applyPriorityStyle(currentTask);

        if (currentTask.isCompleted()) {
            textStatus.setTextColor(ContextCompat.getColor(this, R.color.completed));
            textStatus.setBackgroundResource(R.drawable.bg_status_completed);
            buttonMarkCompleted.setEnabled(false);
            buttonMarkCompleted.setText("Completed");
        } else {
            textStatus.setTextColor(ContextCompat.getColor(this, R.color.pending));
            textStatus.setBackgroundResource(R.drawable.bg_status_pending);
            buttonMarkCompleted.setEnabled(true);
            buttonMarkCompleted.setText("Mark Completed");
        }
    }

    private void markCompleted() {
        if (dbHelper.markTaskCompleted(taskId, userId)) {
            Toast.makeText(this, "Task marked completed", Toast.LENGTH_SHORT).show();
            loadTask();
        } else {
            Toast.makeText(this, "Could not update task", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyPriorityStyle(Task task) {
        if (task.isHighPriority()) {
            textPriority.setTextColor(ContextCompat.getColor(this, R.color.priority_high));
            textPriority.setBackgroundResource(R.drawable.bg_priority_high);
        } else if (task.isMediumPriority()) {
            textPriority.setTextColor(ContextCompat.getColor(this, R.color.priority_medium));
            textPriority.setBackgroundResource(R.drawable.bg_priority_medium);
        } else {
            textPriority.setTextColor(ContextCompat.getColor(this, R.color.priority_low));
            textPriority.setBackgroundResource(R.drawable.bg_priority_low);
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete task")
                .setMessage("This task will be permanently deleted.")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        if (dbHelper.deleteTask(taskId, userId)) {
                            Toast.makeText(ViewTaskActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(ViewTaskActivity.this, "Could not delete task", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
