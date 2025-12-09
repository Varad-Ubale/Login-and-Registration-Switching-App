package com.vktech.signupandregistrationswitchingapp;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserDBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "login_app.db";
    private static final int VERSION = 1;

    public UserDBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("CREATE TABLE Users(fullname TEXT, username TEXT, email TEXT, password TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS Users");
        onCreate(sqLiteDatabase);
    }

    // ✅ Hash password method
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ✅ Store hashed password in database
    public boolean registerUser(String fullname, String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        String hashedPassword = hashPassword(password);
        ContentValues values = new ContentValues();
        values.put("fullname", fullname);
        values.put("username", username);
        values.put("email", email);
        values.put("password", hashedPassword);
        long result = db.insert("Users", null, values);
        db.close();
        return result != -1;
    }

    // ✅ Check if username/email + hashed password match
    public boolean checkUserCredentials(String input, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedInputPassword = hashPassword(password);
        Cursor cursor = db.rawQuery(
                "SELECT * FROM Users WHERE (username = ? OR email = ?) AND password = ?",
                new String[]{input, input, hashedInputPassword}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    // ✅ Get real username (even if user logged in with email)
    public String getUsername(String input) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT username FROM Users WHERE username = ? OR email = ?",
                new String[]{input, input}
        );
        String username = null;
        if (cursor.moveToFirst()) {
            username = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return username;
    }

    // Optional: print all users for debug
    public void printAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Users", null);
        if (cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String fullname = cursor.getString(cursor.getColumnIndex("fullname"));
                @SuppressLint("Range") String username = cursor.getString(cursor.getColumnIndex("username"));
                @SuppressLint("Range") String email = cursor.getString(cursor.getColumnIndex("email"));
                @SuppressLint("Range") String password = cursor.getString(cursor.getColumnIndex("password"));
                Log.d("DB_DEBUG", "fullname: " + fullname + ", username: " + username + ", email: " + email + ", password: " + password);
            } while (cursor.moveToNext());
        } else {
            Log.d("DB_DEBUG", "No users found.");
        }
        cursor.close();
        db.close();
    }
}