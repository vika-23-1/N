package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;

public class MasterActivity extends AppCompatActivity {
    DatabaseHelper dbHelper;
    int userId;
    int masterId;
    ListView lvMasterSchedule;
    TextView tvMasterName;
    MaterialButton btnCreateBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_master);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("user_id", -1);

        lvMasterSchedule = findViewById(R.id.lvMasterSchedule);
        tvMasterName = findViewById(R.id.tvMasterName);
        btnCreateBooking = findViewById(R.id.btnMasterCreateBooking);

        loadMasterInfo();
        loadSchedule();

        btnCreateBooking.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra("user_id", -1); // Master creating for "Guest" or will select later
            intent.putExtra("restricted_master_id", masterId); 
            startActivity(intent);
        });
    }

    private void loadMasterInfo() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT m.id, u.name FROM masters m JOIN users u ON m.user_id = u.id WHERE u.id = ?";
        Cursor c = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            masterId = c.getInt(0);
            tvMasterName.setText(c.getString(1));
        }
        c.close();
    }

    private void loadSchedule() {
        ArrayList<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT a.id, a.date, a.time, u_c.name, s.name, a.cost, a.status " +
                "FROM appointments a " +
                "JOIN users u_c ON a.client_id = u_c.id " +
                "JOIN services s ON a.service_id = s.id " +
                "WHERE a.master_id = ? ORDER BY a.id DESC";

        Cursor c = db.rawQuery(query, new String[]{String.valueOf(masterId)});
        while (c.moveToNext()) {
            list.add(new Appointment(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getInt(5), c.getInt(6)
            ));
        }
        c.close();

        AppointmentAdapter adapter = new AppointmentAdapter(this, R.layout.list_item_appointment, list, null);
        lvMasterSchedule.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSchedule();
    }
}
