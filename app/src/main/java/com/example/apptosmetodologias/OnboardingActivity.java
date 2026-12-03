package com.example.apptosmetodologias;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.tabs.TabLayout;

/**
 * Tutorial de los frames "On Boarding/Inicio" y "OB/..." de Figma.
 *
 * Reutiliza InicioActivity y cambia solamente el estado visible del tutorial.
 * MainActivity NO debe abrir esta Activity. Las entradas reales son RG/ActivarMF
 * y F/Perfil Configuracion cuando esas pantallas estén implementadas.
 */
public class OnboardingActivity extends InicioActivity {

    public static final String EXTRA_FORCE_ONBOARDING = "forceOnboarding"; // compatibilidad
    public static final String EXTRA_SKIP_ALL = "skipAllOnboarding";
    public static final String EXTRA_RESTAURANTE = "restaurante";

    private static final int PASO_MAPA = 0;
    private static final int PASO_RESTAURANTES = 1;
    private static final int PASO_DETALLE = 2;
    private static final int PASO_COMPARAR = 3;
    private static final int PASO_SELECCIONAR = 4;
    private static final int PASO_LISTO = 5;
    private static final int PASO_VISUALIZACION = 6;
    private static final int PASO_REPORTAR = 7;
    private static final int PASO_RESENA = 8;
    private static final int PASO_PERFIL = 9;
    private static final int PASO_TERMINADO = 10;

    private int paso = PASO_MAPA;
    private boolean onboardingActivo = true;
    private OnboardingPopup popup;

    private RecyclerView rvRestaurantes;
    private View btnComparar;
    private View btnCompararFlotante;
    private View btnPerfil;
    private View btnCerrarDetalle;
    private View detalleTarjeta;
    private ImageButton btnReportarDetalle;
    private View tvAnadirComentario;

    private final ActivityResultLauncher<Intent> reportarLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (resultadoPideSaltar(result)) {
                        terminarOnboarding();
                        return;
                    }

                    if (result.getResultCode() == RESULT_OK) {
                        // Figma: OB/Reportar -> OB/Restaurante Reseña (545:3958)
                        TabLayout tabs = findViewById(R.id.tabsDetalle);
                        TabLayout.Tab tabResenas = tabs.getTabAt(1);
                        if (tabResenas != null) {
                            tabResenas.select();
                        }
                        mostrarPasoResena();
                    } else {
                        mostrarPasoReportar();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> resenaLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (resultadoPideSaltar(result)) {
                        terminarOnboarding();
                        return;
                    }

                    if (result.getResultCode() == RESULT_OK) {
                        // Figma: OB/Reseña -> OB/Perfil
                        volverAInicioDesdeDetalle();
                    } else {
                        mostrarPasoResena();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> perfilLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (resultadoPideSaltar(result)) {
                        terminarOnboarding();
                        return;
                    }

                    if (result.getResultCode() == RESULT_OK) {
                        // Figma: segundo OB/Perfil -> OB/Favoritos
                        Intent intent = new Intent(OnboardingActivity.this,
                                OnboardingFavoritosActivity.class);
                        favoritosOnboardingLauncher.launch(intent);
                    } else {
                        mostrarPasoPerfil();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> favoritosOnboardingLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        terminarOnboarding();
                    } else {
                        mostrarPasoPerfil();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        popup = new OnboardingPopup(this);

        rvRestaurantes = findViewById(R.id.rvRestaurantes);
        btnComparar = findViewById(R.id.btnComparar);
        btnCompararFlotante = findViewById(R.id.btnCompararFlotante);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnCerrarDetalle = findViewById(R.id.btnCancelarComparar);
        detalleTarjeta = findViewById(R.id.detalleTarjeta);
        btnReportarDetalle = detalleTarjeta.findViewById(R.id.btnReportar);
        tvAnadirComentario = findViewById(R.id.tvAnadirComentario);

        prepararInteraccionesOnboarding();

        findViewById(android.R.id.content).post(new Runnable() {
            @Override
            public void run() {
                mostrarPasoMapa();
            }
        });
    }

    private void prepararInteraccionesOnboarding() {
        // Figma: OB/Restaurantes -> tocar restaurante -> OB/Restaurante Menu.
        // También detecta cuándo ya hay 2 restaurantes seleccionados.
        rvRestaurantes.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                if (!onboardingActivo || e.getAction() != MotionEvent.ACTION_UP) {
                    return false;
                }

                View item = rv.findChildViewUnder(e.getX(), e.getY());
                if (item == null) {
                    return false;
                }

                if (paso == PASO_RESTAURANTES) {
                    popup.hide();
                    // Se ejecuta después del onClick normal del item de InicioActivity.
                    rv.post(new Runnable() {
                        @Override
                        public void run() {
                            if (paso == PASO_RESTAURANTES) {
                                mostrarPasoDetalle();
                            }
                        }
                    });
                } else if (paso == PASO_SELECCIONAR) {
                    rv.post(new Runnable() {
                        @Override
                        public void run() {
                            if (paso != PASO_SELECCIONAR) {
                                return;
                            }
                            RecyclerView.Adapter<?> recyclerAdapter = rv.getAdapter();
                            if (recyclerAdapter instanceof RestauranteAdapter) {
                                RestauranteAdapter restauranteAdapter = (RestauranteAdapter) recyclerAdapter;
                                if (restauranteAdapter.getSeleccionados().size()
                                        == RestauranteAdapter.MAX_SELECCION) {
                                    mostrarPasoListoParaComparar();
                                }
                            }
                        }
                    });
                }

                return false;
            }
        });

