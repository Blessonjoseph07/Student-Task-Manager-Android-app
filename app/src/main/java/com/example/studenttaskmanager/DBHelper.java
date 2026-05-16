package com.example.studenttaskmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "student_task_manager.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_USERS = "users";
    private static final String USER_ID = "id";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";

    private static final String TABLE_TASKS = "tasks";
    private static final String TASK_ID = "id";
    private static final String TASK_TITLE = "title";
    private static final String TASK_SUBJECT = "subject";
    private static final String TASK_DESCRIPTION = "description";
    private static final String TASK_DUE_DATE = "due_date";
    private static final String TASK_STATUS = "status";
    private static final String TASK_PRIORITY = "priority";
    private static final String TASK_USER_ID = "user_id";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // These are the two required tables for users and tasks.
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " ("
                + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + USERNAME + " TEXT UNIQUE NOT NULL, "
                + PASSWORD + " TEXT NOT NULL)";

        String createTasksTable = "CREATE TABLE " + TABLE_TASKS + " ("
                + TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TASK_TITLE + " TEXT NOT NULL, "
                + TASK_SUBJECT + " TEXT NOT NULL, "
                + TASK_DESCRIPTION + " TEXT, "
                + TASK_DUE_DATE + " TEXT NOT NULL, "
                + TASK_STATUS + " TEXT NOT NULL, "
                + TASK_PRIORITY + " TEXT NOT NULL DEFAULT '" + Task.PRIORITY_MEDIUM + "', "
                + TASK_USER_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + TASK_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE)";

        db.execSQL(createUsersTable);
        db.execSQL(createTasksTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Version 2 adds priority without deleting existing student tasks.
            db.execSQL("ALTER TABLE " + TABLE_TASKS
                    + " ADD COLUMN " + TASK_PRIORITY
                    + " TEXT NOT NULL DEFAULT '" + Task.PRIORITY_MEDIUM + "'");
        }
    }

    // User registration and login helpers.
    public boolean registerUser(User user) {
        if (isUsernameExists(user.getUsername())) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USERNAME, user.getUsername());
        values.put(PASSWORD, user.getPassword());

        // Passwords are stored plainly here for classroom simplicity. Real apps should hash them.
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean registerUser(String username, String password) {
        return registerUser(new User(username, password));
    }

    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + USER_ID + " FROM " + TABLE_USERS + " WHERE " + USERNAME + " = ?",
                new String[]{username}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public int validateUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + USER_ID + " FROM " + TABLE_USERS + " WHERE " + USERNAME + " = ? AND " + PASSWORD + " = ?",
                new String[]{username, password}
        );

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(USER_ID));
        }

        cursor.close();
        return userId;
    }

    // Task CRUD helpers used by MainActivity, AddTaskActivity, ViewTaskActivity, and UpdateTaskActivity.
    public long addTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TASK_TITLE, task.getTitle());
        values.put(TASK_SUBJECT, task.getSubject());
        values.put(TASK_DESCRIPTION, task.getDescription());
        values.put(TASK_DUE_DATE, task.getDueDate());
        values.put(TASK_STATUS, task.getStatus());
        values.put(TASK_PRIORITY, task.getPriority());
        values.put(TASK_USER_ID, task.getUserId());
        return db.insert(TABLE_TASKS, null, values);
    }

    // Method overloading example: callers can pass raw values or a full Task object.
    public long addTask(String title, String subject, String description, String dueDate, int userId) {
        Task task = new Task(title, subject, description, dueDate, Task.STATUS_PENDING, Task.PRIORITY_MEDIUM, userId);
        return addTask(task);
    }

    public long addTask(String title, String subject, String description, String dueDate, String priority, int userId) {
        Task task = new Task(title, subject, description, dueDate, Task.STATUS_PENDING, priority, userId);
        return addTask(task);
    }

    public ArrayList<Task> getTasksByUser(int userId) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS
                        + " WHERE " + TASK_USER_ID + " = ?"
                        + " ORDER BY CASE " + TASK_STATUS + " WHEN ? THEN 0 ELSE 1 END, "
                        + "CASE " + TASK_PRIORITY
                        + " WHEN ? THEN 0 WHEN ? THEN 1 ELSE 2 END, "
                        + TASK_DUE_DATE + " ASC, " + TASK_ID + " DESC",
                new String[]{
                        String.valueOf(userId),
                        Task.STATUS_PENDING,
                        Task.PRIORITY_HIGH,
                        Task.PRIORITY_MEDIUM
                }
        );

        if (cursor.moveToFirst()) {
            do {
                tasks.add(readTaskFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return tasks;
    }

    public Task getTaskById(int taskId, int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS + " WHERE " + TASK_ID + " = ? AND " + TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );

        Task task = null;
        if (cursor.moveToFirst()) {
            task = readTaskFromCursor(cursor);
        }

        cursor.close();
        return task;
    }

    public boolean updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TASK_TITLE, task.getTitle());
        values.put(TASK_SUBJECT, task.getSubject());
        values.put(TASK_DESCRIPTION, task.getDescription());
        values.put(TASK_DUE_DATE, task.getDueDate());
        values.put(TASK_STATUS, task.getStatus());
        values.put(TASK_PRIORITY, task.getPriority());

        int rows = db.update(
                TABLE_TASKS,
                values,
                TASK_ID + " = ? AND " + TASK_USER_ID + " = ?",
                new String[]{String.valueOf(task.getId()), String.valueOf(task.getUserId())}
        );
        return rows > 0;
    }

    public boolean deleteTask(int taskId, int userId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(
                TABLE_TASKS,
                TASK_ID + " = ? AND " + TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
        return rows > 0;
    }

    public boolean markTaskCompleted(int taskId, int userId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(TASK_STATUS, Task.STATUS_COMPLETED);

        int rows = db.update(
                TABLE_TASKS,
                values,
                TASK_ID + " = ? AND " + TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
        return rows > 0;
    }

    // Keeps cursor-reading code in one place.
    private Task readTaskFromCursor(Cursor cursor) {
        int priorityIndex = cursor.getColumnIndex(TASK_PRIORITY);
        String priority = priorityIndex == -1
                ? Task.PRIORITY_MEDIUM
                : cursor.getString(priorityIndex);

        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(TASK_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(TASK_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TASK_SUBJECT)),
                cursor.getString(cursor.getColumnIndexOrThrow(TASK_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(TASK_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(TASK_STATUS)),
                priority,
                cursor.getInt(cursor.getColumnIndexOrThrow(TASK_USER_ID))
        );
    }
}
