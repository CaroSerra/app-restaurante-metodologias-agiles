package com.example.apptosmetodologias;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

/**
 * Popup reutilizable para los frames de onboarding de Figma.
 * No oscurece ni bloquea toda la pantalla: solo la tarjeta intercepta sus toques,
 * así el usuario puede interactuar con los controles que el tutorial señala.
 */
public class OnboardingPopup {

    private final Activity activity;
    private MaterialCardView card;

    public OnboardingPopup(Activity activity) {
        this.activity = activity;
    }

    public void show(String texto,
                     int topMarginDp,
                     int widthDp,
                     String textoBoton,
                     View.OnClickListener continuarListener,
                     boolean mostrarSaltar,
                     View.OnClickListener saltarListener) {
        hide();

        FrameLayout root = activity.findViewById(android.R.id.content);

        card = new MaterialCardView(activity);
        card.setCardBackgroundColor(activity.getColor(R.color.verde_450));
        card.setRadius(dp(12));
        card.setCardElevation(dp(7));
        card.setClickable(true);
        card.setFocusable(true);

        // En varios frames de Figma (por ejemplo OB/Restaurantes) no hay botón
        // "Continuar": se hace clic directamente en el popup para avanzar.
        if (textoBoton == null && continuarListener != null) {
            card.setOnClickListener(continuarListener);
        }

        LinearLayout contenido = new LinearLayout(activity);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setGravity(Gravity.CENTER_HORIZONTAL);
        contenido.setPadding(dp(16), dp(14), dp(16), dp(12));

        TextView body = new TextView(activity);
        body.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        body.setGravity(Gravity.CENTER);
        body.setText(texto);
        body.setTextColor(activity.getColor(R.color.neutral_650));
        body.setTextSize(15);
        body.setLineSpacing(0, 1.15f);
        contenido.addView(body);

        if (textoBoton != null) {
            MaterialButton btnContinuar = new MaterialButton(activity);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(50));
            btnParams.topMargin = dp(12);
            btnContinuar.setLayoutParams(btnParams);
            btnContinuar.setMinWidth(dp(100));
            btnContinuar.setPadding(dp(14), 0, dp(14), 0);
            btnContinuar.setText(textoBoton);
            btnContinuar.setTextSize(14);
            btnContinuar.setTextColor(Color.WHITE);
            btnContinuar.setAllCaps(false);
            btnContinuar.setCornerRadius(dp(12));
            btnContinuar.setBackgroundTintList(ColorStateList.valueOf(
                    activity.getColor(R.color.verde_950)));
            btnContinuar.setOnClickListener(continuarListener);
            contenido.addView(btnContinuar);
        }

        if (mostrarSaltar) {
            TextView tvSaltar = new TextView(activity);
            LinearLayout.LayoutParams saltarParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            saltarParams.topMargin = dp(textoBoton == null ? 12 : 4);
            tvSaltar.setLayoutParams(saltarParams);
            tvSaltar.setGravity(Gravity.CENTER);
            tvSaltar.setPadding(dp(12), dp(6), dp(12), dp(6));
            tvSaltar.setText(R.string.onboarding_saltar);
            tvSaltar.setTextColor(activity.getColor(R.color.neutral_550));
            tvSaltar.setTextSize(14);
            tvSaltar.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
            tvSaltar.setClickable(true);
            tvSaltar.setFocusable(true);
            tvSaltar.setOnClickListener(saltarListener);
            contenido.addView(tvSaltar);
        }

        card.addView(contenido);

        FrameLayout.LayoutParams cardParams = new FrameLayout.LayoutParams(
                dp(widthDp),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        cardParams.topMargin = dp(topMarginDp);
        root.addView(card, cardParams);
        card.bringToFront();
    }

    public void hide() {
        if (card != null && card.getParent() instanceof ViewGroup) {
            ((ViewGroup) card.getParent()).removeView(card);
        }
        card = null;
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
