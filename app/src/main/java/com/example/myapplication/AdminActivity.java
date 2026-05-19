package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.Calendar;

public class AdminActivity extends AppCompatActivity {
    DatabaseHelper dbHelper;
    LinearLayout containerAdminItems;
    MaterialButton btnTabPending, btnTabAppointments, btnTabRejected, btnTabClients, btnTabMasters, btnTabServices, btnAdd;
    TextView tvTabTitle;
    LinearLayout layoutFilters;
    TextInputEditText etFilterDate;
    Spinner spinnerFilterMaster, spinnerFilterProcedure;
    String currentTab = "pending";
    DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);
        containerAdminItems = findViewById(R.id.containerAdminItems);
        tvTabTitle = findViewById(R.id.tvTabTitle);
        layoutFilters = findViewById(R.id.layoutFilters);
        etFilterDate = findViewById(R.id.etFilterDate);
        spinnerFilterMaster = findViewById(R.id.spinnerFilterMaster);
        spinnerFilterProcedure = findViewById(R.id.spinnerFilterProcedure);
        btnAdd = findViewById(R.id.btnAdminAddEntity);
        drawerLayout = findViewById(R.id.drawer_layout);

        ImageButton btnMenu = findViewById(R.id.btn_menu_admin);
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));

        NavigationView navView = findViewById(R.id.nav_view_admin);
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(AdminActivity.this, MainActivity.class));
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        });

        btnTabPending = findViewById(R.id.btnTabPending);
        btnTabAppointments = findViewById(R.id.btnTabAppointments);
        btnTabRejected = findViewById(R.id.btnTabRejected);
        btnTabClients = findViewById(R.id.btnTabClients);
        btnTabMasters = findViewById(R.id.btnTabMasters);
        btnTabServices = findViewById(R.id.btnTabServices);

        btnTabPending.setOnClickListener(v -> switchTab("pending"));
        btnTabAppointments.setOnClickListener(v -> switchTab("appointments"));
        btnTabRejected.setOnClickListener(v -> switchTab("rejected"));
        btnTabClients.setOnClickListener(v -> switchTab("clients"));
        btnTabMasters.setOnClickListener(v -> switchTab("masters"));
        btnTabServices.setOnClickListener(v -> switchTab("services"));

        btnAdd.setOnClickListener(v -> showAddDialog());

        // Календарь для выбора даты
        etFilterDate.setOnClickListener(v -> showDatePicker());

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { loadData(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerFilterMaster.setOnItemSelectedListener(filterListener);
        spinnerFilterProcedure.setOnItemSelectedListener(filterListener);

        switchTab("pending");
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format("%02d.%02d.%d", dayOfMonth, month + 1, year);
            etFilterDate.setText(date);
            loadData();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void switchTab(String tab) {
        currentTab = tab;
        updateTabUI();
        loadData();
    }

    private void updateTabUI() {
        MaterialButton[] btns = {btnTabPending, btnTabAppointments, btnTabRejected, btnTabClients, btnTabMasters, btnTabServices};
        for (MaterialButton b : btns) {
            b.setStrokeWidth(1);
            b.setStrokeColor(getColorStateList(R.color.olive_primary));
            b.setBackgroundTintList(getColorStateList(R.color.white));
            b.setTextColor(getColor(R.color.olive_dark));
        }

        MaterialButton active = null;
        layoutFilters.setVisibility(View.GONE);
        btnAdd.setVisibility(View.VISIBLE);

        if (currentTab.equals("pending")) {
            active = btnTabPending;
            tvTabTitle.setText("Новые заявки");
            btnAdd.setVisibility(View.GONE);
        } else if (currentTab.equals("appointments")) {
            active = btnTabAppointments;
            tvTabTitle.setText("Журнал записей");
            layoutFilters.setVisibility(View.VISIBLE);
            btnAdd.setVisibility(View.GONE);
            setupFilterSpinners();
        } else if (currentTab.equals("rejected")) {
            active = btnTabRejected;
            tvTabTitle.setText("Отклоненные записи");
            btnAdd.setVisibility(View.GONE);
        } else if (currentTab.equals("clients")) {
            active = btnTabClients;
            tvTabTitle.setText("База клиентов");
            btnAdd.setText("НОВЫЙ КЛИЕНТ");
        } else if (currentTab.equals("masters")) {
            active = btnTabMasters;
            tvTabTitle.setText("Наши мастера");
            btnAdd.setText("НОВЫЙ МАСТЕР");
        } else if (currentTab.equals("services")) {
            active = btnTabServices;
            tvTabTitle.setText("Каталог услуг");
            btnAdd.setText("НОВАЯ УСЛУГА");
        }

        if (active != null) {
            active.setStrokeWidth(0);
            active.setBackgroundTintList(getColorStateList(R.color.olive_primary));
            active.setTextColor(getColor(R.color.white));
        }
    }

    private void setupFilterSpinners() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        ArrayList<String> mNames = new ArrayList<>();
        mNames.add("Все мастера");
        Cursor c1 = db.rawQuery("SELECT name FROM users WHERE role='master'", null);
        while(c1.moveToNext()) mNames.add(c1.getString(0));
        c1.close();
        spinnerFilterMaster.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, mNames));

        ArrayList<String> sNames = new ArrayList<>();
        sNames.add("Все услуги");
        Cursor c2 = db.rawQuery("SELECT DISTINCT name FROM services", null);
        while(c2.moveToNext()) sNames.add(c2.getString(0));
        c2.close();
        spinnerFilterProcedure.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sNames));
    }

    private void loadData() {
        containerAdminItems.removeAllViews();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        if (currentTab.equals("pending") || currentTab.equals("appointments") || currentTab.equals("rejected")) {
            StringBuilder where = new StringBuilder();
            if (currentTab.equals("pending")) {
                where.append("WHERE a.status = 0");
            } else if (currentTab.equals("rejected")) {
                where.append("WHERE a.status = 2");
            } else {
                where.append("WHERE a.status = 1");
                String dateFilter = etFilterDate.getText().toString().trim();
                if (!dateFilter.isEmpty()) where.append(" AND a.date = '").append(dateFilter).append("'");
                
                String mFilter = spinnerFilterMaster.getSelectedItem() != null ? spinnerFilterMaster.getSelectedItem().toString() : "Все мастера";
                if (!mFilter.equals("Все мастера")) where.append(" AND u_m.name = '").append(mFilter).append("'");

                String pFilter = spinnerFilterProcedure.getSelectedItem() != null ? spinnerFilterProcedure.getSelectedItem().toString() : "Все услуги";
                if (!pFilter.equals("Все услуги")) where.append(" AND s.name = '").append(pFilter).append("'");
            }

            String query = "SELECT a.id, a.date, a.time, u_c.name, s.name, a.cost, a.status, u_m.name, u_c.phone " +
                    "FROM appointments a " +
                    "JOIN users u_c ON a.client_id = u_c.id " +
                    "JOIN masters m ON a.master_id = m.id " +
                    "JOIN users u_m ON m.user_id = u_m.id " +
                    "JOIN services s ON a.service_id = s.id " +
                    where.toString() + " ORDER BY a.id DESC";
            
            Cursor c = db.rawQuery(query, null);
            while (c.moveToNext()) addAppointmentCard(c);
            c.close();
        } else if (currentTab.equals("clients")) {
            Cursor c = db.rawQuery("SELECT name, phone, email FROM users WHERE role = 'client'", null);
            while (c.moveToNext()) addSimpleListRow("👤 " + c.getString(0), "📞 " + c.getString(1) + " | " + c.getString(2));
            c.close();
        } else if (currentTab.equals("masters")) {
            Cursor c = db.rawQuery("SELECT u.name, u.phone, m.rating FROM users u JOIN masters m ON u.id = m.user_id WHERE u.role = 'master'", null);
            while (c.moveToNext()) addSimpleListRow("👩‍🎨 " + c.getString(0) + " (⭐ " + c.getDouble(2) + ")", "📞 " + c.getString(1));
            c.close();
        } else if (currentTab.equals("services")) {
            String query = "SELECT s.name, s.price, u.name FROM services s JOIN masters m ON s.master_id = m.id JOIN users u ON m.user_id = u.id";
            Cursor c = db.rawQuery(query, null);
            while (c.moveToNext()) addSimpleListRow("✨ " + c.getString(0) + " (" + c.getInt(1) + "р)", "Мастер: " + c.getString(2));
            c.close();
        }
    }

    private void addAppointmentCard(Cursor c) {
        View v = LayoutInflater.from(this).inflate(R.layout.list_item_appointment, containerAdminItems, false);
        int id = c.getInt(0);
        int status = c.getInt(6);
        String statusText = (status == 1) ? "✅ Одобрено" : (status == 2 ? "❌ Отклонено" : "⏳ Ожидает");

        ((TextView)v.findViewById(R.id.tvItemDate)).setText(c.getString(1));
        ((TextView)v.findViewById(R.id.tvItemTime)).setText(c.getString(2));
        ((TextView)v.findViewById(R.id.tvItemClient)).setText(c.getString(3) + " (" + c.getString(8) + ")");
        ((TextView)v.findViewById(R.id.tvItemService)).setText(c.getString(4) + " | " + c.getString(7));
        ((TextView)v.findViewById(R.id.tvItemCost)).setText(c.getInt(5) + " ₽");
        ((TextView)v.findViewById(R.id.tvItemStatus)).setText(statusText);

        LinearLayout actions = v.findViewById(R.id.layoutActions);
        if (status == 0) {
            actions.setVisibility(View.VISIBLE);
            v.findViewById(R.id.btnApprove).setOnClickListener(view -> updateBookingStatus(id, 1));
            v.findViewById(R.id.btnReject).setOnClickListener(view -> updateBookingStatus(id, 2));
        } else {
            actions.setVisibility(View.GONE);
        }
        containerAdminItems.addView(v);
    }

    private void addSimpleListRow(String title, String sub) {
        View v = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, containerAdminItems, false);
        ((TextView)v.findViewById(android.R.id.text1)).setText(title);
        ((TextView)v.findViewById(android.R.id.text2)).setText(sub);
        containerAdminItems.addView(v);
    }

    private void updateBookingStatus(int id, int status) {
        dbHelper.getWritableDatabase().execSQL("UPDATE appointments SET status=? WHERE id=?", new Object[]{status, id});
        loadData();
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_entity, null);
        builder.setView(view);

        TextView title = view.findViewById(R.id.tvDialogTitle);
        TextInputEditText f1 = view.findViewById(R.id.etField1);
        TextInputEditText f2 = view.findViewById(R.id.etField2);
        TextInputEditText f3 = view.findViewById(R.id.etField3);
        TextInputEditText f4 = view.findViewById(R.id.etField4);
        Spinner dialogSpinner = view.findViewById(R.id.spinnerDialog);

        if (currentTab.equals("clients")) {
            title.setText("Добавить клиента");
            f1.setHint("ФИО"); f2.setHint("Телефон"); f3.setHint("Email"); f4.setHint("Пароль");
            builder.setPositiveButton("Создать", (d, w) -> {
                dbHelper.insertUser(dbHelper.getWritableDatabase(), f1.getText().toString(), f2.getText().toString(), f3.getText().toString(), f4.getText().toString(), "client");
                loadData();
            });
        } else if (currentTab.equals("masters")) {
            title.setText("Добавить мастера");
            f1.setHint("ФИО"); f2.setHint("Телефон"); f3.setHint("Логин"); f4.setHint("Пароль");
            builder.setPositiveButton("Создать", (d, w) -> {
                long uid = dbHelper.insertUser(dbHelper.getWritableDatabase(), f1.getText().toString(), f2.getText().toString(), f3.getText().toString(), f4.getText().toString(), "master");
                dbHelper.insertMaster(dbHelper.getWritableDatabase(), uid);
                loadData();
            });
        } else if (currentTab.equals("services")) {
            title.setText("Добавить услугу");
            f1.setHint("Название"); f2.setHint("Цена"); f3.setVisibility(View.GONE); f4.setVisibility(View.GONE);
            dialogSpinner.setVisibility(View.VISIBLE);
            
            ArrayList<String> mNames = new ArrayList<>();
            ArrayList<Integer> mIds = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().rawQuery("SELECT m.id, u.name FROM masters m JOIN users u ON m.user_id = u.id", null);
            while(c.moveToNext()){ mIds.add(c.getInt(0)); mNames.add(c.getString(1)); }
            c.close();
            dialogSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, mNames));

            builder.setPositiveButton("Сохранить", (d, w) -> {
                try {
                    int mid = mIds.get(dialogSpinner.getSelectedItemPosition());
                    dbHelper.insertService(dbHelper.getWritableDatabase(), f1.getText().toString(), Integer.parseInt(f2.getText().toString()), mid);
                    loadData();
                } catch (Exception e) { Toast.makeText(this, "Ошибка цены", Toast.LENGTH_SHORT).show(); }
            });
        }
        builder.show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            super.onBackPressed();
        }
    }
}
