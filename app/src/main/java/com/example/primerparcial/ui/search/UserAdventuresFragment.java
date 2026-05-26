package com.example.primerparcial.ui.search;

import android.os.Bundle;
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

import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.ui.adapter.FriendAdventureAdapter;

import java.util.List;

public class UserAdventuresFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_adventures, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int userId = -1;
        if (getArguments() != null) {
            userId = getArguments().getInt("USER_ID", -1);
        }

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        User user = dbHelper.getUserById(userId);

        TextView textName = view.findViewById(R.id.textFriendName);
        TextView textInitials = view.findViewById(R.id.textFriendInitials);
        TextView textCount = view.findViewById(R.id.textFriendAdventureCount);
        RecyclerView recycler = view.findViewById(R.id.recyclerFriendAdventures);
        LinearLayout layoutEmpty = view.findViewById(R.id.layoutNoAdventures);

        if (user != null) {
            textName.setText(user.getName());
            textInitials.setText(getInitials(user.getName()));
        }

        List<Adventure> adventures = dbHelper.getAdventuresByUserId(userId);
        int count = adventures.size();
        textCount.setText(count == 0 ? "Sin aventuras registradas"
                : count + (count == 1 ? " aventura" : " aventuras"));

        if (adventures.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
            recycler.setAdapter(new FriendAdventureAdapter(requireContext(), adventures));
        }
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return String.valueOf(parts[0].charAt(0)).toUpperCase();
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0))).toUpperCase();
    }
}
