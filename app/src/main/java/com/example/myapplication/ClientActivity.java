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

public class ClientActivity extends AppCompatActivity {
    DatabaseHelper dbHelper;
    int userId;
    ListView lvMyAppointments;
    MaterialButton btnBook;
    TextView tvClientWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("user_id", -1);

        lvMyAppointments = findViewById(R.id.lvMyAppointments);
        btnBook = findViewById(R.id.btnClientBook);
        tvClientWelcome = findViewById(R.id.tvClientWelcome);

        loadUserInfo();
        loadAppointments();

        btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }

    private void loadUserInfo() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM users WHERE id = ?", new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            String name = c.getString(0);
            tvClientWelcome.setText("С возвращением, " + name + "!");
        }
        c.close();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void loadAppointments() {
        ArrayList<Appointment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT a.id, a.date, a.time, u_m.name, s.name, a.cost, a.status " +
                "FROM appointments a " +
                "JOIN masters m ON a.master_id = m.id " +
                "JOIN users u_m ON m.user_id = u_m.id " +
                "JOIN services s ON a.service_id = s.id " +
                "WHERE a.client_id = ? ORDER BY a.id DESC";
        
        Cursor c = db.rawQuery(query, new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            list.add(new Appointment(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getInt(5), c.getInt(6)
            ));
        }
        c.close();

        // Используем тот же красивый адаптер, но без кнопок действия для клиента
        AppointmentAdapter adapter = new AppointmentAdapter(this, R.layout.list_item_appointment, list, null);
        lvMyAppointments.setAdapter(adapter);
    }
}
