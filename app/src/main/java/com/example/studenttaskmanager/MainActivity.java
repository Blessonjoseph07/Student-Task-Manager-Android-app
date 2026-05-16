package com.example.studenttaskmanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.LinkedHashSet;

public class MainActivity extends AppCompatActivity {
    private static final String FILTER_ALL_SUBJECTS = "All Subjects";
    private static final String FILTER_ALL_PRIORITIES = "All Priorities";
    private static final String FILTER_ALL_STATUS = "All Status";

    private DBHelper dbHelper;
    private TaskAdapter taskAdapter;
    private TextView textEmpty;
    private TextView textProgressCount;
    private TextView textProgressPercent;
    private ProgressBar progressBarTasks;
    private TextInputEditText editTextSearch;
    private Spinner spinnerSubjectFilter;
    private Spinner spinnerPriorityFilter;
    private Spinner spinnerStatusFilter;
    private ArrayList<Task> allTasks = new ArrayList<>();
    private int userId;
    private boolean updatingSubjectFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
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
        textProgressCount = findViewById(R.id.textProgressCount);
        textProgressPercent = findViewById(R.id.textProgressPercent);
        progressBarTasks = findViewById(R.id.progressBarTasks);
        editTextSearch = findViewById(R.id.editTextSearch);
        spinnerSubjectFilter = findViewById(R.id.spinnerSubjectFilter);
        spinnerPriorityFilter = findViewById(R.id.spinnerPriorityFilter);
        spinnerStatusFilter = findViewById(R.id.spinnerStatusFilter);
        TextView textWelcome = findViewById(R.id.textWelcome);
        RecyclerView recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        MaterialButton buttonLogout = findViewById(R.id.buttonLogout);
        SwitchMaterial switchDarkMode = findViewById(R.id.switchDarkMode);

        textWelcome.setText("Welcome, " + username);

        setupThemeSwitch(switchDarkMode);
        setupTaskList(recyclerViewTasks);
        setupSearch();
        setupFilters();
        setupSwipeToDelete(recyclerViewTasks);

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

