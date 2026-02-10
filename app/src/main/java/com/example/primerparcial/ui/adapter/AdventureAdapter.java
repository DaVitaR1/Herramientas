package com.example.primerparcial.ui.adapter;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import java.io.File;
import java.util.List;
import java.util.Locale;

public class AdventureAdapter extends RecyclerView.Adapter<AdventureAdapter.AdventureViewHolder> {

    private List<Adventure> adventureList;
    private final Context context;
    private final DatabaseHelper dbHelper;
    private final boolean isActiveList;
    private final OnAdventureActionListener listener;

    public interface OnAdventureActionListener {
        void onAdventureStateChanged();
    }

    public AdventureAdapter(Context context, List<Adventure> adventureList, boolean isActiveList, OnAdventureActionListener listener) {
        this.context = context;
        this.adventureList = adventureList;
        this.isActiveList = isActiveList;
        this.dbHelper = new DatabaseHelper(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdventureViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adventure_item, parent, false);
        return new AdventureViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdventureViewHolder holder, int position) {
        Adventure adventure = adventureList.get(position);

        holder.itemId.setText("#" + adventure.getId());
        holder.title.setText(adventure.getTitle());
        holder.date.setText(adventure.getDate());
        holder.rating.setRating(adventure.getRating());
        String coordinates = String.format(Locale.getDefault(), "Lat: %.4f, Lon: %.4f", adventure.getLatitude(), adventure.getLongitude());
        holder.location.setText(coordinates);

        File imageFile = new File(adventure.getPhotoPath());
        if (imageFile.exists()) {
            Glide.with(context).load(Uri.fromFile(imageFile)).into(holder.image);
        }

        if (isActiveList) {
            holder.actionButton.setText("Desactivar");
            holder.actionButton.setOnClickListener(v -> updateStatus(adventure, false, "desactivada"));
            holder.editButton.setText("Editar");
            holder.editButton.setVisibility(View.VISIBLE);
            holder.editButton.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putInt("adventure_id", adventure.getId());
                Navigation.findNavController(v).navigate(R.id.nav_add_adventure, bundle);
            });
        } else {
            holder.actionButton.setText("Reactivar");
            holder.actionButton.setOnClickListener(v -> updateStatus(adventure, true, "reactivada"));
            holder.editButton.setVisibility(View.GONE);
        }
    }

    private void updateStatus(Adventure adventure, boolean newStatus, String message) {
        int rowsAffected = dbHelper.updateAdventureStatus(adventure.getId(), newStatus);
        if (rowsAffected > 0) {
            Toast.makeText(context, "'" + adventure.getTitle() + "' ha sido " + message + ".", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onAdventureStateChanged();
            }
        } else {
            Toast.makeText(context, "Error al actualizar la aventura.", Toast.LENGTH_SHORT).show();
        }
    }

    public void filterList(List<Adventure> filteredList) {
        adventureList = filteredList;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return adventureList.size();
    }

    public static class AdventureViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, date, location, itemId;
        RatingBar rating;
        Button actionButton, editButton;

        public AdventureViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.item_image);
            title = itemView.findViewById(R.id.item_title);
            date = itemView.findViewById(R.id.item_date);
            location = itemView.findViewById(R.id.item_location);
            rating = itemView.findViewById(R.id.item_rating);
            actionButton = itemView.findViewById(R.id.button_action);
            editButton = itemView.findViewById(R.id.button_edit);
            itemId = itemView.findViewById(R.id.item_id);
        }
    }
}