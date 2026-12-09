package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Añade una a una las personas del Modo Familiar (nombre + alérgenos).
 * Extras: "email", "total". Al terminar la última guarda todo y muestra el popup del tutorial.
 */
public class AnadirPersonasActivity extends AppCompatActivity {
    private String email;
    private int total = 1, actual = 0;
    private JSONArray familiares = new JSONArray();
    private ArrayList<String> alergenosActual = new ArrayList<>();

    private TextView tvProgreso, tvResumen;
    private TextInputEditText etNombre;
    private MaterialButton btnContinuar;

    private final ActivityResultLauncher<Intent> selector = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() == RESULT_OK && r.getData() != null) {
                    ArrayList<String> sel = r.getData().getStringArrayListExtra("alergenos");
                    alergenosActual = sel != null ? sel : new ArrayList<>();
                    actualizarResumen();
                }
            });

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_anadir_personas);
        email = getIntent().getStringExtra("email");
        total = Math.max(1, getIntent().getIntExtra("total", 1));

        if (b != null) {                                  // restaurar tras girar la pantalla
            actual = b.getInt("actual", 0);
            try { familiares = new JSONArray(b.getString("familiares", "[]")); }
            catch (JSONException e) { familiares = new JSONArray(); }
            ArrayList<String> alg = b.getStringArrayList("alg");
            if (alg != null) alergenosActual = alg;
        }

        tvProgreso   = findViewById(R.id.tvProgreso);
        tvResumen    = findViewById(R.id.tvResumen);
        etNombre     = findViewById(R.id.etNombre);
        btnContinuar = findViewById(R.id.btnContinuar);

        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        findViewById(R.id.btnAlergenosPersona).setOnClickListener(v -> {
            String nombre = etNombre.getText() == null ? "" : etNombre.getText().toString().trim();
            selector.launch(new Intent(this, AlergenosActivity.class)
                    .putExtra("modo", "FAMILIAR")
                    .putExtra("email", email)
                    .putExtra("nombre", nombre)
                    .putStringArrayListExtra("preseleccionados", alergenosActual));
        });

        btnContinuar.setOnClickListener(v -> continuar());
        mostrarPersona();
    }

    private void continuar() {
        String nombre = etNombre.getText() == null ? "" : etNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(this, R.string.mf_error_nombre, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            JSONObject o = new JSONObject();
            o.put("nombre", nombre);
            o.put("alergenos", new JSONArray(alergenosActual));
            familiares.put(o);
        } catch (JSONException ignored) { }

        if (actual + 1 < total) {
            actual++;
            alergenosActual = new ArrayList<>();
            etNombre.setText("");
            mostrarPersona();
        } else {
            AlergenosHelper.guardarFamiliares(this, email, familiares);
            AlergenosHelper.setModoFamiliar(this, email, true);
            PopupHelper.mostrarComoFunciona(this, email);   // fin del Modo Familiar -> popup
        }
    }

    private void mostrarPersona() {
        tvProgreso.setText(getString(R.string.mf_persona_progreso, actual + 1, total));
        btnContinuar.setText(actual + 1 < total ? R.string.btn_continuar : R.string.onboarding_terminar);
        actualizarResumen();
    }

    private void actualizarResumen() {
        tvResumen.setText(alergenosActual.isEmpty()
                ? getString(R.string.mf_sin_alergenos)
                : getString(R.string.mf_alergenos_resumen, android.text.TextUtils.join(", ", alergenosActual)));
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("actual", actual);
        out.putString("familiares", familiares.toString());
        out.putStringArrayList("alg", alergenosActual);
    }
}