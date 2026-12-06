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

        // Modo familia: se guarda en cuanto se marca / desmarca
        cbModoFamilia.setChecked(prefs.getBoolean("modoFamilia", false));
        cbModoFamilia.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("modoFamilia", isChecked).apply();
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

        // Alérgenos: aún sin pantalla
        tvAlergenos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PerfilActivity.this, R.string.proximamente, Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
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
