package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

/** Cuántas personas (sin contarte a ti) vas a añadir al Modo Familiar. */
public class NumPersonasActivity extends AppCompatActivity {
    private static final int MIN = 1, MAX = 10;
    private int n = 1;
    private TextView tvNumero;
    private MaterialButton btnMenos, btnMas;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_num_personas);
        String email = getIntent().getStringExtra("email");
        if (b != null) n = b.getInt("n", 1);

        tvNumero = findViewById(R.id.tvNumero);
        btnMenos = findViewById(R.id.btnMenos);
        btnMas   = findViewById(R.id.btnMas);

        btnMenos.setOnClickListener(v -> { if (n > MIN) { n--; actualizar(); } });
        btnMas.setOnClickListener(v -> { if (n < MAX) { n++; actualizar(); } });
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());
        findViewById(R.id.btnContinuar).setOnClickListener(v ->
                startActivity(new Intent(this, AnadirPersonasActivity.class)
                        .putExtra("email", email)
                        .putExtra("total", n)));
        actualizar();
    }

    private void actualizar() {
        tvNumero.setText(String.valueOf(n));
        btnMenos.setEnabled(n > MIN);
        btnMas.setEnabled(n < MAX);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("n", n);
    }
}