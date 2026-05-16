package com.example.studenttaskmanager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private TaskAdapter taskAdapter;
    private TextView textEmpty;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences preferences = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        userId = preferences.getInt(LoginActivity.KEY_USER_ID, -1);
        String username = preferences.getString(LoginActivity.KEY_USERNAME, "Student");

        if (userId == -1) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        textEmpty = findViewById(R.id.textEmpty);
        TextView textWelcome = findViewById(R.id.textWelcome);
        RecyclerView recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        MaterialButton buttonLogout = findViewById(R.id.buttonLogout);

        textWelcome.setText("Welcome, " + username);

        taskAdapter = new TaskAdapter(this, new ArrayList<Task>());
        taskAdapter.setOnTaskClickListener(new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(Task task) {
                Intent intent = new Intent(MainActivity.this, ViewTaskActivity.class);
                intent.putExtra(ViewTaskActivity.EXTRA_TASK_ID, task.getId());
                startActivity(intent);
            }
        });

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(taskAdapter);

        fabAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
            }
        });

        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logout();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId != -1 && dbHelper != null) {
            loadTasks();
        }
    }

    private void loadTasks() {
        ArrayList<Task> tasks = dbHelper.getTasksByUser(userId);
        taskAdapter.setTasks(tasks);
        textEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void logout() {
        SharedPreferences preferences = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        preferences.edit().clear().apply();
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        redirectToLogin();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
