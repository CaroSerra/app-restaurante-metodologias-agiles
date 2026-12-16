package com.example.apptosmetodologias;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.imageview.ShapeableImageView;

// PERFIL

public class PerfilActivity extends AppCompatActivity {

    private ImageButton btnVolver, btnCerrar, btnEditar;
    private TextView tvNombre, tvEmail, tvAlergenos;
    private MaterialCheckBox cbModoFamilia;
    private MaterialButton btnFavoritos;
    private ShapeableImageView ivAvatar;
    private TextView tvAlergenosResumen, tvFamiliares;
    private String email = "";
    private SharedPreferences prefs;

    // Abre Favoritos y, si el usuario toca un restaurante, reenvía su id al mapa
    // para que abra el detalle (Inicio ya sabe gestionar ese resultado).
    private final ActivityResultLauncher<Intent> favoritosLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        setResult(RESULT_OK, result.getData());
                        finish();
                    }
                }
            });

    // Selector de fotos del sistema (no necesita permisos). Si el usuario elige una,
    // se guarda reducida en el almacenamiento interno y se muestra en el avatar.
    private final ActivityResultLauncher<PickVisualMediaRequest> fotoLauncher = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(),
            uri -> {
                if (uri == null) return;
                final android.content.Context app = getApplicationContext();
                new Thread(() -> {
                    final boolean ok = PerfilFoto.guardar(app, uri);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (ok) {
                            PerfilFoto.aplicar(this, ivAvatar, 4);
                        } else {
                            Toast.makeText(this, R.string.perfil_foto_error, Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();
            });

    // Editar los alérgenos desde el perfil: se reutiliza la pantalla de selección en modo
    // "FAMILIAR" (devuelve la lista) y aquí se guardan en el usuario de la sesión.
    private final ActivityResultLauncher<Intent> alergenosLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> sel = result.getData().getStringArrayListExtra("alergenos");
                    AlergenosHelper.guardarAlergenos(this, email,
                            sel == null ? new HashSet<String>() : new HashSet<>(sel));
                    actualizarResumen();
                }
            });

    private void elegirFoto() {
        fotoLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        prefs = getSharedPreferences("datos", MODE_PRIVATE);

        btnVolver = findViewById(R.id.btnVolver);
        btnCerrar = findViewById(R.id.btnCerrar);
        btnEditar = findViewById(R.id.btnEditar);
        tvNombre = findViewById(R.id.tvNombre);
        tvEmail = findViewById(R.id.tvEmail);
        tvAlergenos = findViewById(R.id.tvAlergenos);
        cbModoFamilia = findViewById(R.id.cbModoFamilia);
        btnFavoritos = findViewById(R.id.btnFavoritos);
        ivAvatar = findViewById(R.id.ivAvatar);
        tvAlergenosResumen = findViewById(R.id.tvAlergenosResumen);
        tvFamiliares = findViewById(R.id.tvFamiliares);
        email = UsuariosHelper.getSesionEmail(this);

        PerfilFoto.aplicar(this, ivAvatar, 4);

        rellenarDatos();

        View.OnClickListener cerrarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnVolver.setOnClickListener(cerrarListener);
        btnCerrar.setOnClickListener(cerrarListener);

        // Modo familiar: lo elegido en el registro, guardado en el usuario de la sesión.
        // El estado inicial se pone ANTES de enganchar el listener.
        cbModoFamilia.setChecked(AlergenosHelper.isModoFamiliar(this, email));
        cbModoFamilia.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                AlergenosHelper.setModoFamiliar(PerfilActivity.this, email, isChecked);
                actualizarResumen();
            }
        });

        btnFavoritos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                favoritosLauncher.launch(new Intent(PerfilActivity.this, FavoritosActivity.class));
            }
        });

        // Editar: subir foto de perfil (también al tocar el propio avatar)
        View.OnClickListener fotoListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                elegirFoto();
            }
        };
        btnEditar.setOnClickListener(fotoListener);
        ivAvatar.setOnClickListener(fotoListener);

        // Alérgenos activos +: editar la selección guardada en el registro
        tvAlergenos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alergenosLauncher.launch(new Intent(PerfilActivity.this, AlergenosActivity.class)
                        .putExtra("modo", "FAMILIAR")
                        .putExtra("email", email)
                        .putStringArrayListExtra("preseleccionados",
                                new ArrayList<>(AlergenosHelper.getAlergenos(PerfilActivity.this, email))));
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarResumen();
    }

    // Muestra los alérgenos y los familiares guardados para este usuario.
    private void actualizarResumen() {
        Set<String> propios = AlergenosHelper.getAlergenos(this, email);
        StringBuilder texto = new StringBuilder();
        for (String alergeno : AlergenosHelper.LISTA) {
            if (!propios.contains(alergeno)) continue;
            if (texto.length() > 0) texto.append(" · ");
            texto.append(Traducciones.t(this, alergeno));
        }
        tvAlergenosResumen.setText(texto.length() == 0
                ? getString(R.string.perfil_sin_alergenos) : texto.toString());

        org.json.JSONArray familiares = AlergenosHelper.getFamiliares(this, email);
        StringBuilder nombres = new StringBuilder();
        for (int i = 0; i < familiares.length(); i++) {
            org.json.JSONObject f = familiares.optJSONObject(i);
            if (f == null || f.optString("nombre").isEmpty()) continue;
            if (nombres.length() > 0) nombres.append(", ");
            nombres.append(f.optString("nombre"));
        }
        boolean mostrar = AlergenosHelper.isModoFamiliar(this, email) && nombres.length() > 0;
        tvFamiliares.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        if (mostrar) tvFamiliares.setText(getString(R.string.perfil_familiares, nombres.toString()));
    }

    // Recupera el usuario asociado a la sesión activa.
    private void rellenarDatos() {
        org.json.JSONObject usuario = UsuariosHelper.getUsuarioSesion(this);

        if (usuario == null) {
            tvNombre.setText(R.string.resena_anonimo);
            tvEmail.setText("");
            return;
        }

        String nombre = usuario.optString("nombre", "").trim();
        String apellido = usuario.optString("apellido", "").trim();
        String email = usuario.optString("email", "").trim();

        String nombreCompleto = (nombre + " " + apellido).trim();
        tvNombre.setText(nombreCompleto.isEmpty()
                ? getString(R.string.resena_anonimo) : nombreCompleto);
        tvEmail.setText(email);
    }
}
