package com.example.primerparcial.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.primerparcial.R;
import com.example.primerparcial.data.model.Adventure;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AdminAdventureAdapter extends RecyclerView.Adapter<AdminAdventureAdapter.VH> {

    private final List<Adventure> adventures;
    private final Set<Integer> selected = new HashSet<>();
    private final OnSelectionChanged listener;

    public interface OnSelectionChanged { void onChange(int count); }

    public AdminAdventureAdapter(List<Adventure> adventures, OnSelectionChanged listener) {
        this.adventures = adventures;
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_adventure, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Adventure a = adventures.get(pos);
        h.title.setText(a.getTitle());
        h.owner.setText(a.getOwnerName() != null ? "Por: " + a.getOwnerName() : "Sin propietario");
        h.status.setText(a.getIsActive() == 1 ? "ACTIVA" : "INACTIVA");
        h.status.setBackgroundResource(a.getIsActive() == 1
                ? R.drawable.badge_status_bg : R.drawable.badge_status_inactive);
        h.checkbox.setChecked(selected.contains(a.getId()));
        h.itemView.setOnClickListener(v -> {
            if (selected.contains(a.getId())) selected.remove(a.getId());
            else selected.add(a.getId());
            notifyItemChanged(pos);
            listener.onChange(selected.size());
        });
    }

    @Override public int getItemCount() { return adventures.size(); }

    public void selectAll() {
        for (Adventure a : adventures) selected.add(a.getId());
        notifyDataSetChanged();
        listener.onChange(selected.size());
    }

    public void clearSelection() {
        selected.clear();
        notifyDataSetChanged();
        listener.onChange(0);
    }

    public Set<Integer> getSelected() { return selected; }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox checkbox; TextView title, owner, status;
        VH(View v) {
            super(v);
            checkbox = v.findViewById(R.id.checkboxAdminAdventure);
            title = v.findViewById(R.id.adminAdventureTitle);
            owner = v.findViewById(R.id.adminAdventureOwner);
            status = v.findViewById(R.id.adminAdventureStatus);
        }
    }
}
