package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OnboardingFavoritosActivity extends AppCompatActivity {

    private List<Restaurante> favoritos;
    private FavoritoAdapter adapter;
    private TextView tvVacio;
    private OnboardingPopup popup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favoritos);

        ImageButton btnVolver = findViewById(R.id.btnVolver);
        ImageButton btnCerrar = findViewById(R.id.btnCerrar);
        RecyclerView rvFavoritos = findViewById(R.id.rvFavoritos);
        tvVacio = findViewById(R.id.tvVacio);

        // El frame OB/Favoritos de Figma solo muestra flecha de volver.
        btnCerrar.setVisibility(View.GONE);

        favoritos = new ArrayList<>(FavoritosHelper.getFavoritos(this));
        // El prototipo muestra una tarjeta. Si aún no hay favoritos, se usa solo
        // en memoria el primer restaurante de prueba; no se modifica SharedPreferences.
        if (favoritos.isEmpty() && !DatosPrueba.getRestaurantes().isEmpty()) {
            favoritos.add(DatosPrueba.getRestaurantes().get(0));
        }

        adapter = new FavoritoAdapter(this, favoritos, new FavoritoAdapter.OnFavoritoListener() {
            @Override
            public void onAbrir(Restaurante restaurante) {
                // En el último frame OB el objetivo es terminar el tutorial.
            }

            @Override
            public void onEliminar(Restaurante restaurante) {
                int posicion = favoritos.indexOf(restaurante);
                if (posicion >= 0) {
                    favoritos.remove(posicion);
                    adapter.notifyItemRemoved(posicion);
                    actualizarVacio();
                }
            }
        });

        rvFavoritos.setLayoutManager(new LinearLayoutManager(this));
        rvFavoritos.setAdapter(adapter);
        actualizarVacio();

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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
                        getString(R.string.onboarding_favoritos_final),
                        350,
                        283,
                        getString(R.string.onboarding_terminar),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                terminar();
                            }
                        },
                        false,
                        null);
            }
        });
    }

    private void actualizarVacio() {
        tvVacio.setVisibility(favoritos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void terminar() {
        OnboardingActivity.irAInicio(this);
    }
}
