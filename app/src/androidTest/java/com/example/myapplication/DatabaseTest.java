package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DatabaseTest {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        dbHelper = new DatabaseHelper(context);
        db = dbHelper.getWritableDatabase();
        // Очищаем таблицы перед тестом
        db.delete(DatabaseHelper.TABLE_APPOINTMENTS, null, null);
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void testInsertAppointment() {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_APP_CLIENT_ID, 1);
        values.put(DatabaseHelper.COL_APP_MASTER_ID, 1);
        values.put(DatabaseHelper.COL_APP_DATE, "01/01/2024");
        values.put(DatabaseHelper.COL_APP_TIME, "12:00");
        values.put(DatabaseHelper.COL_APP_STATUS, 0);

        long id = db.insert(DatabaseHelper.TABLE_APPOINTMENTS, null, values);
        assertNotEquals(-1, id);

        Cursor cursor = db.query(DatabaseHelper.TABLE_APPOINTMENTS, null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        assertTrue(cursor.moveToFirst());
        assertEquals("12:00", cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APP_TIME)));
        cursor.close();
    }

    @Test
    public void testDuplicateBookingCheck() {
        // Имитируем логику из BookingActivity
        String date = "10/10/2024";
        String time = "14:00";
        int masterId = 1;

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_APP_CLIENT_ID, 2);
        values.put(DatabaseHelper.COL_APP_MASTER_ID, masterId);
        values.put(DatabaseHelper.COL_APP_DATE, date);
        values.put(DatabaseHelper.COL_APP_TIME, time);
        values.put(DatabaseHelper.COL_APP_STATUS, 0);
        db.insert(DatabaseHelper.TABLE_APPOINTMENTS, null, values);

        // Проверяем занятость
        Cursor cursor = db.rawQuery("SELECT id FROM " + DatabaseHelper.TABLE_APPOINTMENTS +
                " WHERE " + DatabaseHelper.COL_APP_MASTER_ID + " = ? AND " +
                DatabaseHelper.COL_APP_DATE + " = ? AND " +
                DatabaseHelper.COL_APP_TIME + " = ? AND " +
                DatabaseHelper.COL_APP_STATUS + " != 2", new String[]{String.valueOf(masterId), date, time});
        
        assertTrue("Время должно быть занято", cursor.getCount() > 0);
        cursor.close();
    }
}
