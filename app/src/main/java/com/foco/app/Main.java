package com.foco.app;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    TextView status; EditText minutos;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 120, 48, 48);
        status = new TextView(this); status.setTextSize(18); l.addView(status);
        botao(l, "Apps para bloquear", () -> escolher("bloquear"));
        botao(l, "Apps para não desinstalar", () -> escolher("proteger"));
        minutos = new EditText(this);
        minutos.setHint("Minutos (1 a 1440)");
        minutos.setInputType(InputType.TYPE_CLASS_NUMBER);
        l.addView(minutos);
        botao(l, "Iniciar foco", this::iniciar);
        botao(l, "Remover controle do Foco", this::remover);
        setContentView(l);
    }
    @Override protected void onResume() { super.onResume(); Foco.verificar(this); atualizar(); }

    void botao(LinearLayout l, String texto, Runnable r) {
        Button x = new Button(this); x.setText(texto);
        x.setOnClickListener(v -> r.run()); l.addView(x);
    }
    void aviso(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
    void atualizar() {
        if (!Foco.dono(this)) status.setText("Falta ativar pelo ADB (veja o LEIA-ME).");
        else if (Foco.ativo(this)) status.setText("Foco ativo até " +
            java.text.DateFormat.getDateTimeInstance().format(new Date(Foco.prefs(this).getLong("fim", 0))));
        else status.setText("Pronto.");
    }
    void escolher(String chave) {
        if (Foco.ativo(this)) { aviso("Espere o foco terminar."); return; }
        PackageManager pm = getPackageManager();
        TreeMap<String, String> apps = new TreeMap<>();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(i, 0)) {
            String p = r.activityInfo.packageName;
            if (!p.equals(getPackageName()) && !p.equals("com.android.settings"))
                apps.put(r.loadLabel(pm) + "\n" + p, p);
        }
        String[] nomes = apps.keySet().toArray(new String[0]);
        Set<String> sel = Foco.lista(this, chave);
        boolean[] marcados = new boolean[nomes.length];
        for (int n = 0; n < nomes.length; n++) marcados[n] = sel.contains(apps.get(nomes[n]));
        new AlertDialog.Builder(this)
            .setMultiChoiceItems(nomes, marcados, (d, n, m) -> {
                if (m) sel.add(apps.get(nomes[n])); else sel.remove(apps.get(nomes[n]));
            })
            .setPositiveButton("Salvar", (d, w) -> Foco.prefs(this).edit().putStringSet(chave, sel).apply())
            .setNegativeButton("Cancelar", null).show();
    }
    void iniciar() {
        if (!Foco.dono(this)) { aviso("Ative pelo ADB primeiro."); return; }
        if (Foco.ativo(this)) { aviso("Já está ativo."); return; }
        int m;
        try { m = Integer.parseInt(minutos.getText().toString()); } catch (Exception e) { m = 0; }
        if (m < 1 || m > 1440) { aviso("Digite de 1 a 1440."); return; }
        final int min = m;
        new AlertDialog.Builder(this)
            .setMessage("Bloquear por " + min + " minutos? Não dá para cancelar.")
            .setPositiveButton("Iniciar", (d, w) -> { Foco.iniciar(this, min); atualizar(); })
            .setNegativeButton("Voltar", null).show();
    }
    void remover() {
        if (Foco.ativo(this)) { aviso("Espere o foco terminar."); return; }
        if (Foco.dono(this)) Foco.dpm(this).clearDeviceOwnerApp(getPackageName());
        atualizar();
    }
}
