package com.example.apptosmetodologias;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

public class ConfiguracionActivity extends AppCompatActivity {

    private static final String PREFS_CONFIG = "preferencias_configuracion";
    private static final String KEY_TEXTO_GRANDE = "texto_grande";
    private static final String KEY_ALTO_CONTRASTE = "alto_contraste";
    private static final String KEY_NOTIFICACIONES = "notificaciones_activas";
    private static final String KEY_IDIOMA = "idioma";

    private ImageButton btnCerrar;
    private TextView tvUsuario;
    private View cardMiPerfil, rowCerrarSesion;
    private SharedPreferences preferencias;

    private final ActivityResultLauncher<Intent> perfilLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        setResult(RESULT_OK, result.getData());
                        finish();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_configuracion);
        preferencias = getSharedPreferences(PREFS_CONFIG, MODE_PRIVATE);

        btnCerrar = findViewById(R.id.btnCerrar);
        tvUsuario = findViewById(R.id.tvUsuario);
        cardMiPerfil = findViewById(R.id.cardMiPerfil);
        rowCerrarSesion = findViewById(R.id.rowCerrarSesion);

        btnCerrar.setOnClickListener(v -> finish());
        cardMiPerfil.setOnClickListener(v -> perfilLauncher.launch(
                new Intent(this, PerfilActivity.class)));

        findViewById(R.id.rowAccesibilidad).setOnClickListener(v -> mostrarAccesibilidad());
        findViewById(R.id.rowIdioma).setOnClickListener(v -> mostrarIdioma());
        findViewById(R.id.rowNotificaciones).setOnClickListener(v -> mostrarNotificaciones());
        findViewById(R.id.rowPrivacidad).setOnClickListener(v -> mostrarPrivacidad());
        findViewById(R.id.rowPreguntas).setOnClickListener(v -> mostrarPreguntas());
        findViewById(R.id.rowAyuda).setOnClickListener(v -> mostrarAyuda());

        // Repetir el tutorial completo desde el primer paso.
        findViewById(R.id.rowOnboarding).setOnClickListener(v -> {
            Intent intent = new Intent(this, OnboardingActivity.class);
            intent.putExtra(OnboardingActivity.EXTRA_FORCE_ONBOARDING, true);
            intent.putExtra(OnboardingActivity.EXTRA_SKIP_ALL, false);
            startActivity(intent);
        });

        rowCerrarSesion.setOnClickListener(v -> confirmarCerrarSesion());
        aplicarAccesibilidad();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override protected void onResume() {
        super.onResume();
        JSONObject usuario = UsuariosHelper.getUsuarioSesion(this);
        String nombre = usuario == null ? "" : usuario.optString("nombre", "").trim();
        String apellido = usuario == null ? "" : usuario.optString("apellido", "").trim();
        String completo = (nombre + " " + apellido).trim();
        tvUsuario.setText(completo.isEmpty() ? getString(R.string.resena_anonimo) : completo);
        PerfilFoto.aplicar(this, (com.google.android.material.imageview.ShapeableImageView) findViewById(R.id.ivAvatarConfig), 3);
        if (preferencias != null) aplicarAccesibilidad();
    }

    private void mostrarAccesibilidad() {
        final boolean[] seleccion = {
                preferencias.getBoolean(KEY_TEXTO_GRANDE, false),
                preferencias.getBoolean(KEY_ALTO_CONTRASTE, false)
        };
        String[] opciones = {getString(R.string.accesibilidad_texto_grande), getString(R.string.accesibilidad_contraste)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.config_accesibilidad)
                .setMultiChoiceItems(opciones, seleccion, (dialog, which, checked) -> seleccion[which] = checked)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.guardar, (dialog, which) -> {
                    preferencias.edit().putBoolean(KEY_TEXTO_GRANDE, seleccion[0])
                            .putBoolean(KEY_ALTO_CONTRASTE, seleccion[1]).apply();
                    aplicarAccesibilidad();
                    Toast.makeText(this, R.string.accesibilidad_guardada, Toast.LENGTH_SHORT).show();
                }).show();
    }

    private void aplicarAccesibilidad() {
        if (preferencias == null) return;
        boolean grande = preferencias.getBoolean(KEY_TEXTO_GRANDE, false);
        boolean contraste = preferencias.getBoolean(KEY_ALTO_CONTRASTE, false);
        View raiz = findViewById(R.id.main);
        aplicarTextoRecursivo(raiz, grande);
        if (contraste) {
            raiz.setBackgroundColor(Color.WHITE);
            ponerTextoOscuro(raiz);
        } else {
            raiz.setBackgroundColor(getColor(R.color.neutral_075));
            restaurarColorTexto(raiz);
        }
    }

    private void aplicarTextoRecursivo(View view, boolean grande) {
        if (view instanceof TextView) {
            TextView texto = (TextView) view;
            Object valorGuardado = texto.getTag(R.id.tag_tamano_texto);
            float base;
            if (valorGuardado instanceof Float) {
                base = (Float) valorGuardado;
            } else {
                base = texto.getTextSize() / getResources().getDisplayMetrics().scaledDensity;
                texto.setTag(R.id.tag_tamano_texto, base);
            }
            texto.setTextSize(base + (grande ? 3f : 0f));
        } else if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup grupo = (android.view.ViewGroup) view;
            for (int i = 0; i < grupo.getChildCount(); i++) aplicarTextoRecursivo(grupo.getChildAt(i), grande);
        }
    }

    private void ponerTextoOscuro(View view) {
        if (view instanceof TextView) {
            TextView texto = (TextView) view;
            if (texto.getTag(R.id.tag_color_texto) == null) {
                texto.setTag(R.id.tag_color_texto, texto.getCurrentTextColor());
            }
            texto.setTextColor(Color.BLACK);
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup grupo = (android.view.ViewGroup) view;
            for (int i = 0; i < grupo.getChildCount(); i++) ponerTextoOscuro(grupo.getChildAt(i));
        }
    }

    private void restaurarColorTexto(View view) {
        if (view instanceof TextView) {
            TextView texto = (TextView) view;
            Object colorGuardado = texto.getTag(R.id.tag_color_texto);
            if (colorGuardado instanceof Integer) texto.setTextColor((Integer) colorGuardado);
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup grupo = (android.view.ViewGroup) view;
            for (int i = 0; i < grupo.getChildCount(); i++) restaurarColorTexto(grupo.getChildAt(i));
        }
    }

    private void mostrarIdioma() {
        String[] idiomas = {
                getString(R.string.idioma_espanol),
                getString(R.string.idioma_ingles),
                getString(R.string.idioma_frances),
                getString(R.string.idioma_catalan)
        };
        String actual = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        int seleccionado = actual.startsWith("en") ? 1 : actual.startsWith("fr") ? 2 : actual.startsWith("ca") ? 3 : 0;
        new AlertDialog.Builder(this).setTitle(R.string.idioma_titulo)
                .setSingleChoiceItems(idiomas, seleccionado, (dialog, which) -> {
                    String[] codigos = {"es", "en", "fr", "ca"};
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(codigos[which]));
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void mostrarNotificaciones() {
        boolean activas = preferencias.getBoolean(KEY_NOTIFICACIONES, true);
        new AlertDialog.Builder(this).setTitle(R.string.config_notificaciones)
                .setMessage(R.string.notificaciones_descripcion)
                .setPositiveButton(activas ? R.string.desactivar : R.string.activar, (dialog, which) -> {
                    boolean nuevoEstado = !activas;
                    preferencias.edit().putBoolean(KEY_NOTIFICACIONES, nuevoEstado).apply();
                    Toast.makeText(this, nuevoEstado ? R.string.notificaciones_activadas : R.string.notificaciones_desactivadas, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancelar, null).show();
    }

    private void mostrarPrivacidad() {
        new AlertDialog.Builder(this).setTitle(R.string.config_privacidad)
                .setMessage(R.string.privacidad_texto)
                .setPositiveButton(R.string.entendido, null).show();
    }

    private void mostrarPreguntas() {
        String[] preguntas = {
                getString(R.string.faq_perfil), getString(R.string.faq_favoritos),
                getString(R.string.faq_onboarding), getString(R.string.faq_sesion)
        };
        String[] respuestas = {
                getString(R.string.faq_perfil_respuesta), getString(R.string.faq_favoritos_respuesta),
                getString(R.string.faq_onboarding_respuesta), getString(R.string.faq_sesion_respuesta)
        };
        new AlertDialog.Builder(this).setTitle(R.string.config_preguntas)
                .setItems(preguntas, (dialog, which) -> new AlertDialog.Builder(this)
                        .setTitle(preguntas[which]).setMessage(respuestas[which])
                        .setPositiveButton(R.string.volver, (d, w) -> mostrarPreguntas()).show())
                .setNegativeButton(R.string.cancelar, null).show();
    }

    private void mostrarAyuda() {
        new AlertDialog.Builder(this).setTitle(R.string.config_ayuda)
                .setMessage(R.string.ayuda_texto)
                .setPositiveButton(R.string.ver_faq, (dialog, which) -> mostrarPreguntas())
                .setNegativeButton(R.string.cancelar, null).show();
    }

    private void confirmarCerrarSesion() {
        new AlertDialog.Builder(this).setTitle(R.string.config_cerrar_sesion)
                .setMessage(R.string.cerrar_sesion_confirmacion)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.config_cerrar_sesion, (dialog, which) -> {
                    UsuariosHelper.cerrarSesion(this);
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }).show();
    }
}
