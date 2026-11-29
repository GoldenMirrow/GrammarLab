package com.Grammar.Lab;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class FuenteAplicador {

    // Carga la fuente desde assets
    public static Typeface obtenerFuente(Context contexto) {
        // 🔤 Reemplaza "MiFuente.ttf" con el nombre de tu fuente
        return Typeface.createFromAsset(contexto.getAssets(), "fonts/font.otf");
    }

    // Aplica la fuente a todas las vistas de texto dentro del layout
    public static void aplicarATodo(View vista, Typeface fuente) {
        if (vista instanceof TextView) {
            ((TextView) vista).setTypeface(fuente);
        } else if (vista instanceof ViewGroup) {
            ViewGroup grupo = (ViewGroup) vista;
            for (int i = 0; i < grupo.getChildCount(); i++) {
                aplicarATodo(grupo.getChildAt(i), fuente);
            }
        }
    }
}
