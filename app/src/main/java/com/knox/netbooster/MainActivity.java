package com.knox.netbooster;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.SharedPreferences;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status, log;
    private SharedPreferences prefs;
    private final int bg = Color.rgb(10, 11, 15), red = Color.rgb(255, 55, 70), panel = Color.rgb(24, 26, 33), white = Color.WHITE;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        prefs = getSharedPreferences("netboost", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(bg);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24, 32, 24, 28);
        scroll.addView(root); setContentView(scroll);
        TextView brand = text("KNOX'S", 17, red, true); root.addView(brand);
        TextView title = text("NET BOOST", 30, white, true); title.setPadding(0, 2, 0, 8); root.addView(title);
        root.addView(text("ROOT NETWORK CONTROL  •  ANDROID", 11, Color.LTGRAY, false));
        status = text("Checking root access…", 15, Color.YELLOW, true); status.setPadding(0, 26, 0, 18); root.addView(status);
        Button boost = button("⚡  ONE-CLICK BOOST"); root.addView(boost);
        Button restore = button("RESTORE PREVIOUS DNS"); root.addView(restore);
        TextView note = text("BOOST changes Android Private DNS to Cloudflare (one.one.one.one). It does not increase your carrier's signal or purchased bandwidth. You can restore the previous DNS below.", 13, Color.LTGRAY, false);
        note.setPadding(4, 18, 4, 20); root.addView(note);
        root.addView(text("LIVE STATUS", 13, red, true));
        TextView info = text("Private DNS: " + read("settings get global private_dns_mode") + "\nDNS host: " + read("settings get global private_dns_specifier"), 13, white, false);
        info.setPadding(14, 14, 14, 14); info.setBackgroundColor(panel); root.addView(info);
        root.addView(text("ACTIVITY LOG", 13, red, true));
        log = text("Ready. Grant root access when prompted.", 12, Color.LTGRAY, false); log.setPadding(14, 14, 14, 14); log.setBackgroundColor(panel); root.addView(log);
        boost.setOnClickListener(v -> applyDns());
        restore.setOnClickListener(v -> restoreDns());
        new Thread(() -> { boolean ok = rootAvailable(); runOnUiThread(() -> status.setText(ok ? "● ROOT ACCESS AVAILABLE" : "● ROOT NOT AVAILABLE — grant KernelSU access")); }).start();
    }

    private TextView text(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t; }
    private Button button(String s) { Button b = new Button(this); b.setText(s); b.setTextColor(white); b.setTextSize(14); b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 8, 0, 8); b.setLayoutParams(p); return b; }
    private String run(String cmd) { try { Process p = new ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start(); BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream())); StringBuilder out = new StringBuilder(); String line; while ((line = r.readLine()) != null) out.append(line).append('\n'); int code = p.waitFor(); return "exit=" + code + "\n" + out; } catch (Exception e) { return "ERROR: " + e.getMessage(); } }
    private String read(String cmd) { String s = run(cmd); int i = s.indexOf('\n'); return i >= 0 ? s.substring(i + 1).trim() : s.trim(); }
    private boolean rootAvailable() { return run("id").contains("uid=0"); }
    private void applyDns() {
        new Thread(() -> {
            String oldMode = read("settings get global private_dns_mode");
            String oldHost = read("settings get global private_dns_specifier");
            prefs.edit().putString("old_mode", oldMode).putString("old_host", oldHost).putBoolean("saved", true).apply();
            String result = run("settings put global private_dns_mode hostname && settings put global private_dns_specifier one.one.one.one");
            runOnUiThread(() -> { log.setText("BOOST RESULT\n" + result + "\nDNS set to one.one.one.one. Toggle airplane mode or reconnect if needed."); status.setText("● BOOST COMMAND SENT"); });
        }).start();
    }
    private void restoreDns() {
        if (!prefs.getBoolean("saved", false)) { log.setText("No previous DNS settings saved by this app yet."); return; }
        new Thread(() -> {
            String mode = prefs.getString("old_mode", "off"), host = prefs.getString("old_host", "null");
            String cmd = "settings put global private_dns_mode " + safe(mode) + "; " + (host.equals("null") || host.isEmpty() ? "settings delete global private_dns_specifier" : "settings put global private_dns_specifier " + safe(host));
            String result = run(cmd);
            runOnUiThread(() -> { log.setText("RESTORE RESULT\n" + result); status.setText("● RESTORE COMMAND SENT"); });
        }).start();
    }
    private String safe(String s) { return s.replaceAll("[^a-zA-Z0-9._-]", ""); }
}
