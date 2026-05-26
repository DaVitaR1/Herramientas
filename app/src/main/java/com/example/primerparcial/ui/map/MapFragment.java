package com.example.primerparcial.ui.map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.primerparcial.MainActivity;
import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.data.model.User;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private boolean showActiveAdventures = true;
    private int currentUserId = -1;

    private final OnMapReadyCallback callback = new OnMapReadyCallback() {
        @Override
        public void onMapReady(GoogleMap googleMap) {

            // InfoWindow personalizado
            googleMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
                @Override
                public View getInfoWindow(@NonNull Marker marker) {
                    return null; // usa getInfoContents
                }

                @Override
                public View getInfoContents(@NonNull Marker marker) {
                    if (marker.getTag() == null) return null;
                    Adventure adv = (Adventure) marker.getTag();

                    View view = LayoutInflater.from(requireContext())
                            .inflate(R.layout.map_info_window, null);

                    ((TextView) view.findViewById(R.id.info_title)).setText(adv.getTitle());

                    ((TextView) view.findViewById(R.id.info_date)).setText(adv.getDate());
                    float r = adv.getRating();
                    ((TextView) view.findViewById(R.id.info_rating)).setText(
                            String.format(Locale.getDefault(), "%.1f/5", r));
                    int full = (int) r;
                    boolean half = (r - full) >= 0.5f;
                    StringBuilder stars = new StringBuilder();
                    for (int i = 0; i < full; i++) stars.append("★");
                    if (half) stars.append("½");
                    ((TextView) view.findViewById(R.id.info_stars)).setText(stars.toString());

                    return view;
                }
            });

            List<Adventure> adventures = showActiveAdventures
                    ? dbHelper.getActiveAdventures(currentUserId)
                    : dbHelper.getInactiveAdventures(currentUserId);

            if (adventures.isEmpty()) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                        new LatLng(19.4326, -99.1332), 10));
                return;
            }

            LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
            for (Adventure adventure : adventures) {
                LatLng location = new LatLng(adventure.getLatitude(), adventure.getLongitude());
                Marker marker = googleMap.addMarker(new MarkerOptions()
                        .position(location)
                        .title(adventure.getTitle()));
                if (marker != null) marker.setTag(adventure);
                boundsBuilder.include(location);
            }

            googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 150));
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        dbHelper = new DatabaseHelper(getContext());

        if (getArguments() != null) {
            showActiveAdventures = getArguments().getBoolean("showActive", true);
        }

        User user = ((MainActivity) requireActivity()).getCurrentUser();
        if (user != null) currentUserId = user.getId();

        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(callback);
        }
    }
}
