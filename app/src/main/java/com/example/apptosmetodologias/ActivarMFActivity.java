package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** ¿Quieres activar el Modo Familiar?  Sí -> NumPersonas.  No -> popup del tutorial. */
public class ActivarMFActivity extends AppCompatActivity {
    private String email;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_activar_mf);
        email = getIntent().getStringExtra("email");

        RadioGroup rg = findViewById(R.id.rgModoFamiliar);   // rbSi, rbNo
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        findViewById(R.id.btnContinuar).setOnClickListener(v -> {
            int id = rg.getCheckedRadioButtonId();
            if (id == -1) {
                Toast.makeText(this, R.string.mf_elige_opcion, Toast.LENGTH_SHORT).show();
                return;
            }
            if (id == R.id.rbSi) {
                startActivity(new Intent(this, NumPersonasActivity.class).putExtra("email", email));
            } else {
                AlergenosHelper.setModoFamiliar(this, email, false);
                PopupHelper.mostrarComoFunciona(this, email);   // "No" -> popup
            }
        });
    }
}