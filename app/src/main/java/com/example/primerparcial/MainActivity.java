package com.example.primerparcial;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.databinding.ActivityMainBinding;
import com.example.primerparcial.ui.admin.AdminActivity;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private NavController navController;
    private DrawerLayout drawer;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        // Cargar usuario conectado
        int userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId != -1) {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            currentUser = dbHelper.getUserById(userId);
        }

        drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        // Llenar el header con los datos del usuario
        View headerView = navigationView.getHeaderView(0);
        if (currentUser != null) {
            ((TextView) headerView.findViewById(R.id.textViewNavInitials)).setText(getInitials(currentUser.getName()));
            ((TextView) headerView.findViewById(R.id.textViewNavName)).setText(currentUser.getName());
            ((TextView) headerView.findViewById(R.id.textViewNavEmail)).setText(currentUser.getEmail());
        }

        // Mostrar opción admin solo si es admin
        boolean isAdmin = currentUser != null && "admin".equals(currentUser.getEmail());
        MenuItem adminItem = navigationView.getMenu().findItem(R.id.nav_admin);
        if (adminItem != null) adminItem.setVisible(isAdmin);

        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

        binding.appBarMain.fab.setOnClickListener(view -> navController.navigate(R.id.nav_add_adventure));

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_add_adventure, R.id.nav_active_adventures,
                R.id.nav_inactive_adventures, R.id.nav_map_active, R.id.nav_map_inactive,
                R.id.nav_about, R.id.nav_profile, R.id.nav_search_users)
                .setOpenableLayout(drawer)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_exit) {
                finishAffinity();
                return true;
            }
            if (id == R.id.nav_admin) {
                startActivity(new Intent(this, AdminActivity.class));
                drawer.closeDrawer(GravityCompat.START);
                return true;
            }

            boolean handled = NavigationUI.onNavDestinationSelected(item, navController);
            if (handled) {
                drawer.closeDrawer(GravityCompat.START);
            }
            return handled;
        });
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return String.valueOf(parts[0].charAt(0)).toUpperCase();
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0))).toUpperCase();
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
