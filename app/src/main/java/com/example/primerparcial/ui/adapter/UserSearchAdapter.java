package com.example.primerparcial.ui.adapter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.example.primerparcial.R;
import com.example.primerparcial.data.model.User;
import java.util.List;

public class UserSearchAdapter extends RecyclerView.Adapter<UserSearchAdapter.UserViewHolder> {

    private List<User> userList;

    public UserSearchAdapter(List<User> userList) {
        this.userList = userList;
    }

    public void updateList(List<User> newList) {
        this.userList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_search, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.initials.setText(getInitials(user.getName()));
        holder.name.setText(user.getName());
        holder.email.setText(user.getEmail());
        holder.id.setText("ID: " + user.getId());

        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putInt("USER_ID", user.getId());
            bundle.putString("USER_NAME", user.getName());
            Navigation.findNavController(v).navigate(R.id.nav_user_adventures, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return String.valueOf(parts[0].charAt(0)).toUpperCase();
        return (String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0))).toUpperCase();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView initials, name, email, id;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            initials = itemView.findViewById(R.id.textUserInitials);
            name = itemView.findViewById(R.id.textUserName);
            email = itemView.findViewById(R.id.textUserEmail);
            id = itemView.findViewById(R.id.textUserId);
        }
    }
}
