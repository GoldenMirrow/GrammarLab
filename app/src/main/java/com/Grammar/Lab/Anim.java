package com.Grammar.Lab;



import android.view.View;
import android.view.animation.TranslateAnimation;
import android.graphics.Color;

public class Anim {

    // Activa el botón: desliza y aplica fondo visual
    public static void activarBoton(View boton) {
        TranslateAnimation anim = new TranslateAnimation(0, 0, 0, -10);
        anim.setDuration(200);
        anim.setFillAfter(true);
        boton.startAnimation(anim);

        boton.setBackgroundResource(R.drawable.contenedor); // fondo visual activo
    }

    // Desactiva el botón: restaura posición y fondo transparente
    public static void desactivarBoton(View boton) {
        boton.clearAnimation();
        boton.setBackgroundColor(Color.TRANSPARENT); // fondo transparente
    }
}
