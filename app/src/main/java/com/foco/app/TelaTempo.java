package com.foco.app;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class TelaTempo {
  public static void montar(Context c, LinearLayout box, SharedPreferences p, Runnable voltarInicio) {
    box.removeAllViews();
    final String[] unid = {"minutos"};
    LinearLayout card = Estilo.cartao(c);
    card.addView(Estilo.texto(c, "Esforçar Foco", 20f, R.color.texto_branco, true));
    LinearLayout ru = Estilo.linha(c);
    Button bs = Estilo.botaoLado(c, "Segundos", R.color.botao_lateral, 0, 4);
    Button bm = Estilo.botaoLado(c, "Minutos", R.color.azul_destaque, 4, 4);
    Button bh = Estilo.botaoLado(c, "Horas", R.color.botao_lateral, 4, 0);
    ru.addView(bs); ru.addView(bm); ru.addView(bh);
    card.addView(ru);
    View.OnClickListener trocar = v -> {
      unid[0] = v == bs ? "segundos" : (v == bm ? "minutos" : "horas");
      bs.setBackground(Estilo.caixa(c, "segundos".equals(unid[0]) ? R.color.azul_destaque : R.color.botao_lateral));
      bm.setBackground(Estilo.caixa(c, "minutos".equals(unid[0]) ? R.color.azul_destaque : R.color.botao_lateral));
      bh.setBackground(Estilo.caixa(c, "horas".equals(unid[0]) ? R.color.azul_destaque : R.color.botao_lateral));
    };
    bs.setOnClickListener(trocar); bm.setOnClickListener(trocar); bh.setOnClickListener(trocar);
    EditText num = Estilo.campo(c, "Digite o número", InputType.TYPE_CLASS_NUMBER);
    num.setText("30");
    card.addView(num);
    LinearLayout ra = Estilo.linha(c);
    Button voltar = Estilo.botaoLado(c, "Voltar", R.color.botao_lateral, 0, 6);
    Button comecar = Estilo.botaoLado(c, "Começar", R.color.azul_destaque, 6, 0);
    ra.addView(voltar); ra.addView(comecar);
    card.addView(ra);
    box.addView(card);
    LinearLayout ca = Estilo.cartao(c);
    ca.addView(Estilo.texto(c, "Apps para bloquear", 16f, R.color.texto_branco, true));
    PackageManager pm = c.getPackageManager();
    List<ApplicationInfo> apps = new ArrayList<>();
    for (ApplicationInfo i : pm.getInstalledApplications(0))
      if (pm.getLaunchIntentForPackage(i.packageName) != null && !i.packageName.equals(c.getPackageName())) apps.add(i);
    Collections.sort(apps, (x, y) -> pm.getApplicationLabel(x).toString().compareToIgnoreCase(pm.getApplicationLabel(y).toString()));
    Set<String> salvos = new HashSet<>(p.getStringSet("bloqueados", new HashSet<>()));
    List<CheckBox> cbs = new ArrayList<>();
    List<String> pkgs = new ArrayList<>();
    for (ApplicationInfo a : apps) {
      CheckBox cb = new CheckBox(c);
      cb.setText(pm.getApplicationLabel(a));
      cb.setTextColor(c.getColor(R.color.texto_branco));
      cb.setChecked(salvos.contains(a.packageName));
      ca.addView(cb); cbs.add(cb); pkgs.add(a.packageName);
    }
    box.addView(ca);
    voltar.setOnClickListener(v -> voltarInicio.run());
    comecar.setOnClickListener(v -> {
      long q = 0L;
      try { q = Long.parseLong(num.getText().toString().trim()); } catch (Exception ignored) {}
      Set<String> esc = new HashSet<>();
      for (int i = 0; i < cbs.size(); i++) if (cbs.get(i).isChecked()) esc.add(pkgs.get(i));
      if (q <= 0L || esc.isEmpty()) {
        Toast.makeText(c, "Digite o número e marque 1 app", Toast.LENGTH_SHORT).show();
        return;
      }
      long mult = "segundos".equals(unid[0]) ? 1000L : ("horas".equals(unid[0]) ? 3600000L : 60000L);
      p.edit().putStringSet("bloqueados", esc).putLong("fim", System.currentTimeMillis() + q * mult).apply();
      voltarInicio.run();
    });
  }
}
