package com.example.primerparcial.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.primerparcial.MainActivity;
import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.databinding.ActivityLoginBinding;
import com.example.primerparcial.ui.register.RegisterActivity;
import com.google.android.material.snackbar.Snackbar;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.buttonLogin.setOnClickListener(v -> validateLogin(v));

        binding.textViewGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void validateLogin(View view) {
        String email = binding.editTextUser.getText().toString().trim();
        String password = binding.editTextPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Snackbar.make(view, "Por favor, completa ambos campos", Snackbar.LENGTH_LONG).show();
            return;
        }

        User user = dbHelper.getUserByEmailAndPassword(email, password);
        if (user != null) {
            Toast.makeText(this, "¡Bienvenido, " + user.getName() + "!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("USER_ID", user.getId());
            startActivity(intent);
            finish();
        } else {
            Snackbar.make(view, "Correo o contraseña incorrectos", Snackbar.LENGTH_LONG).show();
        }
    }
}
