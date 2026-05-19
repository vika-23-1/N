package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ITGirlSalon_Final_v8.db";
    private static final int DATABASE_VERSION = 1;

    // Константы для LoginActivity
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_PHONE + " TEXT, " +
                COL_USER_EMAIL + " TEXT UNIQUE, " +
                COL_USER_PASSWORD + " TEXT, " +
                COL_USER_ROLE + " TEXT, " + 
                "status TEXT DEFAULT 'Активен')");

        db.execSQL("CREATE TABLE masters (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "rating REAL DEFAULT 5.0, " +
                "FOREIGN KEY(user_id) REFERENCES users(id))");

        db.execSQL("CREATE TABLE services (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "price INTEGER, " +
                "master_id INTEGER, " +
                "FOREIGN KEY(master_id) REFERENCES masters(id))");

        db.execSQL("CREATE TABLE appointments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "client_id INTEGER, " +
                "master_id INTEGER, " +
                "service_id INTEGER, " +
                "date TEXT, " +
                "time TEXT, " +
                "status INTEGER DEFAULT 0, " +
                "cost INTEGER, " +
                "is_rated INTEGER DEFAULT 0, " +
                "FOREIGN KEY(client_id) REFERENCES users(id), " +
                "FOREIGN KEY(master_id) REFERENCES masters(id), " +
                "FOREIGN KEY(service_id) REFERENCES services(id))");

        db.execSQL("CREATE TABLE reviews (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "appointment_id INTEGER, " +
                "client_id INTEGER, " +
                "master_id INTEGER, " +
                "rating INTEGER, " +
                "comment TEXT, " +
                "date TEXT, " +
                "FOREIGN KEY(appointment_id) REFERENCES appointments(id), " +
                "FOREIGN KEY(client_id) REFERENCES users(id), " +
                "FOREIGN KEY(master_id) REFERENCES masters(id))");

        seedData(db);
    }

    private void seedData(SQLiteDatabase db) {
        insertUser(db, "Администратор", "87770000000", "admin", "123", "admin");
        long u1 = insertUser(db, "Анна", "81111111111", "master1", "123", "master");
        insertMaster(db, u1);
        long u2 = insertUser(db, "Мария", "82222222222", "master2", "123", "master");
        insertMaster(db, u2);
        insertUser(db, "Виктория", "87771112233", "client", "123", "client");
    }

    public long insertUser(SQLiteDatabase db, String name, String phone, String login, String pass, String role) {
        ContentValues v = new ContentValues();
        v.put(COL_USER_NAME, name);
        v.put(COL_USER_PHONE, phone);
        v.put(COL_USER_EMAIL, login);
        v.put(COL_USER_PASSWORD, pass);
        v.put(COL_USER_ROLE, role);
        return db.insert(TABLE_USERS, null, v);
    }

    public void insertMaster(SQLiteDatabase db, long userId) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        db.insert("masters", null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS reviews");
        db.execSQL("DROP TABLE IF EXISTS appointments");
        db.execSQL("DROP TABLE IF EXISTS services");
        db.execSQL("DROP TABLE IF EXISTS masters");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
