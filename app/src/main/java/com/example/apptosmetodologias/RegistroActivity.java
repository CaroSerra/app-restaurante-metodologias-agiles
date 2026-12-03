package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// REGISTRO

public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre, etApellido, etEmail, etPassword;
    private Button btnRegistrar, btnGoogle;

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
        btnGoogle = findViewById(R.id.btnGoogleRegistro);

        btnRegistrar.setOnClickListener(v -> registrarConEmail());
        btnGoogle.setOnClickListener(v -> registrarConGoogle());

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
            // TODO: ir a AlergenosActivity cuando esté hecha
            finish(); // vuelve al login, que ya mostrará este email
        }
    }

    private void registrarConGoogle() {
        GoogleAuthHelper.iniciarSesion(this, new GoogleAuthHelper.Callback() {
            @Override
            public void onExito(String email, String nombre, String apellido) {
                // Si ya existía la cuenta, se reutiliza
                if (!UsuariosHelper.existe(RegistroActivity.this, email)) {
                    UsuariosHelper.registrar(RegistroActivity.this,
                            nombre, apellido, email, null, "google");
                }
                UsuariosHelper.iniciarSesion(RegistroActivity.this, email);
                Toast.makeText(RegistroActivity.this, R.string.registro_ok,
                        Toast.LENGTH_SHORT).show();

                // TODO: ir a AlergenosActivity cuando esté hecha
                Intent i = new Intent(RegistroActivity.this, InicioActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            }

            @Override
            public void onError(boolean cancelado) {
                if (!cancelado) {
                    Toast.makeText(RegistroActivity.this, R.string.error_google,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}