package com.knox.netbooster;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
    private LinearLayout page;
    private TextView rootStatus, dnsValue, logView, boostLabel;
    private SharedPreferences prefs;
    private boolean busy = false;
    private final int bg = Color.rgb(8, 10, 15);
    private final int surface = Color.rgb(19, 23, 31);
    private final int surface2 = Color.rgb(27, 32, 42);
    private final int red = Color.rgb(255, 55, 75);
    private final int redDark = Color.rgb(125, 24, 42);
    private final int white = Color.rgb(244, 246, 250);
    private final int muted = Color.rgb(145, 155, 171);
    private final int green = Color.rgb(57, 220, 145);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("netboost", MODE_PRIVATE);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout brandRow = row();
        TextView mark = text("K", 20, white, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(red, 14));
        LinearLayout.LayoutParams markLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        brandRow.addView(mark, markLp);
        LinearLayout brandText = column();
        brandText.setPadding(dp(11), 0, 0, 0);
        brandText.addView(text("KNOX'S", 16, white, true));
        brandText.addView(text("NETWORK PERFORMANCE", 9, muted, true));
        brandRow.addView(brandText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView version = text("BETA 01", 10, red, true);
        version.setPadding(dp(10), dp(7), dp(10), dp(7));
        version.setBackground(round(Color.rgb(52, 21, 31), 30));
        brandRow.addView(version);
        page.addView(brandRow);

        addSpace(28);
        page.addView(text("NETWORK", 11, red, true));
        TextView heading = text("NET BOOST", 32, white, true);
        heading.setPadding(0, dp(3), 0, 0);
        page.addView(heading);
        page.addView(text("Smart connection tools for your device", 13, muted, false));

        addSpace(22);
        LinearLayout statusCard = card();
        LinearLayout statusTop = row();
        statusTop.addView(text("DEVICE STATUS", 11, muted, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView live = text("● LIVE", 10, green, true);
        statusTop.addView(live);
        statusCard.addView(statusTop);
        rootStatus = text("Checking root permission…", 16, white, true);
        rootStatus.setPadding(0, dp(13), 0, dp(5));
        statusCard.addView(rootStatus);
        statusCard.addView(text("KernelSU / SU access detection", 11, muted, false));
        page.addView(statusCard);

        addSpace(18);
        LinearLayout boostCard = new LinearLayout(this);
        boostCard.setOrientation(LinearLayout.VERTICAL);
        boostCard.setGravity(Gravity.CENTER);
        boostCard.setPadding(dp(18), dp(24), dp(18), dp(22));
        boostCard.setBackground(gradient(new int[]{Color.rgb(74, 19, 34), Color.rgb(30, 17, 27)}, 24, Color.rgb(105, 35, 52)));
        TextView eyebrow = text("ONE TAP CONNECTION PROFILE", 10, Color.rgb(255, 171, 183), true);
        boostCard.addView(eyebrow);
        boostLabel = text("BOOST", 34, white, true);
        boostLabel.setPadding(0, dp(6), 0, dp(2));
        boostCard.addView(boostLabel);
        boostCard.addView(text("Apply optimized Private DNS", 12, Color.rgb(235, 190, 198), false));
        Button boost = button("ACTIVATE BOOST", red);
        LinearLayout.LayoutParams boostLp = new LinearLayout.LayoutParams(-1, dp(52));
        boostLp.setMargins(0, dp(18), 0, 0);
        boostCard.addView(boost, boostLp);
        page.addView(boostCard);

        addSpace(20);
        page.addView(sectionTitle("NETWORK SETTINGS"));
        LinearLayout dnsCard = card();
        LinearLayout dnsTop = row();
        LinearLayout dnsInfo = column();
        dnsInfo.addView(text("PRIVATE DNS", 14, white, true));
        dnsInfo.addView(text("Secure DNS provider", 11, muted, false));
        dnsTop.addView(dnsInfo, new LinearLayout.LayoutParams(0, -2, 1));
        TextView cloud = text("CLOUDFLARE", 9, green, true);
        cloud.setPadding(dp(9), dp(7), dp(9), dp(7));
        cloud.setBackground(round(Color.rgb(18, 55, 47), 20));
        dnsTop.addView(cloud);
        dnsCard.addView(dnsTop);
        dnsValue = text("Current: " + read("settings get global private_dns_specifier"), 11, muted, false);
        dnsValue.setPadding(0, dp(13), 0, 0);
        dnsCard.addView(dnsValue);
        Button restore = button("RESTORE PREVIOUS DNS", surface2);
        LinearLayout.LayoutParams restoreLp = new LinearLayout.LayoutParams(-1, dp(46));
        restoreLp.setMargins(0, dp(15), 0, 0);
        dnsCard.addView(restore, restoreLp);
        page.addView(dnsCard);

        addSpace(20);
        page.addView(sectionTitle("TOOLS INCLUDED"));
        LinearLayout tools = row();
        tools.addView(feature("01", "ROOT CHECK", "Permission status"), new LinearLayout.LayoutParams(0, -1, 1));
        tools.addView(spaceWidth(10));
        tools.addView(feature("02", "DNS PROFILE", "One-tap switch"), new LinearLayout.LayoutParams(0, -1, 1));
        tools.addView(spaceWidth(10));
        tools.addView(feature("03", "RESTORE", "Undo changes"), new LinearLayout.LayoutParams(0, -1, 1));
        page.addView(tools);

        addSpace(20);
        page.addView(sectionTitle("ACTIVITY CONSOLE"));
        logView = text("SYSTEM READY  /  Waiting for command…", 11, Color.rgb(180, 192, 207), false);
        logView.setPadding(dp(14), dp(14), dp(14), dp(14));
        logView.setBackground(round(Color.rgb(12, 16, 23), 14));
        page.addView(logView);

        addSpace(18);
        TextView disclaimer = text("NOTE  •  DNS may improve domain lookup in some cases. It cannot increase mobile signal strength or your carrier's actual bandwidth.", 10, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        page.addView(disclaimer);
        TextView footer = text("KNOX'S NET BOOST   •   XENO TECHNOLOGY", 9, Color.rgb(90, 101, 118), true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        page.addView(footer);

        boost.setOnClickListener(v -> applyDns());
        restore.setOnClickListener(v -> restoreDns());
        refreshRoot();
    }

    private void refreshRoot() {
        new Thread(() -> {
            boolean ok = rootAvailable();
            runOnUiThread(() -> rootStatus.setText(ok ? "ROOT ACCESS GRANTED" : "ROOT ACCESS NOT DETECTED"));
        }).start();
    }

    private void applyDns() {
        if (busy) return;
        busy = true;
        boostLabel.setText("ACTIVATING…");
        new Thread(() -> {
            String oldMode = read("settings get global private_dns_mode");
            String oldHost = read("settings get global private_dns_specifier");
            prefs.edit().putString("old_mode", oldMode).putString("old_host", oldHost).putBoolean("saved", true).apply();
            String result = run("settings put global private_dns_mode hostname && settings put global private_dns_specifier one.one.one.one");
            runOnUiThread(() -> {
                busy = false;
                boostLabel.setText("BOOST");
                dnsValue.setText("Current: one.one.one.one");
                logView.setText("BOOST COMMAND FINISHED\n" + result);
            });
        }).start();
    }

    private void restoreDns() {
        if (busy) return;
        if (!prefs.getBoolean("saved", false)) {
            logView.setText("NO BACKUP FOUND\nActivate BOOST once before using restore.");
            return;
        }
        busy = true;
        new Thread(() -> {
            String mode = prefs.getString("old_mode", "off");
            String host = prefs.getString("old_host", "null");
            String cmd = "settings put global private_dns_mode " + safe(mode) + "; " +
                    (host.equals("null") || host.isEmpty() ? "settings delete global private_dns_specifier" : "settings put global private_dns_specifier " + safe(host));
            String result = run(cmd);
            runOnUiThread(() -> {
                busy = false;
                dnsValue.setText("Current: " + (host.equals("null") ? "Automatic / Off" : host));
                logView.setText("RESTORE COMMAND FINISHED\n" + result);
            });
        }).start();
    }

    private String run(String cmd) {
        try {
            Process p = new ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder out = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) out.append(line).append('\n');
            int code = p.waitFor();
            return "exit=" + code + (out.length() == 0 ? "" : "\n" + out);
        } catch (Exception e) { return "ERROR: " + e.getMessage(); }
    }

    private String read(String cmd) {
        String result = run(cmd);
        int i = result.indexOf('\n');
        return i >= 0 ? result.substring(i + 1).trim() : result.trim();
    }

    private boolean rootAvailable() { return run("id").contains("uid=0"); }
    private String safe(String s) { return s.replaceAll("[^a-zA-Z0-9._-]", ""); }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout card() {
        LinearLayout l = column();
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setBackground(round(surface, 18));
        return l;
    }

    private TextView sectionTitle(String value) {
        TextView t = text(value, 11, red, true);
        t.setPadding(0, 0, 0, dp(10));
        return t;
    }

    private LinearLayout feature(String num, String name, String desc) {
        LinearLayout l = column();
        l.setPadding(dp(10), dp(12), dp(8), dp(12));
        l.setBackground(round(surface, 14));
        l.addView(text(num, 10, red, true));
        TextView n = text(name, 9, white, true);
        n.setPadding(0, dp(8), 0, dp(4));
        l.addView(n);
        l.addView(text(desc, 8, muted, false));
        return l;
    }

    private Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(12); b.setTextColor(white);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(round(color, 14));
        b.setElevation(0);
        return b;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable gradient(int[] colors, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private View spaceWidth(int width) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(width), 1));
        return v;
    }

    private void addSpace(int height) {
        View v = new View(this);
        page.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }
}