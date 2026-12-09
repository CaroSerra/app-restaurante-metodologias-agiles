package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.TextViewCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Selección de alérgenos.
 * Extras: "modo" = "REGISTRO" | "FAMILIAR", "email", y (solo FAMILIAR) "nombre" y "preseleccionados".
 * REGISTRO  -> guarda en el usuario y sigue a ActivarMFActivity.
 * FAMILIAR  -> devuelve la lista en el resultado ("alergenos") a AnadirPersonasActivity.
 */
public class AlergenosActivity extends AppCompatActivity {
    private final List<CheckBox> checks = new ArrayList<>();
    private String modo, email;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_alergenos);
        modo  = getIntent().getStringExtra("modo");
        email = getIntent().getStringExtra("email");
        String nombre = getIntent().getStringExtra("nombre");
        boolean familiar = "FAMILIAR".equals(modo);

        TextView sub = findViewById(R.id.tvSubtitulo);
        if (familiar && nombre != null && !nombre.isEmpty())
            sub.setText(getString(R.string.alergenos_subtitulo_familiar, nombre));
        else
            sub.setText(R.string.alergenos_subtitulo);

        // Casillas ya marcadas (al volver a editar)
        Set<String> pre = new HashSet<>();
        ArrayList<String> extra = getIntent().getStringArrayListExtra("preseleccionados");
        if (extra != null) pre.addAll(extra);
        else if (!familiar) pre.addAll(AlergenosHelper.getAlergenos(this, email));

        GridLayout grid = findViewById(R.id.gridAlergenos);
        for (String a : AlergenosHelper.LISTA) {
            MaterialCheckBox cb = new MaterialCheckBox(this);
            cb.setText(a);
            cb.setChecked(pre.contains(a));
            TextViewCompat.setTextAppearance(cb, R.style.TextAppearance_App_Option);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            cb.setLayoutParams(lp);
            grid.addView(cb);
            checks.add(cb);
        }

        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        MaterialButton masTarde = findViewById(R.id.btnMasTarde);
        masTarde.setVisibility(familiar ? View.GONE : View.VISIBLE);
        masTarde.setOnClickListener(v -> siguiente());   // sin guardar alérgenos

        findViewById(R.id.btnContinuar).setOnClickListener(v -> {
            ArrayList<String> sel = new ArrayList<>();
            for (CheckBox cb : checks) if (cb.isChecked()) sel.add(cb.getText().toString());

            if (familiar) {                       // devolver a AnadirPersonasActivity
                setResult(RESULT_OK, new Intent().putStringArrayListExtra("alergenos", sel));
                finish();
            } else {
                AlergenosHelper.guardarAlergenos(this, email, new HashSet<>(sel));
                siguiente();
            }
        });
    }

    private void siguiente() {
        startActivity(new Intent(AlergenosActivity.this, ActivarMFActivity.class).putExtra("email", email));
    }
}