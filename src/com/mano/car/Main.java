package com.mano.car;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0D1117"), CARD = Color.parseColor("#1B2230"), RD = Color.parseColor("#F87171"), TXT = Color.parseColor("#F0F4FA"), SUB = Color.parseColor("#8E9BB3"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24");
    SharedPreferences sp; JSONArray fills, maint; int tab = 0; LinearLayout body, tabs;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String f1(double v) { return String.format(Locale.US, "%.1f", v); }
    void save() { sp.edit().putString("f", fills.toString()).putString("m", maint.toString()).apply(); render(); }
    EditText num(String h) { EditText e = new EditText(this); e.setHint(h); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true); return e; }
    LinearLayout form(View... v) { LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); for (View x : v) f.addView(x); return f; }
    double d(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return -1; } }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { fills = new JSONArray(sp.getString("f", "[]")); } catch (Exception e) { fills = new JSONArray(); } try { maint = new JSONArray(sp.getString("m", "[]")); } catch (Exception e) { maint = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🚗 عربيتي", 30, RD, true)); c.addView(tv("استهلاك البنزين وتكلفة الكيلو ومواعيد الصيانة", 14, SUB, false));
        tabs = new LinearLayout(this); c.addView(tabs, lp(12)); body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(10)); setContentView(sv); render();
    }

    double lastOdo() { double m = 0; for (int i = 0; i < fills.length(); i++) m = Math.max(m, fills.optJSONObject(i).optDouble("o")); return m; }

    void render() {
        tabs.removeAllViews(); String[] n = {"⛽ البنزين", "🔧 الصيانة"}; for (int i = 0; i < 2; i++) { final int k = i; TextView t = tv(n[i], 15, tab == i ? Color.BLACK : TXT, true); t.setPadding(dp(18), dp(10), dp(18), dp(10)); t.setBackground(bg(tab == i ? RD : CARD, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8)); t.setOnClickListener(v -> { tab = k; render(); }); tabs.addView(t, p); }
        body.removeAllViews(); if (tab == 0) fuel(); else maintenance();
    }

    void fuel() {
        int n = fills.length(); double km = 0, lit = 0, cost = 0;
        for (int i = 1; i < n; i++) { JSONObject a = fills.optJSONObject(i - 1), b = fills.optJSONObject(i); km += b.optDouble("o") - a.optDouble("o"); lit += b.optDouble("l"); cost += b.optDouble("c"); }
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(Color.parseColor("#4A1D1D"), 20));
        if (n < 2 || km <= 0 || lit <= 0) s.addView(tv("سجّل تعبئتين على الأقل (عداد الكيلومترات في كل مرة) ليظهر الاستهلاك.", 14, TXT, false));
        else { s.addView(tv("📊 المتوسط العام", 13, SUB, false)); s.addView(tv(f1(km / lit) + " كم/لتر   •   " + f1(lit / km * 100) + " لتر/١٠٠ كم", 20, TXT, true)); s.addView(tv("تكلفة الكيلومتر: " + f1(cost / km) + " ج.م   •   المسافة المسجلة: " + (int) km + " كم", 14, AMB, true), lp(4)); }
        body.addView(s);
        TextView add = tv("＋ تعبئة بنزين", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(RD, 16)); add.setOnClickListener(v -> addFill()); body.addView(add, lp(12));
        for (int i = n - 1; i >= 0; i--) { final int k = i; JSONObject b = fills.optJSONObject(i); String eff = ""; if (i > 0) { double dk = b.optDouble("o") - fills.optJSONObject(i - 1).optDouble("o"); if (dk > 0 && b.optDouble("l") > 0) eff = "   •   " + f1(dk / b.optDouble("l")) + " كم/لتر"; }
            TextView t = tv("⛽ " + (int) b.optDouble("o") + " كم   •   " + f1(b.optDouble("l")) + " لتر   •   " + f1(b.optDouble("c")) + " ج.م" + eff, 14, TXT, false); t.setPadding(dp(14), dp(12), dp(14), dp(12)); t.setBackground(bg(CARD, 12));
            t.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف التعبئة؟").setPositiveButton("حذف", (x, w) -> { fills.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(t, lp(8)); }
        body.addView(tv("قاعدة الحساب: املأ التانك كاملاً كل مرة وسجّل عداد الكيلومترات. التعبئة الأولى تُعتبر نقطة البداية. ضغطة طويلة للحذف.", 12, SUB, false), lp(12));
    }

    void addFill() {
        final EditText o = num("قراءة العداد (كم)"), l = num("اللترات"), c = num("المبلغ المدفوع (جنيه)"); if (lastOdo() > 0) o.setHint("قراءة العداد (آخر: " + (int) lastOdo() + ")");
        new AlertDialog.Builder(this).setTitle("تعبئة بنزين").setView(form(o, l, c)).setPositiveButton("حفظ", (x, w) -> { double ov = d(o), lv = d(l), cv = d(c);
            if (ov <= 0 || lv <= 0 || cv < 0) { Toast.makeText(this, "اكتب العداد واللترات والمبلغ", Toast.LENGTH_LONG).show(); return; } if (ov <= lastOdo() && fills.length() > 0) { Toast.makeText(this, "العداد لازم يكون أكبر من آخر قراءة (" + (int) lastOdo() + ")", Toast.LENGTH_LONG).show(); return; }
            try { JSONObject j = new JSONObject(); j.put("o", ov); j.put("l", lv); j.put("c", cv); fills.put(j); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }

    void maintenance() {
        double odo = lastOdo(); body.addView(tv("العداد الحالي (من آخر تعبئة): " + (int) odo + " كم", 14, SUB, true));
        TextView add = tv("＋ بند صيانة", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(RD, 16)); add.setOnClickListener(v -> addM()); body.addView(add, lp(10));
        if (maint.length() == 0) body.addView(tv("أضف: تغيير زيت كل ٥٠٠٠ كم، فلتر هواء كل ١٠٠٠٠، فرامل، كاوتش...", 14, SUB, false), lp(14));
        for (int i = 0; i < maint.length(); i++) { final int k = i; final JSONObject m = maint.optJSONObject(i); double next = m.optDouble("last") + m.optDouble("int"), left = next - odo;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14)); c.addView(tv("🔧 " + m.optString("n"), 16, TXT, true));
            c.addView(tv(left <= 0 ? "⚠️ متأخر " + (int) -left + " كم" : "باقي " + (int) left + " كم (عند " + (int) next + ")", 14, left <= 0 ? RD : left < 500 ? AMB : GRN, true), lp(3));
            TextView done = tv("✔️ اتعملت دلوقتي", 13, TXT, true); done.setGravity(Gravity.CENTER); done.setPadding(dp(10), dp(8), dp(10), dp(8)); done.setBackground(bg(Color.parseColor("#2C3A52"), 10)); done.setOnClickListener(v -> { try { m.put("last", Math.max(odo, 0)); } catch (Exception e) {} save(); }); c.addView(done, lp(8));
            c.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف البند؟").setPositiveButton("حذف", (x, w) -> { maint.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(8)); }
        body.addView(tv("زر ✔️ يستخدم آخر عداد مسجل في تعبئة البنزين، فسجّل تعبئة قبله بعداد حديث.", 12, SUB, false), lp(12));
    }

    void addM() {
        final EditText n = new EditText(this); n.setHint("البند (مثال: تغيير زيت)"); n.setSingleLine(true); final EditText i = num("كل كام كم؟ (مثال 5000)"), l = num("آخر مرة اتعمل عند عداد (كم)"); l.setText(lastOdo() > 0 ? "" + (int) lastOdo() : "");
        new AlertDialog.Builder(this).setTitle("بند صيانة").setView(form(n, i, l)).setPositiveButton("حفظ", (x, w) -> { if (n.getText().toString().trim().isEmpty() || d(i) <= 0) { Toast.makeText(this, "اكتب الاسم والمسافة", Toast.LENGTH_SHORT).show(); return; }
            try { JSONObject j = new JSONObject(); j.put("n", n.getText().toString().trim()); j.put("int", d(i)); j.put("last", Math.max(0, d(l))); maint.put(j); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
