package com.example.myapplication;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {
    Spinner spinnerMasters, spinnerServices, spinnerTime;
    DatePicker datePicker;
    Button btnConfirm;
    DatabaseHelper dbHelper;
    int userId;
    int restrictedMasterId = -1;
    ArrayList<Integer> masterIds = new ArrayList<>();
    ArrayList<Integer> serviceIds = new ArrayList<>();
    ArrayList<Integer> servicePrices = new ArrayList<>();
    ArrayList<String> availableTimes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("user_id", -1);
        restrictedMasterId = getIntent().getIntExtra("restricted_master_id", -1);

        spinnerMasters = findViewById(R.id.spinnerMasters);
        spinnerServices = findViewById(R.id.spinnerServices);
        spinnerTime = findViewById(R.id.spinnerTime);
        datePicker = findViewById(R.id.datePicker);
        btnConfirm = findViewById(R.id.btnConfirmBooking);

        loadServices();
        setupTimeSpinner();

        spinnerServices.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < serviceIds.size()) {
                    int serviceId = serviceIds.get(position);
                    loadMastersForService(serviceId);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnConfirm.setOnClickListener(v -> saveBooking());
    }

    private void setupTimeSpinner() {
        availableTimes.clear();
        // Салон работает с 10.00 до 19.00, шаг 30 минут
        for (int h = 10; h < 19; h++) {
            availableTimes.add(String.format(Locale.getDefault(), "%02d.00", h));
            availableTimes.add(String.format(Locale.getDefault(), "%02d.30", h));
        }
        availableTimes.add("19.00");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableTimes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTime.setAdapter(adapter);
    }

    private void loadServices() {
        ArrayList<String> serviceNames = new ArrayList<>();
        serviceIds.clear();
        servicePrices.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT id, name, price FROM services";
        if (restrictedMasterId != -1) {
            query += " WHERE master_id = " + restrictedMasterId;
        }

        Cursor c = db.rawQuery(query, null);
        while (c.moveToNext()) {
            serviceIds.add(c.getInt(0));
            servicePrices.add(c.getInt(2));
            serviceNames.add(c.getString(1) + " (" + c.getInt(2) + "р)");
        }
        c.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, serviceNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerServices.setAdapter(adapter);
    }

    private void loadMastersForService(int serviceId) {
        ArrayList<String> masterNames = new ArrayList<>();
        masterIds.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT m.id, u.name FROM masters m " +
                "JOIN users u ON m.user_id = u.id " +
                "JOIN services s ON s.master_id = m.id " +
                "WHERE s.id = ?";
        
        Cursor c = db.rawQuery(query, new String[]{String.valueOf(serviceId)});
        while (c.moveToNext()) {
            masterIds.add(c.getInt(0));
            masterNames.add(c.getString(1));
        }
        c.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, masterNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMasters.setAdapter(adapter);
        
        // If master is restricted, lock selection
        if (restrictedMasterId != -1) {
            spinnerMasters.setEnabled(false);
        }
    }

    private void saveBooking() {
        if (masterIds.isEmpty() || serviceIds.isEmpty()) {
            Toast.makeText(this, "Выберите услугу и мастера", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = String.format(Locale.getDefault(), "%02d.%02d.%04d", 
                datePicker.getDayOfMonth(), (datePicker.getMonth() + 1), datePicker.getYear());
        
        String time = spinnerTime.getSelectedItem().toString();
        
        int masterId = masterIds.get(spinnerMasters.getSelectedItemPosition());
        int serviceId = serviceIds.get(spinnerServices.getSelectedItemPosition());
        int cost = servicePrices.get(spinnerServices.getSelectedItemPosition());

        if (isTimeSlotOccupied(masterId, date, time)) {
            Toast.makeText(this, "Это время уже занято у мастера", Toast.LENGTH_LONG).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();
        // If userId is -1, it means booking for a new guest (or admin/master action)
        // For now, assume guest account or select client. To keep it simple, we'll use a placeholder or the actual user.
        v.put("client_id", userId == -1 ? 1 : userId); // Temporary: use admin if no user (should select client in admin mode)
        v.put("master_id", masterId);
        v.put("service_id", serviceId);
        v.put("date", date);
        v.put("time", time);
        v.put("cost", cost);
        v.put("status", 0); // Always pending for confirmation

        db.insert("appointments", null, v);
        Toast.makeText(this, "Запись создана и ожидает подтверждения!", Toast.LENGTH_LONG).show();
        finish();
    }

    private boolean isTimeSlotOccupied(int mId, String d, String t) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM appointments WHERE master_id=? AND date=? AND time=? AND status!=2", 
                new String[]{String.valueOf(mId), d, t});
        boolean occupied = cursor.getCount() > 0;
        cursor.close();
        return occupied;
    }
}
