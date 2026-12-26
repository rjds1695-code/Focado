package com.foco.app;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
public class Estilo {
  public static int dp(Context c, int v) {
    return (int) (v * c.getResources().getDisplayMetrics().density);
  }
  public static GradientDrawable caixa(Context c, int corRes) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(c.getColor(corRes));
    g.setCornerRadius(dp(c, 12));
    g.setStroke(dp(c, 1), c.getColor(R.color.borda_escura));
    return g;
  }
  public static TextView texto(Context c, String s, float tam, int corRes, boolean bold) {
    TextView t = new TextView(c);
    t.setText(s);
    t.setTextSize(tam);
    t.setTextColor(c.getColor(corRes));
    if (bold) t.setTypeface(null, Typeface.BOLD);
    return t;
  }
  public static EditText campo(Context c, String dica, int tipo) {
    EditText e = new EditText(c);
    e.setHint(dica);
    e.setHintTextColor(c.getColor(R.color.texto_suave));
    e.setTextColor(c.getColor(R.color.texto_branco));
    e.setInputType(tipo);
    e.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
    e.setBackground(caixa(c, R.color.fundo_preto));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.topMargin = dp(c, 10);
    e.setLayoutParams(lp);
    return e;
  }
  public static Button botaoLado(Context c, String s, int corRes, int esq, int dir) {
    Button b = new Button(c);
    b.setText(s);
    b.setAllCaps(false);
    b.setTextColor(c.getColor(R.color.texto_branco));
    b.setTypeface(null, Typeface.BOLD);
    b.setBackground(caixa(c, corRes));
    b.setPadding(dp(c, 8), dp(c, 12), dp(c, 8), dp(c, 12));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
    lp.leftMargin = dp(c, esq);
    lp.rightMargin = dp(c, dir);
    b.setLayoutParams(lp);
    return b;
  }
  public static LinearLayout cartao(Context c) {
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(LinearLayout.VERTICAL);
    l.setBackground(caixa(c, R.color.cartao_preto));
    l.setPadding(dp(c, 16), dp(c, 16), dp(c, 16), dp(c, 16));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.topMargin = dp(c, 12);
    l.setLayoutParams(lp);
    return l;
  }
  public static LinearLayout linha(Context c) {
    LinearLayout r = new LinearLayout(c);
    r.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.topMargin = dp(c, 12);
    r.setLayoutParams(lp);
    return r;
  }
}
