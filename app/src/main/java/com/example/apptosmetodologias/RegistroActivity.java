package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// REGISTRO (solo con email; el registro con Google se hace desde el login)

public class RegistroActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "extra_email";

    private EditText etNombre, etApellido, etEmail, etPassword;
    private Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);

        UsuariosHelper.migrarUsuarioAntiguo(this);

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {
                registrarConEmail();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void registrarConEmail() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();

        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show();
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.error_email_invalido, Toast.LENGTH_SHORT).show();
        } else if (!UsuariosHelper.registrar(this, nombre, apellido, email, password, "local")) {
            Toast.makeText(this, R.string.error_email_existente, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.registro_ok, Toast.LENGTH_SHORT).show();
            UsuariosHelper.iniciarSesion(this, email);
            Intent intent = new Intent(RegistroActivity.this, AlergenosActivity.class);
            intent.putExtra("modo", "REGISTRO");
            intent.putExtra("email", email);
            startActivity(intent);
            finish(); // opcional: evita volver al formulario de registro con "atrás"
        }
    }
}