package com.foco.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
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
    private static final int COR_FUNDO = Color.parseColor("#0B0B0E");
    private static final int COR_CARTAO = Color.parseColor("#16161D");
    private static final int COR_BORDA = Color.parseColor("#2A2A35");
    private static final int COR_DESTAQUE = Color.parseColor("#2563EB");
    private static final int COR_SECUNDARIO = Color.parseColor("#24242F");
    private static final int COR_TEXTO = Color.parseColor("#F5F5F7");
    private static final int COR_SUAVE = Color.parseColor("#9CA3AF");

    private SharedPreferences prefs;
    private LinearLayout conteudo;
    private String unidadeSelecionada = "minutos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("foco", MODE_PRIVATE);
        getWindow().setStatusBarColor(COR_FUNDO);
        getWindow().setNavigationBarColor(COR_FUNDO);

        String emailSalvo = prefs.getString("email", "");
        if (emailSalvo.isEmpty()) {
            mostrarLogin();
        } else {
            mostrarAppPrincipal("inicio");
        }
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable fundoArredondado(int cor, int raioDp, int corBorda) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(cor);
        gd.setCornerRadius(dp(raioDp));
        if (corBorda != 0) {
            gd.setStroke(dp(1), corBorda);
        }
        return gd;
    }

    private TextView criarTexto(String texto, float tamanho, int cor, boolean negrito) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextSize(tamanho);
        tv.setTextColor(cor);
        if (negrito) {
            tv.setTypeface(null, Typeface.BOLD);
        }
        return tv;
    }

    private EditText criarCampo(String dica, int inputType) {
        EditText et = new EditText(this);
        et.setHint(dica);
        et.setHintTextColor(COR_SUAVE);
        et.setTextColor(COR_TEXTO);
        et.setTextSize(15f);
        et.setInputType(inputType);
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        et.setBackground(fundoArredondado(COR_FUNDO, 12, COR_BORDA));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        et.setLayoutParams(lp);
        return et;
    }

    private Button criarBotao(String texto, int corFundo, int margemEsquerdaDp, int margemDireitaDp) {
        Button btn = new Button(this);
        btn.setText(texto);
        btn.setAllCaps(false);
        btn.setTextColor(COR_TEXTO);
        btn.setTextSize(14f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setBackground(fundoArredondado(corFundo, 12, COR_BORDA));
        btn.setPadding(dp(10), dp(12), dp(10), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(margemEsquerdaDp);
        lp.rightMargin = dp(margemDireitaDp);
        btn.setLayoutParams(lp);
        return btn;
    }

    private LinearLayout criarCartao() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(fundoArredondado(COR_CARTAO, 16, COR_BORDA));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        card.setLayoutParams(lp);
        return card;
    }

    private LinearLayout criarLinhaBotoes() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        row.setLayoutParams(lp);
        return row;
    }

    private void mostrarLogin() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(COR_FUNDO);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(24));
        scroll.addView(root);

        root.addView(criarTexto("FOCO", 28f, COR_TEXTO, true));
        TextView sub = criarTexto("Entre com seu nome e e-mail para começar", 14f, COR_SUAVE, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(4);
        sub.setLayoutParams(subLp);
        root.addView(sub);

        LinearLayout card = criarCartao();
        EditText campoNome = criarCampo("Seu nome", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        campoNome.setText(prefs.getString("nome", ""));
        EditText campoEmail = criarCampo("Seu e-mail", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        card.addView(campoNome);
        card.addView(campoEmail);

        LinearLayout row = criarLinhaBotoes();
        Button btnLimpar = criarBotao("Limpar", COR_SECUNDARIO, 0, 6);
        Button btnEntrar = criarBotao("Entrar", COR_DESTAQUE, 6, 0);
        row.addView(btnLimpar);
        row.addView(btnEntrar);
        card.addView(row);

        btnLimpar.setOnClickListener(v -> {
            campoNome.setText("");
            campoEmail.setText("");
        });

        btnEntrar.setOnClickListener(v -> {
            String nome = campoNome.getText().toString().trim();
            String email = campoEmail.getText().toString().trim();
            if (nome.isEmpty() || !email.contains("@") || !email.contains(".")) {
                Toast.makeText(this, "Digite seu nome e um e-mail válido", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("nome", nome).putString("email", email).apply();
            mostrarAppPrincipal("inicio");
        });

        root.addView(card);
        setContentView(scroll);
    }

    private void mostrarAppPrincipal(String abaInicial) {
        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setBackgroundColor(COR_FUNDO);

        LinearLayout topo = new LinearLayout(this);
        topo.setOrientation(LinearLayout.HORIZONTAL);
        topo.setPadding(dp(12), dp(12), dp(12), dp(8));

        Button btnAbaInicio = criarBotao("Início", COR_DESTAQUE, 0, 4);
        Button btnAbaPerfil = criarBotao("Perfil", COR_SECUNDARIO, 4, 4);
        Button btnAbaCreditos = criarBotao("Créditos", COR_SECUNDARIO, 4, 0);
        topo.addView(btnAbaInicio);
        topo.addView(btnAbaPerfil);
        topo.addView(btnAbaCreditos);
        tela.addView(topo);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(scrollLp);

        conteudo = new LinearLayout(this);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        conteudo.setPadding(dp(16), dp(8), dp(16), dp(24));
        scroll.addView(conteudo);
        tela.addView(scroll);

        View.OnClickListener atualizarAbas = v -> {
            btnAbaInicio.setBackground(fundoArredondado(
                    v == btnAbaInicio ? COR_DESTAQUE : COR_SECUNDARIO, 12, COR_BORDA));
Use o código com cuidado.
btnAbaPerfil.setBackground(fundoArredondado(
v == btnAbaPerfil ? COR_DESTAQUE : COR_SECUNDARIO, 12, COR_BORDA));
btnAbaCreditos.setBackground(fundoArredondado(
v == btnAbaCreditos ? COR_DESTAQUE : COR_SECUNDARIO, 12, COR_BORDA));
if (v == btnAbaInicio) {
renderizarInicio();
} else if (v == btnAbaPerfil) {
renderizarPerfil();
} else {
renderizarCreditos();
}
};
btnAbaInicio.setOnClickListener(atualizarAbas);
btnAbaPerfil.setOnClickListener(atualizarAbas);
btnAbaCreditos.setOnClickListener(atualizarAbas);
setContentView(tela);
if ("perfil".equals(abaInicial)) {
btnAbaPerfil.performClick();
} else if ("creditos".equals(abaInicial)) {
btnAbaCreditos.performClick();
} else {
btnAbaInicio.performClick();
}
}
private void renderizarInicio() {
conteudo.removeAllViews();
long fim = prefs.getLong("fim", 0L);
long agora = System.currentTimeMillis();
if (agora < fim) {
LinearLayout cardAtivo = criarCartao();
long restaSeg = Math.max(1L, (fim - agora + 999L) / 1000L);
cardAtivo.addView(criarTexto("Foco ativo", 20f, COR_TEXTO, true));
TextView info = criarTexto("Tempo restante aproximado: " + formatarRestante(restaSeg), 15f, COR_SUAVE, false);
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT,
LinearLayout.LayoutParams.WRAP_CONTENT);
lp.topMargin = dp(8);
info.setLayoutParams(lp);
cardAtivo.addView(info);
conteudo.addView(cardAtivo);
return;
}
LinearLayout card = criarCartao();
card.addView(criarTexto("Modo Foco", 22f, COR_TEXTO, true));
TextView desc = criarTexto(
"Ative a acessibilidade e toque em Esforçar Foco para escolher segundos, minutos ou horas.",
14f, COR_SUAVE, false);
LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT,
LinearLayout.LayoutParams.WRAP_CONTENT);
descLp.topMargin = dp(6);
desc.setLayoutParams(descLp);
card.addView(desc);
LinearLayout row = criarLinhaBotoes();
Button btnAcess = criarBotao("Acessibilidade", COR_SECUNDARIO, 0, 6);
Button btnEsforcar = criarBotao("Esforçar Foco", COR_DESTAQUE, 6, 0);
row.addView(btnAcess);
row.addView(btnEsforcar);
card.addView(row);
btnAcess.setOnClickListener(v ->
startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
btnEsforcar.setOnClickListener(v -> renderizarConfigurarFoco());
conteudo.addView(card);
}
private void renderizarConfigurarFoco() {
conteudo.removeAllViews();
LinearLayout cardTempo = criarCartao();
cardTempo.addView(criarTexto("Escolher tempo", 20f, COR_TEXTO, true));
LinearLayout rowUnidades = criarLinhaBotoes();
Button btnSeg = criarBotao("Segundos", COR_SECUNDARIO, 0, 4);
Button btnMin = criarBotao("Minutos", COR_DESTAQUE, 4, 4);
Button btnHora = criarBotao("Horas", COR_SECUNDARIO, 4, 0);
rowUnidades.addView(btnSeg);
rowUnidades.addView(btnMin);
rowUnidades.addView(btnHora);
cardTempo.addView(rowUnidades);
unidadeSelecionada = "minutos";
View.OnClickListener trocarUnidade = v -> {
if (v == btnSeg) unidadeSelecionada = "segundos";
else if (v == btnMin) unidadeSelecionada = "minutos";
else unidadeSelecionada = "horas";
btnSeg.setBackground(fundoArredondado(
"segundos".equals(unidadeSelecionada) ? COR_DESTAQUE : COR_SECUNDARIO, 12, COR_BORDA));
btnMin.setBackground(fundoArredondado(
"minutos".equals(unidadeSelecionada) ? COR_DESTAQUE : COR_SECUNDARIO, 12, COR_BORDA));
btnHora.setBackground(fundoArredondado(
"horas".equals(unidadeSelecionada) ? COR_DESTAQUE : COR_SECUNDARIO, 12, COR_BORDA));
};
btnSeg.setOnClickListener(trocarUnidade);
btnMin.setOnClickListener(trocarUnidade);
btnHora.setOnClickListener(trocarUnidade);
EditText inputNumero = criarCampo("Digite o número (ex: 30)", InputType.TYPE_CLASS_NUMBER);
inputNumero.setText("2");
cardTempo.addView(inputNumero);
LinearLayout rowAcoes = criarLinhaBotoes();
Button btnVoltar = criarBotao("Voltar", COR_SECUNDARIO, 0, 6);
Button btnComecar = criarBotao("Começar", COR_DESTAQUE, 6, 0);
rowAcoes.addView(btnVoltar);
rowAcoes.addView(btnComecar);
cardTempo.addView(rowAcoes);
conteudo.addView(cardTempo);
LinearLayout cardApps = criarCartao();
cardApps.addView(criarTexto("Apps para bloquear", 16f, COR_TEXTO, true));
PackageManager pm = getPackageManager();
List apps = new ArrayList<>();
for (ApplicationInfo info : pm.getInstalledApplications(0)) {
if (pm.getLaunchIntentForPackage(info.packageName) != null
&& !info.packageName.equals(getPackageName())) {
apps.add(info);
}
}
Collections.sort(apps, (a, b) ->
pm.getApplicationLabel(a).toString()
.compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
Set salvos = new HashSet<>(prefs.getStringSet("bloqueados", new HashSet<>()));
List caixas = new ArrayList<>();
List pacotes = new ArrayList<>();
for (ApplicationInfo app : apps) {
CheckBox cb = new CheckBox(this);
cb.setText(pm.getApplicationLabel(app));
cb.setTextColor(COR_TEXTO);
cb.setChecked(salvos.contains(app.packageName));
cb.setPadding(dp(4), dp(8), dp(4), dp(8));
cardApps.addView(cb);
caixas.add(cb);
pacotes.add(app.packageName);
}
conteudo.addView(cardApps);
btnVoltar.setOnClickListener(v -> renderizarInicio());
btnComecar.setOnClickListener(v -> {
long qtd = 0L;
try {
qtd = Long.parseLong(inputNumero.getText().toString().trim());
} catch (NumberFormatException ignored) {}
if (qtd <= 0L) {
Toast.makeText(this, "Digite um número maior que zero", Toast.LENGTH_SHORT).show();
return;
}
Set escolhidos = new HashSet<>();
for (int i = 0; i < caixas.size(); i++) {
if (caixas.get(i).isChecked()) {
escolhidos.add(pacotes.get(i));
}
}
if (escolhidos.isEmpty()) {
Toast.makeText(this, "Marque pelo menos 1 app", Toast.LENGTH_SHORT).show();
return;
}
long multiplicador = 60_000L;
if ("segundos".equals(unidadeSelecionada)) {
multiplicador = 1_000L;
} else if ("horas".equals(unidadeSelecionada)) {
multiplicador = 3_600_000L;
}
long novoFim = System.currentTimeMillis() + (qtd * multiplicador);
prefs.edit()
.putStringSet("bloqueados", escolhidos)
.putLong("fim", novoFim)
.apply();
Toast.makeText(this, "Foco iniciado por " + qtd + " " + unidadeSelecionada, Toast.LENGTH_SHORT).show();
renderizarInicio();
});
}
private void renderizarPerfil() {
conteudo.removeAllViews();
LinearLayout card = criarCartao();
card.addView(criarTexto("Perfil", 20f, COR_TEXTO, true));
TextView labelNome = criarTexto("Nome", 13f, COR_SUAVE, false);
TextView valorNome = criarTexto(prefs.getString("nome", "-"), 17f, COR_TEXTO, true);
TextView labelEmail = criarTexto("E-mail", 13f, COR_SUAVE, false);
TextView valorEmail = criarTexto(prefs.getString("email", "-"), 17f, COR_TEXTO, true);
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
LinearLayout.LayoutParams.MATCH_PARENT,
LinearLayout.LayoutParams.WRAP_CONTENT);
lp.topMargin = dp(14);
labelNome.setLayoutParams(lp);
labelEmail.setLayoutParams(lp);
card.addView(labelNome);
card.addView(valorNome);
card.addView(labelEmail);
card.addView(valorEmail);
conteudo.addView(card);
}
private void renderizarCreditos() {
conteudo.removeAllViews();
LinearLayout card = criarCartao();
card.setGravity(Gravity.CENTER_HORIZONTAL);
card.addView(criarTexto("Créditos", 20f, COR_TEXTO, true));
TextView criado = criarTexto("Criado por", 14f, COR_SUAVE, false);
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
LinearLayout.LayoutParams.WRAP_CONTENT,
LinearLayout.LayoutParams.WRAP_CONTENT);
lp.topMargin = dp(14);
criado.setLayoutParams(lp);
card.addView(criado);
card.addView(criarTexto("Juan Guilherme", 22f, COR_TEXTO, true));
conteudo.addView(card);
}
private String formatarRestante(long segundos) {
if (segundos < 60) return segundos + " s";
if (segundos < 3600) return ((segundos + 59) / 60) + " min";
long horas = segundos / 3600;
long mins = (segundos % 3600) / 60;
return horas + " h " + mins + " min";
}
}