    private void setupThemeSwitch(SwitchMaterial switchDarkMode) {
        switchDarkMode.setChecked(ThemeHelper.isDarkMode(this));
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) ->
                ThemeHelper.saveDarkMode(MainActivity.this, isChecked)
        );
    }

    private void setupTaskList(RecyclerView recyclerViewTasks) {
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
    }

    private void setupSearch() {
        // Search runs on the in-memory task list, so the database is not queried on every typed letter.
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupFilters() {
        setupStaticSpinner(
                spinnerPriorityFilter,
                new String[]{FILTER_ALL_PRIORITIES, Task.PRIORITY_HIGH, Task.PRIORITY_MEDIUM, Task.PRIORITY_LOW}
        );
        setupStaticSpinner(
                spinnerStatusFilter,
                new String[]{FILTER_ALL_STATUS, Task.STATUS_PENDING, Task.STATUS_COMPLETED}
        );

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!updatingSubjectFilter) {
                    applyFilters();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spinnerSubjectFilter.setOnItemSelectedListener(filterListener);
        spinnerPriorityFilter.setOnItemSelectedListener(filterListener);
        spinnerStatusFilter.setOnItemSelectedListener(filterListener);
    }

    private void setupStaticSpinner(Spinner spinner, String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void setupSwipeToDelete(RecyclerView recyclerViewTasks) {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                // Section headers are not tasks, so they should never swipe away.
                Task task = taskAdapter.getTaskAtPosition(viewHolder.getBindingAdapterPosition());
                if (task == null) {
                    return 0;
                }
                return makeMovementFlags(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);
            }

            @Override
            public boolean onMove(
                    @NonNull RecyclerView recyclerView,
                    @NonNull RecyclerView.ViewHolder viewHolder,
                    @NonNull RecyclerView.ViewHolder target
            ) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                Task task = taskAdapter.getTaskAtPosition(position);
                if (task == null) {
                    taskAdapter.notifyDataSetChanged();
                    return;
                }

                confirmSwipeDelete(task, position);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerViewTasks);
    }

    private void loadTasks() {
        allTasks = dbHelper.getTasksByUser(userId);
        updateProgress();
        updateSubjectFilterOptions();
        applyFilters();
    }

    private void updateSubjectFilterOptions() {
        String selectedSubject = getSpinnerValue(spinnerSubjectFilter);
        LinkedHashSet<String> subjects = new LinkedHashSet<>();
        subjects.add(FILTER_ALL_SUBJECTS);

        for (Task task : allTasks) {
            if (!TextUtils.isEmpty(task.getSubject())) {
                subjects.add(task.getSubject());
            }
        }

        ArrayList<String> subjectList = new ArrayList<>(subjects);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjectList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        updatingSubjectFilter = true;
        spinnerSubjectFilter.setAdapter(adapter);
        int selectedIndex = subjectList.indexOf(selectedSubject);
        spinnerSubjectFilter.setSelection(selectedIndex == -1 ? 0 : selectedIndex);
        updatingSubjectFilter = false;
    }

    private void applyFilters() {
        if (taskAdapter == null) {
            return;
        }

        String searchText = getSearchText();
        String selectedSubject = getSpinnerValue(spinnerSubjectFilter);
        String selectedPriority = getSpinnerValue(spinnerPriorityFilter);
        String selectedStatus = getSpinnerValue(spinnerStatusFilter);

        // allTasks keeps the full database result; filteredTasks is what the RecyclerView displays.
        ArrayList<Task> filteredTasks = new ArrayList<>();
        for (Task task : allTasks) {
            if (!matchesSearch(task, searchText)) {
                continue;
            }

            if (!FILTER_ALL_SUBJECTS.equals(selectedSubject)
                    && !task.getSubject().equalsIgnoreCase(selectedSubject)) {
                continue;
            }

            if (!FILTER_ALL_PRIORITIES.equals(selectedPriority)
                    && !task.getPriority().equalsIgnoreCase(selectedPriority)) {
                continue;
            }

            if (!FILTER_ALL_STATUS.equals(selectedStatus)
                    && !task.getStatus().equalsIgnoreCase(selectedStatus)) {
                continue;
            }

            filteredTasks.add(task);
        }

        taskAdapter.setTasks(filteredTasks);
        textEmpty.setVisibility(filteredTasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean matchesSearch(Task task, String searchText) {
        if (TextUtils.isEmpty(searchText)) {
            return true;
        }

        String lowerSearch = searchText.toLowerCase();
        return task.getTitle().toLowerCase().contains(lowerSearch)
                || task.getSubject().toLowerCase().contains(lowerSearch);
    }

    private void updateProgress() {
        int totalTasks = allTasks.size();
        int completedTasks = 0;

        for (Task task : allTasks) {
            if (task.isCompleted()) {
                completedTasks++;
            }
        }

        int percent = totalTasks == 0 ? 0 : Math.round((completedTasks * 100f) / totalTasks);
        textProgressCount.setText("Completed: " + completedTasks + "/" + totalTasks + " Tasks");
        textProgressPercent.setText(percent + "% Completed");
        progressBarTasks.setProgress(percent);
    }

    private void confirmSwipeDelete(Task task, int adapterPosition) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete task")
                .setMessage("Delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        if (dbHelper.deleteTask(task.getId(), userId)) {
                            Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                            loadTasks();
                        } else {
                            Toast.makeText(MainActivity.this, "Could not delete task", Toast.LENGTH_SHORT).show();
                            taskAdapter.notifyItemChanged(adapterPosition);
                        }
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        taskAdapter.notifyItemChanged(adapterPosition);
                    }
                })
                .setOnCancelListener(dialogInterface -> taskAdapter.notifyItemChanged(adapterPosition))
                .show();
    }

    private String getSearchText() {
        return editTextSearch.getText() == null
                ? ""
                : editTextSearch.getText().toString().trim();
    }

    private String getSpinnerValue(Spinner spinner) {
        return spinner.getSelectedItem() == null ? "" : spinner.getSelectedItem().toString();
    }

    private void logout() {
        SharedPreferences preferences = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        preferences.edit()
                .remove(LoginActivity.KEY_USER_ID)
                .remove(LoginActivity.KEY_USERNAME)
                .apply();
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
