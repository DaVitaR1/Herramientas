package com.example.primerparcial.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.primerparcial.MainActivity;
import com.example.primerparcial.R;
import com.example.primerparcial.data.model.User;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        User user = ((MainActivity) requireActivity()).getCurrentUser();
        if (user == null) return;

        String initials = getInitials(user.getName());

        ((TextView) view.findViewById(R.id.textProfileInitials)).setText(initials);
        ((TextView) view.findViewById(R.id.textProfileName)).setText(user.getName());
        ((TextView) view.findViewById(R.id.textProfileId)).setText("# " + user.getId());
        ((TextView) view.findViewById(R.id.textProfileEmail)).setText(user.getEmail());
        ((TextView) view.findViewById(R.id.textProfilePhone)).setText(user.getPhone());
        ((TextView) view.findViewById(R.id.textProfileGender)).setText(user.getGender());
        ((TextView) view.findViewById(R.id.textProfileBirthDate)).setText(user.getBirthDate());
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return String.valueOf(parts[0].charAt(0)).toUpperCase();
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0))).toUpperCase();
    }
}
