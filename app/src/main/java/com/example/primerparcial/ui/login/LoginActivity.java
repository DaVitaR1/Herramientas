package com.example.primerparcial.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.primerparcial.MainActivity;
import com.example.primerparcial.databinding.ActivityLoginBinding;
import com.google.android.material.snackbar.Snackbar;

public class LoginActivity extends AppCompatActivity {

    // ViewBinding para acceder a las vistas de forma segura
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflamos el layout usando ViewBinding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configuramos el listener para el botón de login
        binding.buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Llamamos a la función para validar el acceso
                validateLogin(view);
            }
        });
    }

    private void validateLogin(View view) {
        // Obtenemos el texto de los campos de usuario y contraseña
        String username = binding.editTextUser.getText().toString().trim();
        String password = binding.editTextPassword.getText().toString();

        // Verificamos que los campos no estén vacíos
        if (username.isEmpty() || password.isEmpty()) {
            Snackbar.make(view, "Por favor, completa ambos campos", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validación simple con las nuevas credenciales
        if (username.equals("user") && password.equals("123")) {
            Toast.makeText(LoginActivity.this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();

            // Si el login es correcto, iniciamos la MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);

            // Finalizamos LoginActivity para que el usuario no pueda volver con el botón "atrás"
            finish();
        } else {
            // Si las credenciales son incorrectas, mostramos un error
            Snackbar.make(view, "Email o contraseña incorrectos", Snackbar.LENGTH_LONG).show();
        }
    }
}

