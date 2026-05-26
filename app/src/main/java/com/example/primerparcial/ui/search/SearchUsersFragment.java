package com.example.primerparcial.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.primerparcial.MainActivity;
import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.ui.adapter.UserSearchAdapter;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SearchUsersFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private UserSearchAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private TextView textEmptyMessage;
    private int currentUserId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        User currentUser = ((MainActivity) requireActivity()).getCurrentUser();
        if (currentUser != null) currentUserId = currentUser.getId();

        recyclerView = view.findViewById(R.id.recyclerViewUsers);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        textEmptyMessage = view.findViewById(R.id.textEmptyMessage);
        TextInputEditText searchField = view.findViewById(R.id.editTextSearch);

        adapter = new UserSearchAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    showEmpty("Escribe un nombre o ID para buscar");
                    return;
                }
                List<User> results = dbHelper.searchUsers(query, currentUserId);
                if (results.isEmpty()) {
                    showEmpty("No se encontraron usuarios con \"" + query + "\"");
                } else {
                    showResults(results);
                }
            }
        });
    }

    private void showEmpty(String message) {
        recyclerView.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        textEmptyMessage.setText(message);
    }

    private void showResults(List<User> users) {
        layoutEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        adapter.updateList(users);
    }
}
