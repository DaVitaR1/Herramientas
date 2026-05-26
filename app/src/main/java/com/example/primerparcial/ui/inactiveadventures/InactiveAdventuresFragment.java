package com.example.primerparcial.ui.inactiveadventures;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.primerparcial.MainActivity;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.databinding.FragmentInactiveAdventuresBinding;
import com.example.primerparcial.ui.adapter.AdventureAdapter;

import java.util.ArrayList;
import java.util.List;

public class InactiveAdventuresFragment extends Fragment implements AdventureAdapter.OnAdventureActionListener {

    private FragmentInactiveAdventuresBinding binding;
    private DatabaseHelper dbHelper;
    private AdventureAdapter adapter;
    private List<Adventure> adventureList;
    private int currentUserId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentInactiveAdventuresBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(getContext());
        adventureList = new ArrayList<>();

        User user = ((MainActivity) requireActivity()).getCurrentUser();
        if (user != null) currentUserId = user.getId();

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
        adapter = new AdventureAdapter(getContext(), adventureList, false, this);
        binding.recyclerViewAdventures.setAdapter(adapter);
    }

    private void loadAdventures() {
        adventureList.clear();
        adventureList.addAll(dbHelper.getInactiveAdventures(currentUserId));
        adapter.notifyDataSetChanged();
        binding.recyclerViewAdventures.setVisibility(adventureList.isEmpty() ? View.GONE : View.VISIBLE);
        binding.textViewEmpty.setVisibility(adventureList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onAdventureStateChanged() { loadAdventures(); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
