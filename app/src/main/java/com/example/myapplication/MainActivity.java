package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private LinearLayout contentContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        contentContainer = findViewById(R.id.main_content_container);

        ImageButton btnMenu = findViewById(R.id.btn_menu_right);
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_login) {
                // Просто открываем экран входа, не очищая текущий контент главной
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            } else {
                showPage(id);
            }
            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        });

        // Загружаем главную страницу при запуске, если контейнер пуст
        if (contentContainer.getChildCount() == 0) {
            showPage(R.id.nav_home);
        }
    }

    private void showPage(int navId) {
        contentContainer.removeAllViews();

        if (navId == R.id.nav_home) {
            View landing = getLayoutInflater().inflate(R.layout.view_home_landing, contentContainer);
            View btnBookFooter = landing.findViewById(R.id.btn_book_now_footer);
            if (btnBookFooter != null) {
                btnBookFooter.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, LoginActivity.class)));
            }
        } else if (navId == R.id.nav_services) {
            getLayoutInflater().inflate(R.layout.view_services_page, contentContainer);
        } else if (navId == R.id.nav_contacts) {
            getLayoutInflater().inflate(R.layout.view_contacts_page, contentContainer);
        }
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
