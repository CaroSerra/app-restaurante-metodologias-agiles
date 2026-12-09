package com.example.apptosmetodologias;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Popup "Antes de terminar, ¡vamos a enseñarte cómo funciona!".
 * Continuar -> OnboardingActivity.   Saltar -> InicioActivity (sin poder volver al registro).
 */
public class PopupHelper {

    public static void mostrarComoFunciona(Activity a, String email) {
        if (a.isFinishing()) return;
        View v = LayoutInflater.from(a).inflate(R.layout.dialog_como_funciona, null);

        AlertDialog d = new MaterialAlertDialogBuilder(a)
                .setView(v)
                .setCancelable(false)
                .create();
        if (d.getWindow() != null)
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        v.findViewById(R.id.btnPopupContinuar).setOnClickListener(x -> {
            d.dismiss();
            a.startActivity(new Intent(a, OnboardingActivity.class).putExtra("email", email));
        });
        v.findViewById(R.id.btnPopupSaltar).setOnClickListener(x -> {
            d.dismiss();
            a.startActivity(new Intent(a, InicioActivity.class)
                    .putExtra("email", email)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
        d.show();
    }
}