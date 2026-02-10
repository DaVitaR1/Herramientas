package com.example.primerparcial.ui.inactiveadventures;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.databinding.FragmentInactiveAdventuresBinding;
import com.example.primerparcial.ui.adapter.AdventureAdapter;

import java.util.ArrayList;
import java.util.List;

public class InactiveAdventuresFragment extends Fragment implements AdventureAdapter.OnAdventureActionListener {

    private FragmentInactiveAdventuresBinding binding;
    private DatabaseHelper dbHelper;
    private AdventureAdapter adapter;
    private List<Adventure> adventureList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInactiveAdventuresBinding.inflate(inflater, container, false);

        dbHelper = new DatabaseHelper(getContext());
        adventureList = new ArrayList<>();

        setupRecyclerView();

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdventures();
    }

    private void setupRecyclerView() {
        binding.recyclerViewAdventures.setLayoutManager(new LinearLayoutManager(getContext()));
        // Le decimos al adaptador que esta es la lista de INACTIVAS (false)
        adapter = new AdventureAdapter(getContext(), adventureList, false, this);
        binding.recyclerViewAdventures.setAdapter(adapter);
    }

    private void loadAdventures() {
        adventureList.clear();
        // Llama al método para obtener las inactivas
        adventureList.addAll(dbHelper.getInactiveAdventures());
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