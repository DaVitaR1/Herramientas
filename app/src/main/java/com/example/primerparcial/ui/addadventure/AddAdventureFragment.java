package com.example.primerparcial.ui.addadventure;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.primerparcial.MainActivity;
import com.example.primerparcial.R;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.Adventure;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.databinding.FragmentAddAdventureBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddAdventureFragment extends Fragment {

    private FragmentAddAdventureBinding binding;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Uri cameraImageUri;
    private String currentPhotoPath;
    private Location lastKnownLocation;
    private DatabaseHelper dbHelper;
    private int adventureId = -1; // -1 significa "modo agregar", cualquier otro valor es el ID a editar

    // Lanzador para solicitar permisos
    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), results -> {
                if (Boolean.TRUE.equals(results.get(Manifest.permission.CAMERA))) {
                    openCamera();
                } else {
                    Toast.makeText(getContext(), R.string.permission_denied_camera, Toast.LENGTH_SHORT).show();
                }
            });

    // Lanzador para el permiso de ubicación
    private final ActivityResultLauncher<String> requestLocationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    getCurrentLocation();
                } else {
                    Toast.makeText(getContext(), R.string.permission_denied_location, Toast.LENGTH_SHORT).show();
                }
            });

    // Lanzador para el resultado de la cámara
    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            result -> {
                if (result) {
                    Glide.with(requireContext()).load(cameraImageUri).into(binding.imageViewAdventure);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddAdventureBinding.inflate(inflater, container, false);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        dbHelper = new DatabaseHelper(getContext());

        // Verificamos si nos pasaron un ID para editar
        if (getArguments() != null) {
            adventureId = getArguments().getInt("adventure_id", -1);
            if (adventureId != -1) {
                loadAdventureData(adventureId);
            }
        }

        binding.buttonTakePhoto.setOnClickListener(v -> checkCameraPermissionAndOpenCamera());
        binding.buttonGetLocation.setOnClickListener(v -> checkLocationPermissionAndGetLocation());
        binding.buttonSave.setOnClickListener(v -> saveAdventure());
        binding.buttonDelete.setOnClickListener(v -> confirmDelete());

        return binding.getRoot();
    }

    private void loadAdventureData(int id) {
        Adventure adventure = dbHelper.getAdventureById(id);
        if (adventure == null) {
            Toast.makeText(getContext(), "Error: No se encontró la aventura.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.editTextAdventureName.setText(adventure.getTitle());
        binding.editTextAdventureDescription.setText(adventure.getDescription());
        binding.ratingBarAdventure.setRating(adventure.getRating());

        currentPhotoPath = adventure.getPhotoPath();
        if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
            Glide.with(getContext()).load(new File(currentPhotoPath)).into(binding.imageViewAdventure);
        }

        lastKnownLocation = new Location("");
        lastKnownLocation.setLatitude(adventure.getLatitude());
        lastKnownLocation.setLongitude(adventure.getLongitude());

        String coordinates = String.format(Locale.getDefault(), "Lat: %.5f, Lon: %.5f",
                lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude());
        binding.textViewLocation.setText(coordinates);

        binding.buttonSave.setText("Guardar Cambios");
        binding.buttonDelete.setVisibility(android.view.View.VISIBLE);
    }

    private void saveAdventure() {
        String title = binding.editTextAdventureName.getText().toString().trim();
        String description = binding.editTextAdventureDescription.getText().toString().trim();
        float rating = binding.ratingBarAdventure.getRating();

        if (title.isEmpty() || currentPhotoPath == null || currentPhotoPath.isEmpty() || lastKnownLocation == null) {
            Toast.makeText(getContext(), "Por favor, completa todos los campos (título, foto y ubicación).", Toast.LENGTH_LONG).show();
            return;
        }

        // Si es una aventura nueva, validamos la ubicación.
        if (adventureId == -1 && dbHelper.checkLocationExists(lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude())) {
            Toast.makeText(getContext(), "Ya tienes una aventura guardada en esta ubicación.", Toast.LENGTH_SHORT).show();
            return;
        }

        Adventure adventure = new Adventure();
        adventure.setTitle(title);
        adventure.setDescription(description);
        adventure.setRating(rating);
        adventure.setPhotoPath(currentPhotoPath);
        adventure.setLatitude(lastKnownLocation.getLatitude());
        adventure.setLongitude(lastKnownLocation.getLongitude());
        adventure.setIsActive(1);
        User currentUser = ((MainActivity) requireActivity()).getCurrentUser();
        if (currentUser != null) adventure.setUserId(currentUser.getId());

        if (adventureId == -1) {
            // MODO AGREGAR
            String currentDate = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(new Date());
            adventure.setDate(currentDate);
            if (dbHelper.addAdventure(adventure)) {
                Toast.makeText(getContext(), "¡Aventura guardada!", Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
            } else {
                Toast.makeText(getContext(), "Error al guardar la aventura.", Toast.LENGTH_SHORT).show();
            }
        } else {
            // MODO EDITAR
            adventure.setId(adventureId);
            Adventure originalAdventure = dbHelper.getAdventureById(adventureId);
            if (originalAdventure != null) {
                adventure.setDate(originalAdventure.getDate()); // Mantenemos la fecha original
            }

            if (dbHelper.updateAdventure(adventure)) {
                Toast.makeText(getContext(), "¡Aventura actualizada!", Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
            } else {
                Toast.makeText(getContext(), "Error al actualizar la aventura.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar aventura")
                .setMessage("¿Estás seguro de que quieres eliminar esta aventura? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (d, w) -> {
                    dbHelper.deleteAdventure(adventureId);
                    Toast.makeText(getContext(), "Aventura eliminada", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this).navigateUp();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void checkCameraPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            requestPermissionLauncher.launch(new String[]{Manifest.permission.CAMERA});
        }
    }

    private void openCamera() {
        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                cameraImageUri = FileProvider.getUriForFile(requireContext(),
                        "com.example.primerparcial.fileprovider",
                        photoFile);
                takePictureLauncher.launch(cameraImageUri);
            }
        } catch (IOException ex) {
            Toast.makeText(getContext(), "Error al crear el archivo de imagen.", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void checkLocationPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        CancellationTokenSource cancellationTokenSource = new CancellationTokenSource();
        fusedLocationProviderClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.getToken())
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        lastKnownLocation = location;
                        String coordinates = String.format(Locale.getDefault(), "Lat: %.5f, Lon: %.5f",
                                location.getLatitude(), location.getLongitude());
                        binding.textViewLocation.setText(coordinates);
                    } else {
                        binding.textViewLocation.setText("No se pudo obtener la ubicación. Activa el GPS.");
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}