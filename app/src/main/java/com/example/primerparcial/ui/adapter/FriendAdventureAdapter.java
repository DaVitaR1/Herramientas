package com.example.primerparcial.ui.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.primerparcial.R;
import com.example.primerparcial.data.model.Adventure;
import java.io.File;
import java.util.List;
import java.util.Locale;

public class FriendAdventureAdapter extends RecyclerView.Adapter<FriendAdventureAdapter.ViewHolder> {

    private final List<Adventure> adventures;
    private final Context context;

    public FriendAdventureAdapter(Context context, List<Adventure> adventures) {
        this.context = context;
        this.adventures = adventures;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_adventure_friend, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Adventure a = adventures.get(position);
        holder.title.setText(a.getTitle());
        holder.date.setText(a.getDate());
        if (a.getDescription() != null && !a.getDescription().isEmpty()) {
            holder.description.setText(a.getDescription());
            holder.description.setVisibility(View.VISIBLE);
        } else {
            holder.description.setVisibility(View.GONE);
        }
        holder.rating.setRating(a.getRating());
        holder.location.setText(String.format(Locale.getDefault(),
                "Lat: %.4f, Lon: %.4f", a.getLatitude(), a.getLongitude()));
        holder.status.setText(a.getIsActive() == 1 ? "ACTIVA" : "INACTIVA");
        holder.status.setBackgroundResource(a.getIsActive() == 1
                ? R.drawable.badge_status_bg : R.drawable.badge_status_inactive);

        if (a.getPhotoPath() != null && !a.getPhotoPath().isEmpty()) {
            File f = new File(a.getPhotoPath());
            if (f.exists()) {
                Glide.with(context).load(Uri.fromFile(f)).into(holder.image);
            }
        }
    }

    @Override
    public int getItemCount() {
        return adventures.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, date, location, status, description;
        RatingBar rating;

        public ViewHolder(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.friend_item_image);
            title = v.findViewById(R.id.friend_item_title);
            date = v.findViewById(R.id.friend_item_date);
            location = v.findViewById(R.id.friend_item_location);
            status = v.findViewById(R.id.friend_item_status);
            description = v.findViewById(R.id.friend_item_description);
            rating = v.findViewById(R.id.friend_item_rating);
        }
    }
}
