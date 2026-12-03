package com.example.apptosmetodologias;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class PerfilOnboardingActivity extends AppCompatActivity {

    private OnboardingPopup popup;
    private int pasoPerfil = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil_onboarding);

        ImageButton btnVolver = findViewById(R.id.btnVolverPerfil);
        ImageButton btnCerrar = findViewById(R.id.btnCerrarPerfil);
        TextView tvNombre = findViewById(R.id.tvNombrePerfil);
        TextView tvCorreo = findViewById(R.id.tvCorreoPerfil);
        TextView tvAlergenos = findViewById(R.id.tvAlergenosPerfil);
        CheckBox cbModoFamilia = findViewById(R.id.cbModoFamilia);
        MaterialButton btnFavoritos = findViewById(R.id.btnFavoritosPerfil);

        SharedPreferences datos = getSharedPreferences("datos", MODE_PRIVATE);
        String nombre = datos.getString("nombre", "");
        String apellido = datos.getString("apellido", "");
        String correo = datos.getString("email", "");

        String nombreCompleto = (nombre + " " + apellido).trim();
        tvNombre.setText(nombreCompleto.isEmpty()
                ? getString(R.string.perfil_nombre_placeholder)
                : nombreCompleto);
        tvCorreo.setText(correo.isEmpty()
                ? getString(R.string.perfil_correo_placeholder)
                : correo);

        View.OnClickListener cerrarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnVolver.setOnClickListener(cerrarListener);
        btnCerrar.setOnClickListener(cerrarListener);

        tvAlergenos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pasoPerfil == 0) {
                    mostrarModoFamilia();
                }
            }
        });

        cbModoFamilia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pasoPerfil == 1) {
                    devolver(false);
                }
            }
        });

        btnFavoritos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                devolver(false);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        popup = new OnboardingPopup(this);
        findViewById(android.R.id.content).post(new Runnable() {
            @Override
            public void run() {
                mostrarAlergenos();
            }
        });
    }

    private void mostrarAlergenos() {
        pasoPerfil = 0;
        popup.show(
                getString(R.string.onboarding_alergenos),
                631,
                283,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mostrarModoFamilia();
                    }
                },
                true,
                saltarListener());
    }

    private void mostrarModoFamilia() {
        pasoPerfil = 1;
        popup.show(
                getString(R.string.onboarding_familia),
                630,
                283,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        devolver(false);
                    }
                },
                true,
                saltarListener());
    }

    private View.OnClickListener saltarListener() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                devolver(true);
            }
        };
    }

    private void devolver(boolean saltarTodo) {
        if (saltarTodo) {
            OnboardingActivity.irAInicio(this);
            return;
        }

        Intent data = new Intent();
        data.putExtra(OnboardingActivity.EXTRA_SKIP_ALL, false);
        setResult(RESULT_OK, data);
        finish();
    }
}
