package com.foco.app;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
public class TelaLogin {
  public static View criar(Context c, SharedPreferences p, Runnable aoEntrar) {
    ScrollView sc = new ScrollView(c);
    sc.setBackgroundColor(c.getColor(R.color.fundo_preto));
    LinearLayout root = new LinearLayout(c);
    root.setOrientation(LinearLayout.VERTICAL);
    int pad = Estilo.dp(c, 20);
    root.setPadding(pad, Estilo.dp(c, 48), pad, pad);
    sc.addView(root);
    root.addView(Estilo.texto(c, "FOCO", 28f, R.color.texto_branco, true));
    root.addView(Estilo.texto(c, "Entre com seu nome e e-mail", 14f, R.color.texto_suave, false));
    LinearLayout card = Estilo.cartao(c);
    EditText nome = Estilo.campo(c, "Seu nome", InputType.TYPE_CLASS_TEXT);
    EditText email = Estilo.campo(c, "Seu e-mail", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
    card.addView(nome);
    card.addView(email);
    LinearLayout rw = Estilo.linha(c);
    Button limpar = Estilo.botaoLado(c, "Limpar", R.color.botao_lateral, 0, 6);
    Button entrar = Estilo.botaoLado(c, "Entrar", R.color.azul_destaque, 6, 0);
    rw.addView(limpar);
    rw.addView(entrar);
    card.addView(rw);
    limpar.setOnClickListener(v -> { nome.setText(""); email.setText(""); });
    entrar.setOnClickListener(v -> {
      String n = nome.getText().toString().trim();
      String m = email.getText().toString().trim();
      if (n.isEmpty() || !m.contains("@")) {
        Toast.makeText(c, "Preencha nome e e-mail válido", Toast.LENGTH_SHORT).show();
        return;
      }
      p.edit().putString("nome", n).putString("email", m).apply();
      aoEntrar.run();
    });
    root.addView(card);
    return sc;
  }
}
