package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnIniciarSesion;
    private TextView tvCrearCuenta;
    private ImageButton btnGoogle, btnFacebook, btnApple, btnX;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Convierte el usuario único de la versión anterior a la nueva lista
        UsuariosHelper.migrarUsuarioAntiguo(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        tvCrearCuenta = findViewById(R.id.tvCrearCuenta);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnFacebook = findViewById(R.id.btnFacebook);
        btnApple = findViewById(R.id.btnApple);
        btnX = findViewById(R.id.btnX);

        btnIniciarSesion.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim().toLowerCase();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, R.string.error_campos_vacios, Toast.LENGTH_SHORT).show();
            } else if (UsuariosHelper.autenticar(MainActivity.this, email, password) == null) {
                Toast.makeText(MainActivity.this, R.string.error_login, Toast.LENGTH_SHORT).show();
            } else {
                UsuariosHelper.iniciarSesion(MainActivity.this, email);
                irAInicio();
            }
        });

        tvCrearCuenta.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegistroActivity.class)));

        // Google: si la cuenta existe entra; si no, la crea y entra
        btnGoogle.setOnClickListener(v -> GoogleAuthHelper.iniciarSesion(this,
                new GoogleAuthHelper.Callback() {
                    @Override
                    public void onExito(String email, String nombre, String apellido) {
                        if (!UsuariosHelper.existe(MainActivity.this, email)) {
                            UsuariosHelper.registrar(MainActivity.this,
                                    nombre, apellido, email, null, "google");
                        }
                        UsuariosHelper.iniciarSesion(MainActivity.this, email);
                        irAInicio();
                    }

                    @Override
                    public void onError(boolean cancelado) {
                        if (!cancelado) {
                            Toast.makeText(MainActivity.this, R.string.error_login,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }));

        // Resto de logins sociales: de momento sin funcionalidad
        View.OnClickListener socialListener = v ->
                Toast.makeText(MainActivity.this, R.string.proximamente, Toast.LENGTH_SHORT).show();
        btnFacebook.setOnClickListener(socialListener);
        btnApple.setOnClickListener(socialListener);
        btnX.setOnClickListener(socialListener);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void irAInicio() {
        startActivity(new Intent(MainActivity.this, InicioActivity.class));
        finish(); // para que "atrás" no vuelva al login
    }

    // Se ejecuta cada vez que se muestra el login (también al volver del registro)
    @Override
    protected void onResume() {
        super.onResume();
        etEmail.setText(UsuariosHelper.getUltimoEmail(this));
        etPassword.setText("");
    }
}