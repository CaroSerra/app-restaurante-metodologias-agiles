package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class ReportarOnboardingActivity extends AppCompatActivity {

    private OnboardingPopup popup;
    private EditText etAspecto, etDetalles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reportar_onboarding);

        TextView tvTitulo = findViewById(R.id.tvTituloReportar);
        ImageButton btnCerrar = findViewById(R.id.btnCerrarReportar);
        MaterialButton btnEnviar = findViewById(R.id.btnEnviarReporte);
        etAspecto = findViewById(R.id.etAspecto);
        etDetalles = findViewById(R.id.etDetalles);

        String restaurante = getIntent().getStringExtra(OnboardingActivity.EXTRA_RESTAURANTE);
        if (restaurante == null || restaurante.trim().isEmpty()) {
            restaurante = getString(R.string.onboarding_restaurante_default);
        }
        tvTitulo.setText(getString(R.string.reportar_titulo, restaurante));

        btnCerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!etAspecto.getText().toString().trim().isEmpty()
                        && !etDetalles.getText().toString().trim().isEmpty()) {
                    devolver(false);
                }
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
                popup.show(
                        getString(R.string.onboarding_form_reportar),
                        43,
                        261,
                        getString(R.string.onboarding_continuar),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                devolver(false);
                            }
                        },
                        true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                devolver(true);
                            }
                        });
            }
        });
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
