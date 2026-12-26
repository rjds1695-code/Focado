package com.foco.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("foco", MODE_PRIVATE);
        long fim = prefs.getLong("fim", 0L);
        boolean ativo = System.currentTimeMillis() < fim;

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView titulo = new TextView(this);
        titulo.setTextSize(20f);
        if (ativo) {
            long faltaMin = Math.max(1L, (fim - System.currentTimeMillis() + 59999L) / 60000L);
            titulo.setText("Bloqueio ativo (faltam cerca de " + faltaMin + " min)");
            root.addView(titulo);
            setContentView(scroll);
            return;
        }

        titulo.setText("Foco sem ADB");
        root.addView(titulo);

        Button btnAcess = new Button(this);
        btnAcess.setText("1. Ativar Acessibilidade do Foco");
        btnAcess.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(btnAcess);

        EditText inputMin = new EditText(this);
        inputMin.setHint("Minutos de bloqueio (teste com 1 ou 2)");
        inputMin.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputMin.setText("2");
        root.addView(inputMin);

        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo info : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(info.packageName) != null
                    && !info.packageName.equals(getPackageName())) {
                apps.add(info);
            }
        }
        Collections.sort(apps, (a, b) ->
                pm.getApplicationLabel(a).toString()
                        .compareToIgnoreCase(pm.getApplicationLabel(b).toString()));

        Set<String> salvos = new HashSet<>(prefs.getStringSet("bloqueados", new HashSet<>()));
        List<CheckBox> caixas = new ArrayList<>();
        List<String> pacotes = new ArrayList<>();

        Button btnIniciar = new Button(this);
        btnIniciar.setText("2. Iniciar bloqueio");
        root.addView(btnIniciar);

        for (ApplicationInfo app : apps) {
            CheckBox cb = new CheckBox(this);
            cb.setText(pm.getApplicationLabel(app));
            cb.setChecked(salvos.contains(app.packageName));
            root.addView(cb);
            caixas.add(cb);
            pacotes.add(app.packageName);
        }

        btnIniciar.setOnClickListener(v -> {
            int minutos = 2;
            try {
                minutos = Math.max(1, Integer.parseInt(inputMin.getText().toString().trim()));
            } catch (NumberFormatException ignored) {}

            Set<String> escolhidos = new HashSet<>();
            for (int i = 0; i < caixas.size(); i++) {
                if (caixas.get(i).isChecked()) {
                    escolhidos.add(pacotes.get(i));
                }
            }
            if (escolhidos.isEmpty()) {
                Toast.makeText(this, "Marque pelo menos 1 app", Toast.LENGTH_SHORT).show();
                return;
            }

            long novoFim = System.currentTimeMillis() + minutos * 60_000L;
            prefs.edit()
                    .putStringSet("bloqueados", escolhidos)
                    .putLong("fim", novoFim)
                    .apply();
            Toast.makeText(this, "Bloqueio iniciado por " + minutos + " min", Toast.LENGTH_SHORT).show();
            recreate();
        });

        setContentView(scroll);
    }
}
