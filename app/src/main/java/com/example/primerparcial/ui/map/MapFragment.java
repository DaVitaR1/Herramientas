package com.example.primerparcial.ui.map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MapFragment extends Fragment {

    private DatabaseHelper dbHelper;
    // NUEVO: Una variable para saber qué tipo de mapa mostrar
    private boolean showActiveAdventures = true;

    private OnMapReadyCallback callback = new OnMapReadyCallback() {
        @Override
        public void onMapReady(GoogleMap googleMap) {
            List<Adventure> adventures;
            // Lógica NUEVA: Carga una lista u otra dependiendo de la variable
            if (showActiveAdventures) {
                adventures = dbHelper.getActiveAdventures();
            } else {
                adventures = dbHelper.getInactiveAdventures();
            }

            if (adventures.isEmpty()) {
                // Si no hay aventuras, centramos el mapa en una ubicación por defecto
                LatLng defaultLocation = new LatLng(19.4326, -99.1332);
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
                return;
            }

            LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

            for (Adventure adventure : adventures) {
                LatLng location = new LatLng(adventure.getLatitude(), adventure.getLongitude());
                googleMap.addMarker(new MarkerOptions()
                        .position(location)
                        .title(adventure.getTitle())
                        .snippet(adventure.getDate()));
                boundsBuilder.include(location);
            }

            LatLngBounds bounds = boundsBuilder.build();
            int padding = 150;
            googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        dbHelper = new DatabaseHelper(getContext());

        // Lógica NUEVA: Leemos el argumento que nos pasaron
        if (getArguments() != null) {
            // Buscamos un argumento llamado "showActive". Si no existe, por defecto es true.
            showActiveAdventures = getArguments().getBoolean("showActive", true);
        }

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