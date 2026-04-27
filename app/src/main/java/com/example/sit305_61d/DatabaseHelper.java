package com.example.sit305_61d;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "LearningAssistant.db";
    // Incremented version to trigger onUpgrade for new columns
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Updated table with your requested fields
        db.execSQL("CREATE TABLE user_profile (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT, " +
                "email TEXT, " +
                "password TEXT, " +
                "phone TEXT, " +
                "interests TEXT, " +
                "level TEXT)");

        db.execSQL("CREATE TABLE quiz_history (id INTEGER PRIMARY KEY, topic TEXT, score INTEGER, total INTEGER, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS user_profile");
        db.execSQL("DROP TABLE IF EXISTS quiz_history");
        onCreate(db);
    }



    public User getUser(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Query specifically for the name passed in
        Cursor cursor = db.query("user_profile", null, "name=?", new String[]{name}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            User user = new User(
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("password")),
                    cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    cursor.getString(cursor.getColumnIndexOrThrow("interests")),
                    cursor.getString(cursor.getColumnIndexOrThrow("level"))
            );
            cursor.close();
            return user;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean checkUser(String name, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("user_profile", new String[]{"id"},
                "name=? AND password=?", new String[]{name, password}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // 2. Update saveUser to handle the extra fields from RegisterActivity
    public long registerUser(String name, String email, String password, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        values.put("phone", phone);
        // These will be updated later in the Setup/Interests screen
        values.put("interests", "");
        values.put("level", "Beginner");
        return db.insert("user_profile", null, values);
    }

    public void updateUserProfile(String name, String interests, String level) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("interests", interests);
        values.put("level", level);

        // Updates the row where the name matches the logged-in user
        db.update("user_profile", values, "name = ?", new String[]{name});
    }
}