package com.example.apptosmetodologias;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

public class PerfilOnboardingActivity extends AppCompatActivity {

    private OnboardingPopup popup;
    private int pasoPerfil = 0;
    private MaterialCheckBox cbModoFamilia;
    private final ActivityResultLauncher<Intent> favoritosLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    setResult(RESULT_OK, result.getData());
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil_onboarding);

        ImageButton btnVolver = findViewById(R.id.btnVolver);
        ImageButton btnCerrar = findViewById(R.id.btnCerrar);
        ImageButton btnEditar = findViewById(R.id.btnEditar);
        TextView tvNombre = findViewById(R.id.tvNombre);
        TextView tvEmail = findViewById(R.id.tvEmail);
        TextView tvAlergenos = findViewById(R.id.tvAlergenos);
        cbModoFamilia = findViewById(R.id.cbModoFamilia);
        MaterialButton btnFavoritos = findViewById(R.id.btnFavoritos);

        rellenarDatos(tvNombre, tvEmail);
        SharedPreferences prefs = getSharedPreferences("datos", MODE_PRIVATE);
        cbModoFamilia.setChecked(prefs.getBoolean("modoFamilia", false));
        cbModoFamilia.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean("modoFamilia", checked).apply());

        View.OnClickListener cerrar = v -> finish();
        btnVolver.setOnClickListener(cerrar);
        btnCerrar.setOnClickListener(cerrar);
        btnEditar.setOnClickListener(v -> mostrarAlergenos());
        tvAlergenos.setOnClickListener(v -> {
            if (pasoPerfil == 0) mostrarModoFamilia();
        });
        cbModoFamilia.setOnClickListener(v -> {
            if (pasoPerfil == 1) devolver(false);
        });
        btnFavoritos.setOnClickListener(v -> {
            if (pasoPerfil >= 1) devolver(false);
            else favoritosLauncher.launch(new Intent(this, FavoritosActivity.class));
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        popup = new OnboardingPopup(this);
        findViewById(android.R.id.content).post(this::mostrarAlergenos);
    }

    private void rellenarDatos(TextView nombreView, TextView emailView) {
        org.json.JSONObject usuario = UsuariosHelper.getUsuarioSesion(this);
        if (usuario == null) {
            nombreView.setText(R.string.resena_anonimo);
            emailView.setText("");
            return;
        }
        String nombre = usuario.optString("nombre", "").trim();
        String apellido = usuario.optString("apellido", "").trim();
        String completo = (nombre + " " + apellido).trim();
        nombreView.setText(completo.isEmpty() ? getString(R.string.resena_anonimo) : completo);
        emailView.setText(usuario.optString("email", "").trim());
    }

    private void mostrarAlergenos() {
        pasoPerfil = 0;
        popup.show(getString(R.string.onboarding_alergenos), 631, 283,
                getString(R.string.onboarding_continuar), v -> mostrarModoFamilia(),
                true, saltarListener());
    }

    private void mostrarModoFamilia() {
        pasoPerfil = 1;
        popup.show(getString(R.string.onboarding_familia), 630, 283,
                getString(R.string.onboarding_continuar), v -> devolver(false),
                true, saltarListener());
    }

    private View.OnClickListener saltarListener() {
        return v -> devolver(true);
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