        // Figma: popup Comparar -> tocar balanza -> siguiente OB/Restaurantes.
        btnComparar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (onboardingActivo && paso == PASO_COMPARAR
                        && event.getAction() == MotionEvent.ACTION_UP) {
                    popup.hide();
                    // Espera al onClick ya existente de InicioActivity, sin temporizador.
                    v.post(new Runnable() {
                        @Override
                        public void run() {
                            if (paso == PASO_COMPARAR) {
                                mostrarPasoSeleccionarDos();
                            }
                        }
                    });
                }
                return false;
            }
        });

        // Figma: OB/Seleccion -> botón Comparar -> OB/Visualizacion.
        btnCompararFlotante.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (onboardingActivo && paso == PASO_LISTO
                        && event.getAction() == MotionEvent.ACTION_UP) {
                    popup.hide();
                    v.post(new Runnable() {
                        @Override
                        public void run() {
                            if (paso == PASO_LISTO) {
                                mostrarPasoVisualizacion();
                            }
                        }
                    });
                }
                return false;
            }
        });

        // Figma: OB/Perfil -> icono de perfil -> OB/Alergenos.
        btnPerfil.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (onboardingActivo && paso == PASO_PERFIL) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        abrirPerfilOnboarding();
                    }
                    return true; // evita "Próximamente" de InicioActivity solo durante OB
                }
                return false;
            }
        });

        // Figma: OB/Restaurante Reportar -> triángulo -> OB/Reportar.
        btnReportarDetalle.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (onboardingActivo && paso == PASO_REPORTAR) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        abrirReportarOnboarding();
                    }
                    return true;
                }
                return false;
            }
        });

        // En el paso de reseña, permite abrir el formulario también desde "Añadir comentario".
        tvAnadirComentario.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (onboardingActivo && paso == PASO_RESENA) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        abrirResenaOnboarding();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    // On Boarding/Inicio (368:227)
    private void mostrarPasoMapa() {
        paso = PASO_MAPA;
        popup.show(
                getString(R.string.onboarding_mapa),
                405,
                261,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        popup.hide();

                        // Figma: Continuar -> OB/Restaurantes (483:2705).
                        // Se muestra la lista directamente; no depende de un delay.
                        View bottomSheet = findViewById(R.id.bottomSheet);
                        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                        behavior.setState(BottomSheetBehavior.STATE_HALF_EXPANDED);
                        mostrarPasoRestaurantes();
                    }
                },
                true,
                saltarListener());
    }

    // OB/Restaurantes (483:2705)
    private void mostrarPasoRestaurantes() {
        paso = PASO_RESTAURANTES;
        popup.show(
                getString(R.string.onboarding_restaurantes),
                168,
                241,
                null,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Figma: clic en el popup -> OB/Restaurante Menu (502:4137).
                        abrirPrimerRestauranteTutorial();
                    }
                },
                true,
                saltarListener());
    }

    private void abrirPrimerRestauranteTutorial() {
        popup.hide();
        rvRestaurantes.scrollToPosition(0);

        RecyclerView.ViewHolder holder = rvRestaurantes.findViewHolderForAdapterPosition(0);
        if (holder != null) {
            holder.itemView.performClick();
            mostrarPasoDetalle();
            return;
        }

        // Si RecyclerView aún no ha creado la primera tarjeta, se ejecuta en el
        // siguiente ciclo de UI; no se usa un tiempo artificial.
        rvRestaurantes.post(new Runnable() {
            @Override
            public void run() {
                RecyclerView.ViewHolder nuevoHolder =
                        rvRestaurantes.findViewHolderForAdapterPosition(0);
                if (nuevoHolder != null) {
                    nuevoHolder.itemView.performClick();
                    mostrarPasoDetalle();
                }
            }
        });
    }

    private void seleccionarDosRestaurantesTutorial() {
        popup.hide();
        rvRestaurantes.scrollToPosition(0);

        RecyclerView.Adapter<?> recyclerAdapter = rvRestaurantes.getAdapter();
        if (!(recyclerAdapter instanceof RestauranteAdapter)) {
            return;
        }

        RestauranteAdapter restauranteAdapter = (RestauranteAdapter) recyclerAdapter;

        for (int posicion = 0; posicion < 2; posicion++) {
            if (restauranteAdapter.getSeleccionados().size()
                    >= RestauranteAdapter.MAX_SELECCION) {
                break;
            }

            Restaurante restaurante = DatosPrueba.getRestaurantes().get(posicion);
            if (restauranteAdapter.getSeleccionados().contains(restaurante)) {
                continue;
            }

            RecyclerView.ViewHolder holder =
                    rvRestaurantes.findViewHolderForAdapterPosition(posicion);
            if (holder != null) {
                holder.itemView.performClick();
            }
        }

        if (restauranteAdapter.getSeleccionados().size()
                == RestauranteAdapter.MAX_SELECCION) {
            mostrarPasoListoParaComparar();
            return;
        }

        rvRestaurantes.post(new Runnable() {
            @Override
            public void run() {
                for (int posicion = 0; posicion < 2; posicion++) {
                    if (restauranteAdapter.getSeleccionados().size()
                            >= RestauranteAdapter.MAX_SELECCION) {
                        break;
                    }

                    RecyclerView.ViewHolder holder =
                            rvRestaurantes.findViewHolderForAdapterPosition(posicion);
                    if (holder != null && !restauranteAdapter.getSeleccionados().contains(
                            DatosPrueba.getRestaurantes().get(posicion))) {
                        holder.itemView.performClick();
                    }
                }

                if (restauranteAdapter.getSeleccionados().size()
                        == RestauranteAdapter.MAX_SELECCION) {
                    mostrarPasoListoParaComparar();
                }
            }
        });
    }

    // OB/Restaurante Menu (502:4137).
    // Si el usuario toca la pestaña Reseñas, la misma pantalla pasa visualmente a
    // OB/Restaurante Reseña (502:3939), tal como en Figma, manteniendo el popup.
    private void mostrarPasoDetalle() {
        paso = PASO_DETALLE;
        popup.show(
                getString(R.string.onboarding_detalle),
                168,
                261,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        popup.hide();

                        // Figma: Continuar -> OB/Restaurantes (502:4368).
                        // El click existente cierra el detalle de forma síncrona.
                        btnCerrarDetalle.performClick();
                        mostrarPasoComparar();
                    }
                },
                true,
                saltarListener());
    }

    // OB/Restaurantes (502:4368)
    private void mostrarPasoComparar() {
        paso = PASO_COMPARAR;
        popup.show(
                getString(R.string.onboarding_comparar),
                168,
                241,
                null,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Figma: clic en el popup -> OB/Restaurantes (502:4836).
                        popup.hide();
                        btnComparar.performClick();
                        mostrarPasoSeleccionarDos();
                    }
                },
                true,
                saltarListener());
    }

    // OB/Restaurantes (502:4836)
    private void mostrarPasoSeleccionarDos() {
        paso = PASO_SELECCIONAR;
        popup.show(
                getString(R.string.onboarding_seleccionar_dos),
                168,
                241,
                null,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Figma: clic en el popup -> OB/Seleccion (502:5443).
                        seleccionarDosRestaurantesTutorial();
                    }
                },
                true,
                saltarListener());
    }

    // OB/Seleccion (502:5443)
    private void mostrarPasoListoParaComparar() {
        paso = PASO_LISTO;
        popup.show(
                getString(R.string.onboarding_pulsar_comparar),
                100,
                261,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        popup.hide();

                        // En Figma tanto el botón Comparar como Continuar llevan a
                        // OB/Visualizacion (502:5781).
                        btnCompararFlotante.performClick();
                        mostrarPasoVisualizacion();
                    }
                },
                true,
                saltarListener());
    }

    // OB/Visualizacion (502:5781)
    private void mostrarPasoVisualizacion() {
        if (paso == PASO_VISUALIZACION) {
            return;
        }
        paso = PASO_VISUALIZACION;
        popup.show(
                getString(R.string.onboarding_visualizacion),
                100,
                261,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        popup.hide();

                        // Figma: Continuar -> OB/Restaurante Reportar (507:3792).
                        View comparacion1 = findViewById(R.id.comparacion1);
                        comparacion1.performClick();
                        mostrarPasoReportar();
                    }
                },
                true,
                saltarListener());
    }

    // OB/Restaurante Reportar (507:3792)
    private void mostrarPasoReportar() {
        paso = PASO_REPORTAR;
        popup.show(
                getString(R.string.onboarding_reportar),
                175,
                253,
                null,
                null,
                true,
                saltarListener());
    }

    // OB/Restaurante Reseña (545:3958)
    private void mostrarPasoResena() {
        paso = PASO_RESENA;
        popup.show(
                getString(R.string.onboarding_estrellas),
                168,
                261,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Figma: Continuar -> OB/Reseña (507:2231).
                        abrirResenaOnboarding();
                    }
                },
                true,
                saltarListener());
    }

    private void volverAInicioDesdeDetalle() {
        popup.hide();

        // Estamos en detalle abierto desde comparación.
        // 1) volver a comparación, 2) salir de comparación, 3) mostrar OB/Perfil.
        btnCerrarDetalle.performClick();
        btnComparar.performClick();
        mostrarPasoPerfil();
    }

    // OB/Perfil (507:2918)
    private void mostrarPasoPerfil() {
        paso = PASO_PERFIL;
        popup.show(
                getString(R.string.onboarding_perfil),
                178,
                259,
                getString(R.string.onboarding_continuar),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        abrirPerfilOnboarding();
                    }
                },
                true,
                saltarListener());
    }

    private void abrirReportarOnboarding() {
        popup.hide();
        Intent intent = new Intent(this, ReportarOnboardingActivity.class);
        intent.putExtra(EXTRA_RESTAURANTE, obtenerNombreRestauranteDetalle());
        reportarLauncher.launch(intent);
    }

    private void abrirResenaOnboarding() {
        popup.hide();
        Intent intent = new Intent(this, ResenaOnboardingActivity.class);
        intent.putExtra(EXTRA_RESTAURANTE, obtenerNombreRestauranteDetalle());
        resenaLauncher.launch(intent);
    }

    private void abrirPerfilOnboarding() {
        popup.hide();
        Intent intent = new Intent(this, PerfilOnboardingActivity.class);
        perfilLauncher.launch(intent);
    }

    private String obtenerNombreRestauranteDetalle() {
        TextView tvNombre = detalleTarjeta.findViewById(R.id.tvNombre);
        String nombre = tvNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            return getString(R.string.onboarding_restaurante_default);
        }
        return nombre;
    }

    private View.OnClickListener saltarListener() {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                terminarOnboarding();
            }
        };
    }

    private boolean resultadoPideSaltar(ActivityResult result) {
        return result.getData() != null
                && result.getData().getBooleanExtra(EXTRA_SKIP_ALL, false);
    }

    public static void irAInicio(android.app.Activity activity) {
        Intent intent = new Intent(activity, InicioActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    private void terminarOnboarding() {
        paso = PASO_TERMINADO;
        onboardingActivo = false;

        if (popup != null) {
            popup.hide();
        }

        // Figma: Saltar o Terminar -> InicioPlegado.
        irAInicio(this);
    }
}
