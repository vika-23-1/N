package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etLogin, etPassword;
    Button btnLogin;
    TextView tvRegister;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        etLogin = findViewById(R.id.etEmail); // Используем существующий ID для логина
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        etLogin.setHint("Логин (admin/master1/client)");

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String login = etLogin.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();

                if (login.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                    return;
                }

                SQLiteDatabase db = dbHelper.getReadableDatabase();
                Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + 
                        " WHERE " + DatabaseHelper.COL_USER_EMAIL + "=? AND " + 
                        DatabaseHelper.COL_USER_PASSWORD + "=?", new String[]{login, pass});

                if (cursor.moveToFirst()) {
                    int roleIndex = cursor.getColumnIndex(DatabaseHelper.COL_USER_ROLE);
                    int idIndex = cursor.getColumnIndex(DatabaseHelper.COL_USER_ID);
                    String role = cursor.getString(roleIndex);
                    int userId = cursor.getInt(idIndex);

                    Intent intent;
                    switch (role) {
                        case "admin":
                            intent = new Intent(LoginActivity.this, AdminActivity.class);
                            break;
                        case "master":
                            intent = new Intent(LoginActivity.this, MasterActivity.class);
                            break;
                        default: // client
                            intent = new Intent(LoginActivity.this, ClientActivity.class);
                            break;
                    }
                    intent.putExtra("user_id", userId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
                }
                cursor.close();
            }
        });

        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }
}
