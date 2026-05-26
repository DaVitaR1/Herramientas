package com.example.primerparcial.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;

import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.data.model.User;

import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recycler;
    private TextView textCount;
    private Button btnSelectAll, btnDeleteSelected, btnDeleteAll;

    private AdminUserAdapter userAdapter;
    private AdminAdventureAdapter adventureAdapter;
    private boolean showingUsers = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);
        recycler = findViewById(R.id.adminRecyclerView);
        textCount = findViewById(R.id.textSelectionCount);
        btnSelectAll = findViewById(R.id.btnSelectAll);
        btnDeleteSelected = findViewById(R.id.btnDeleteSelected);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);

        MaterialToolbar toolbar = findViewById(R.id.adminToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        TabLayout tabs = findViewById(R.id.adminTabs);
        tabs.addTab(tabs.newTab().setText("Usuarios"));
        tabs.addTab(tabs.newTab().setText("Aventuras"));

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                showingUsers = tab.getPosition() == 0;
                loadCurrentTab();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnSelectAll.setOnClickListener(v -> {
            if (showingUsers && userAdapter != null) userAdapter.selectAll();
            else if (!showingUsers && adventureAdapter != null) adventureAdapter.selectAll();
        });

        btnDeleteSelected.setOnClickListener(v -> confirmDeleteSelected());
        btnDeleteAll.setOnClickListener(v -> confirmDeleteAll());

        loadCurrentTab();
    }

    private void loadCurrentTab() {
        if (showingUsers) loadUsers();
        else loadAdventures();
    }

    private void loadUsers() {
        List<User> users = dbHelper.getAllUsersExceptAdmin();
        userAdapter = new AdminUserAdapter(users, count -> updateSelectionUI(count));
        recycler.setAdapter(userAdapter);
        btnDeleteAll.setText("Eliminar\ntodos");
        updateSelectionUI(0);
    }

    private void loadAdventures() {
        List<Adventure> adventures = dbHelper.getAllAdventures();
        // Populate owner names
        for (Adventure a : adventures) {
            User owner = dbHelper.getUserById(a.getUserId());
            a.setOwnerName(owner != null ? owner.getName() : null);
        }
        adventureAdapter = new AdminAdventureAdapter(adventures, count -> updateSelectionUI(count));
        recycler.setAdapter(adventureAdapter);
        btnDeleteAll.setText("Eliminar\ntodas");
        updateSelectionUI(0);
    }

    private void updateSelectionUI(int count) {
        if (count > 0) {
            textCount.setText(count + (showingUsers ? " usuario(s) seleccionado(s)" : " aventura(s) seleccionada(s)"));
            textCount.setVisibility(View.VISIBLE);
            btnDeleteSelected.setVisibility(View.VISIBLE);
        } else {
            textCount.setVisibility(View.GONE);
            btnDeleteSelected.setVisibility(View.GONE);
        }
    }

    private void confirmDeleteSelected() {
        int count = showingUsers
                ? (userAdapter != null ? userAdapter.getSelected().size() : 0)
                : (adventureAdapter != null ? adventureAdapter.getSelected().size() : 0);
        if (count == 0) return;

        String msg = showingUsers
                ? "¿Eliminar " + count + " usuario(s) y todas sus aventuras?"
                : "¿Eliminar " + count + " aventura(s)?";

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage(msg)
                .setPositiveButton("Eliminar", (d, w) -> {
                    if (showingUsers) {
                        for (int id : userAdapter.getSelected()) dbHelper.deleteUserAndAdventures(id);
                        userAdapter.clearSelection();
                        loadUsers();
                    } else {
                        dbHelper.deleteAdventuresByIds(adventureAdapter.getSelected());
                        adventureAdapter.clearSelection();
                        loadAdventures();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmDeleteAll() {
        String msg = showingUsers
                ? "¿Eliminar TODOS los usuarios (y sus aventuras)? Esta acción no se puede deshacer."
                : "¿Eliminar TODAS las aventuras? Esta acción no se puede deshacer.";

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación total")
                .setMessage(msg)
                .setPositiveButton("Eliminar todo", (d, w) -> {
                    if (showingUsers) { dbHelper.deleteAllUsersExceptAdmin(); loadUsers(); }
                    else { dbHelper.deleteAllAdventures(); loadAdventures(); }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
