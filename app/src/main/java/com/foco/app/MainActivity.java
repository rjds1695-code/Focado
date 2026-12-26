package com.foco.app;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
public class MainActivity extends Activity {
  SharedPreferences p;
  LinearLayout box;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    p = getSharedPreferences("foco", MODE_PRIVATE);
    if (p.getString("email", "").isEmpty()) {
      setContentView(TelaLogin.criar(this, p, this::abrirPrincipal));
    } else {
      abrirPrincipal();
    }
  }
  void abrirPrincipal() {
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(getColor(R.color.fundo_preto));
    LinearLayout topo = new LinearLayout(this);
    topo.setOrientation(LinearLayout.HORIZONTAL);
    int pad = Estilo.dp(this, 12);
    topo.setPadding(pad, pad, pad, Estilo.dp(this, 8));
    Button b1 = Estilo.botaoLado(this, "Início", R.color.azul_destaque, 0, 4);
    Button b2 = Estilo.botaoLado(this, "Perfil", R.color.botao_lateral, 4, 4);
    Button b3 = Estilo.botaoLado(this, "Créditos", R.color.botao_lateral, 4, 0);
    topo.addView(b1); topo.addView(b2); topo.addView(b3);
    root.addView(topo);
    ScrollView sc = new ScrollView(this);
    sc.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f));
    box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(Estilo.dp(this, 16), Estilo.dp(this, 8), Estilo.dp(this, 16), Estilo.dp(this, 24));
    sc.addView(box);
    root.addView(sc);
    View.OnClickListener nav = v -> {
      b1.setBackground(Estilo.caixa(this, v == b1 ? R.color.azul_destaque : R.color.botao_lateral));
      b2.setBackground(Estilo.caixa(this, v == b2 ? R.color.azul_destaque : R.color.botao_lateral));
      b3.setBackground(Estilo.caixa(this, v == b3 ? R.color.azul_destaque : R.color.botao_lateral));
      if (v == b1) inicio();
      else if (v == b2) TelaPerfilCreditos.perfil(this, box, p);
      else TelaPerfilCreditos.creditos(this, box);
    };
    b1.setOnClickListener(nav); b2.setOnClickListener(nav); b3.setOnClickListener(nav);
    setContentView(root);
    inicio();
  }
  void inicio() {
    box.removeAllViews();
    long fim = p.getLong("fim", 0L), agora = System.currentTimeMillis();
    if (agora < fim) {
      LinearLayout c = Estilo.cartao(this);
      long seg = Math.max(1L, (fim - agora + 999L) / 1000L);
      c.addView(Estilo.texto(this, "Foco ativo", 20f, R.color.texto_branco, true));
      c.addView(Estilo.texto(this, "Restam cerca de " + seg + " s", 15f, R.color.texto_suave, false));
      box.addView(c);
      return;
    }
    LinearLayout c = Estilo.cartao(this);
    c.addView(Estilo.texto(this, "Modo Foco", 22f, R.color.texto_branco, true));
    c.addView(Estilo.texto(this, "Ative a acessibilidade ou toque em Esforçar Foco.", 14f, R.color.texto_suave, false));
    LinearLayout rw = Estilo.linha(this);
    Button acess = Estilo.botaoLado(this, "Acessibilidade", R.color.botao_lateral, 0, 6);
    Button esf = Estilo.botaoLado(this, "Esforçar Foco", R.color.azul_destaque, 6, 0);
    rw.addView(acess); rw.addView(esf);
    c.addView(rw);
    acess.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    esf.setOnClickListener(v -> TelaTempo.montar(this, box, p, this::inicio));
    box.addView(c);
  }
}
