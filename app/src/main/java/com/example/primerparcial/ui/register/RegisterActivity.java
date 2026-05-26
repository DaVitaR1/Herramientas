package com.example.primerparcial.ui.register;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.primerparcial.data.db.DatabaseHelper;
import com.example.primerparcial.data.model.User;
import com.example.primerparcial.databinding.ActivityRegisterBinding;
import com.example.primerparcial.ui.login.LoginActivity;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private DatabaseHelper dbHelper;
    private String selectedBirthDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.editTextBirthDate.setOnClickListener(v -> showDatePicker());

        binding.buttonRegister.setOnClickListener(v -> attemptRegister(v));

        binding.textViewGoToLogin.setOnClickListener(v -> {
            finish();
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedBirthDate = day + "/" + (month + 1) + "/" + year;
            binding.editTextBirthDate.setText(selectedBirthDate);
        }, cal.get(Calendar.YEAR) - 18, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void attemptRegister(View view) {
        String name = binding.editTextName.getText().toString().trim();
        String email = binding.editTextEmail.getText().toString().trim();
        String phone = binding.editTextPhone.getText().toString().trim();
        String password = binding.editTextRegPassword.getText().toString();
        String confirmPassword = binding.editTextConfirmPassword.getText().toString();

        // Validar campos vacíos
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty() || selectedBirthDate.isEmpty()) {
            Snackbar.make(view, "Por favor completa todos los campos", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validar teléfono: exactamente 10 dígitos
        if (phone.length() != 10 || !phone.matches("\\d+")) {
            Snackbar.make(view, "El teléfono debe tener exactamente 10 dígitos", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validar formato de correo
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Snackbar.make(view, "El correo electrónico no es válido", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validar longitud de contraseña
        if (password.length() < 6) {
            Snackbar.make(view, "La contraseña debe tener al menos 6 caracteres", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validar que las contraseñas coincidan
        if (!password.equals(confirmPassword)) {
            Snackbar.make(view, "Las contraseñas no coinciden", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validar género seleccionado
        int selectedGenderId = binding.radioGroupGender.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            Snackbar.make(view, "Por favor selecciona tu género", Snackbar.LENGTH_LONG).show();
            return;
        }
        RadioButton selectedGenderButton = findViewById(selectedGenderId);
        String gender = selectedGenderButton.getText().toString();

        // Validar unicidad de correo
        if (dbHelper.isEmailTaken(email)) {
            Snackbar.make(view, "Este correo ya está registrado", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Validar unicidad de teléfono
        if (dbHelper.isPhoneTaken(phone)) {
            Snackbar.make(view, "Este número de teléfono ya está registrado", Snackbar.LENGTH_LONG).show();
            return;
        }

        // Crear y guardar el usuario
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setGender(gender);
        user.setBirthDate(selectedBirthDate);

        if (dbHelper.addUser(user)) {
            Toast.makeText(this, "¡Cuenta creada exitosamente!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Snackbar.make(view, "Error al crear la cuenta. Intenta de nuevo.", Snackbar.LENGTH_LONG).show();
        }
    }
}
