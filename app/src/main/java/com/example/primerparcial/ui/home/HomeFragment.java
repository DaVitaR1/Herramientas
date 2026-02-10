package com.example.primerparcial.ui.home;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.primerparcial.R;
import com.example.primerparcial.databinding.FragmentHomeBinding;

import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ExoPlayer player;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // --- ¡CÓDIGO ACTIVADO! ---
        // Ahora sí llamamos al método para que el video se cargue.
        initializePlayer();

        return root;
    }

    private void initializePlayer() {
        // --- ¡CÓDIGO ACTIVADO! ---
        // Creamos el reproductor y le asignamos el video.
        player = new ExoPlayer.Builder(requireContext()).build();
        binding.videoView.setPlayer(player);
        Uri videoUri = Uri.parse("android.resource://" + requireActivity().getPackageName() + "/" + R.raw.intro);
        MediaItem mediaItem = MediaItem.fromUri(videoUri);
        player.setMediaItem(mediaItem);
        player.prepare();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Pausamos el reproductor si el fragmento no está visible para ahorrar batería.
        if (player != null) {
            player.pause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Si por alguna razón el reproductor se destruyó, lo reiniciamos al volver.
        if (player == null) {
            initializePlayer();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Es MUY IMPORTANTE liberar los recursos del reproductor para evitar que la app consuma memoria.
        if (player != null) {
            player.release();
            player = null;
        }
        binding = null;
    }
}

