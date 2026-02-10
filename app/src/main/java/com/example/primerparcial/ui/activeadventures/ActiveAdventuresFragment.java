package com.example.primerparcial.ui.activeadventures;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.databinding.FragmentActiveAdventuresBinding;
import com.example.primerparcial.ui.adapter.AdventureAdapter;

import java.util.ArrayList;
import java.util.List;

public class ActiveAdventuresFragment extends Fragment implements AdventureAdapter.OnAdventureActionListener {

    private FragmentActiveAdventuresBinding binding;
    private DatabaseHelper dbHelper;
    private AdventureAdapter adapter;
    private List<Adventure> adventureList;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentActiveAdventuresBinding.inflate(inflater, container, false);

        dbHelper = new DatabaseHelper(getContext());
        adventureList = new ArrayList<>();

        setupRecyclerView();

        // ¡NUEVO! Habilitamos el menú en este fragmento
        setupMenu();

        return binding.getRoot();
    }

    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.search_menu, menu);
                MenuItem searchItem = menu.findItem(R.id.action_search);
                SearchView searchView = (SearchView) searchItem.getActionView();

                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        // Opcional: acción al presionar "enter"
                        return false;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        // Acción al escribir en la barra de búsqueda
                        if (newText.isEmpty()) {
                            loadAdventures(); // Si la barra está vacía, mostramos todo
                        } else {
                            // Buscamos en la BD y filtramos la lista del adaptador
                            List<Adventure> filteredAdventures = dbHelper.searchActiveAdventures(newText);
                            adapter.filterList(filteredAdventures);
                        }
                        return true;
                    }
                });
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdventures();
    }

    private void setupRecyclerView() {
        binding.recyclerViewAdventures.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdventureAdapter(getContext(), adventureList, true, this);
        binding.recyclerViewAdventures.setAdapter(adapter);
    }

    private void loadAdventures() {
        adventureList.clear();
        adventureList.addAll(dbHelper.getActiveAdventures());
        adapter.notifyDataSetChanged();

        if (adventureList.isEmpty()) {
            binding.recyclerViewAdventures.setVisibility(View.GONE);
            binding.textViewEmpty.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerViewAdventures.setVisibility(View.VISIBLE);
            binding.textViewEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAdventureStateChanged() {
        loadAdventures();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}