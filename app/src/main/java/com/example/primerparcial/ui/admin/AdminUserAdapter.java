package com.example.primerparcial.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.primerparcial.R;
import com.example.primerparcial.data.model.User;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.VH> {

    private final List<User> users;
    private final Set<Integer> selected = new HashSet<>();
    private OnSelectionChanged listener;

    public interface OnSelectionChanged { void onChange(int count); }

    public AdminUserAdapter(List<User> users, OnSelectionChanged listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        User u = users.get(pos);
        h.initials.setText(initials(u.getName()));
        h.name.setText(u.getName());
        h.email.setText(u.getEmail());
        h.id.setText("ID: " + u.getId());
        h.checkbox.setChecked(selected.contains(u.getId()));
        h.itemView.setOnClickListener(v -> {
            if (selected.contains(u.getId())) selected.remove(u.getId());
            else selected.add(u.getId());
            notifyItemChanged(pos);
            listener.onChange(selected.size());
        });
    }

    @Override public int getItemCount() { return users.size(); }

    public void selectAll() {
        for (User u : users) selected.add(u.getId());
        notifyDataSetChanged();
        listener.onChange(selected.size());
    }

    public void clearSelection() {
        selected.clear();
        notifyDataSetChanged();
        listener.onChange(0);
    }

    public Set<Integer> getSelected() { return selected; }

    private String initials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] p = name.trim().split("\\s+");
        return p.length == 1
                ? String.valueOf(p[0].charAt(0)).toUpperCase()
                : (String.valueOf(p[0].charAt(0)) + String.valueOf(p[1].charAt(0))).toUpperCase();
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox checkbox; TextView initials, name, email, id;
        VH(View v) {
            super(v);
            checkbox = v.findViewById(R.id.checkboxAdminUser);
            initials = v.findViewById(R.id.adminUserInitials);
            name = v.findViewById(R.id.adminUserName);
            email = v.findViewById(R.id.adminUserEmail);
            id = v.findViewById(R.id.adminUserId);
        }
    }
}
