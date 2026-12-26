package com.foco.app;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.widget.LinearLayout;
public class TelaPerfilCreditos {
  public static void perfil(Context c, LinearLayout box, SharedPreferences p) {
    box.removeAllViews();
    LinearLayout card = Estilo.cartao(c);
    card.addView(Estilo.texto(c, "Perfil", 20f, R.color.texto_branco, true));
    card.addView(Estilo.texto(c, "Nome: " + p.getString("nome", "-"), 16f, R.color.texto_branco, false));
    card.addView(Estilo.texto(c, "E-mail: " + p.getString("email", "-"), 16f, R.color.texto_suave, false));
    box.addView(card);
  }
  public static void creditos(Context c, LinearLayout box) {
    box.removeAllViews();
    LinearLayout card = Estilo.cartao(c);
    card.setGravity(Gravity.CENTER_HORIZONTAL);
    card.addView(Estilo.texto(c, "Créditos", 20f, R.color.texto_branco, true));
    card.addView(Estilo.texto(c, "Juan Guilherme", 22f, R.color.texto_branco, true));
    box.addView(card);
  }
}
