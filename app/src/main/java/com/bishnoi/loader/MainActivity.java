package com.bishnoi.loader;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "bishnoi_loader_prefs";
    private static final String KEY_SAVED_LICENSE = "saved_license_key";
    private static final String LOADER_CODE = "BISHNOI";

    // Apne panel ka live verify endpoint yahan dalein (ct.ws JS-challenge block karta hai)
    private static final String PANEL_VERIFY_URL = "https://bishnoipanel.ct.ws/api/verify.php";

    private EditText keyInput;
    private TextView statusText;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        String savedKey = prefs.getString(KEY_SAVED_LICENSE, "");
        if (!TextUtils.isEmpty(savedKey)) {
            openLoaderPanel(maskKey(savedKey), "Cached Session", false);
            return;
        }

        showLoginScreen();
    }

    private void showLoginScreen() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Color.parseColor("#06030D"));

        // Ander ka logo / background image (2nd image)
        int innerResId = getResources().getIdentifier("bg_bishnoi_inner", "drawable", getPackageName());
        if (innerResId == 0) {
            innerResId = getResources().getIdentifier("bg_bishnoi_loader", "drawable", getPackageName());
        }
        if (innerResId != 0) {
            ImageView bgImg = new ImageView(this);
            bgImg.setImageResource(innerResId);
            bgImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            frame.addView(bgImg, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
            ));

            View darkScrim = new View(this);
            darkScrim.setBackgroundColor(Color.parseColor("#9906030D"));
            frame.addView(darkScrim, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
            ));
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        frame.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(40, 56, 40, 56);
        scroll.addView(root);

        if (innerResId != 0) {
            ImageView innerLogo = new ImageView(this);
            innerLogo.setImageResource(innerResId);
            innerLogo.setAdjustViewBounds(true);
            innerLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    420
            );
            logoLp.bottomMargin = 20;
            root.addView(innerLogo, logoLp);
        }

        TextView badge = new TextView(this);
        badge.setText("BiSHNOi LOADER • LICENSE REQUIRED");
        badge.setTextColor(Color.parseColor("#FEE2E2"));
        badge.setTextSize(13f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setBackground(makeCard("#450A0A", "#EF4444", 999f));
        badge.setPadding(32, 10, 32, 10);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        badgeLp.bottomMargin = 22;
        root.addView(badge, badgeLp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(makeCard("#CC14060A", "#DC2626", 26f));
        card.setPadding(36, 36, 36, 36);
        root.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        keyInput = new EditText(this);
        keyInput.setHint("Enter Verified License Key");
        keyInput.setHintTextColor(Color.parseColor("#CBD5E1"));
        keyInput.setTextColor(Color.WHITE);
        keyInput.setTextSize(16f);
        keyInput.setSingleLine(true);
        keyInput.setBackground(makeCard("#06030D", "#991B1B", 16f));
        keyInput.setPadding(28, 26, 28, 26);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputLp.bottomMargin = 22;
        card.addView(keyInput, inputLp);

        Button okBtn = new Button(this);
        okBtn.setText("VERIFY & LOGIN");
        okBtn.setTextColor(Color.WHITE);
        okBtn.setTextSize(15f);
        okBtn.setTypeface(Typeface.DEFAULT_BOLD);
        okBtn.setBackground(makeCard("#B91C1C", "#FACC15", 16f));
        okBtn.setPadding(0, 26, 0, 26);
        card.addView(okBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        statusText = new TextView(this);
        statusText.setText("Panel Connection • Live License Verification");
        statusText.setTextColor(Color.parseColor("#FCA5A5"));
        statusText.setTextSize(13f);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 20, 0, 0);
        card.addView(statusText);

        okBtn.setOnClickListener(v -> {
            String rawKey = keyInput.getText().toString().trim().toUpperCase(Locale.US);
            if (TextUtils.isEmpty(rawKey)) {
                statusText.setText("License key required.");
                Toast.makeText(this, "Enter license key", Toast.LENGTH_SHORT).show();
                return;
            }
            verifyKeyOnPanel(rawKey, okBtn);
        });

        setContentView(frame);
    }

    private void verifyKeyOnPanel(String key, Button okBtn) {
        okBtn.setEnabled(false);
        statusText.setText("Connecting to Bishnoi Panel...");

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String sep = PANEL_VERIFY_URL.contains("?") ? "&" : "?";
                String endpoint = PANEL_VERIFY_URL + sep
                        + "key=" + Uri.encode(key)
                        + "&loader=" + Uri.encode(LOADER_CODE);

                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("User-Agent", "BiSHNOi-Loader-Android");

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                StringBuilder sb = new StringBuilder();
                if (is != null) {
                    BufferedReader br = new BufferedReader(
                            new InputStreamReader(is, StandardCharsets.UTF_8)
                    );
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    br.close();
                }

                String body = sb.toString().trim();
                String upper = body.toUpperCase(Locale.US);

                boolean isChallenge = upper.contains("AES.CRYPTO") || upper.contains("__TEST=");
                boolean isExpired = upper.contains("EXPIRED");
                boolean isValid = !isChallenge && !isExpired && (
                        upper.contains("\"VALID\"")
                                || upper.contains("\"OK\"")
                                || upper.contains("\"SUCCESS\"")
                                || upper.equals("OK")
                                || upper.equals("VALID")
                );

                runOnUiThread(() -> {
                    okBtn.setEnabled(true);
                    if (isValid) {
                        prefs.edit().putString(KEY_SAVED_LICENSE, key).apply();
                        openLoaderPanel(maskKey(key), "Panel Verified", true);
                    } else if (isChallenge) {
                        statusText.setText("Host blocked API (JS/Cookie challenge).");
                        Toast.makeText(this, "Panel host blocking app request", Toast.LENGTH_LONG).show();
                    } else if (isExpired) {
                        statusText.setText("License key expired.");
                        Toast.makeText(this, "Key expired", Toast.LENGTH_SHORT).show();
                    } else {
                        statusText.setText("Access Denied: Invalid license key.");
                        Toast.makeText(this, "Invalid license key", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    okBtn.setEnabled(true);
                    statusText.setText("Panel connection failed.");
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void openLoaderPanel(String maskedKey, String mode, boolean showToast) {
        if (showToast) {
            Toast.makeText(this, "License verified • Logged in", Toast.LENGTH_SHORT).show();
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#06030D"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(40, 64, 40, 56);
        scroll.addView(root);

        TextView badge = new TextView(this);
        badge.setText("VERIFIED • BiSHNOi LOADER");
        badge.setTextColor(Color.parseColor("#BBF7D0"));
        badge.setTextSize(13f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setBackground(makeCard("#14532D", "#22C55E", 999f));
        badge.setPadding(32, 10, 32, 10);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        badgeLp.bottomMargin = 24;
        root.addView(badge, badgeLp);

        TextView info = new TextView(this);
        info.setText("Key: " + maskedKey + "\nLoader: " + LOADER_CODE + "\nStatus: " + mode);
        info.setTextColor(Color.WHITE);
        info.setTextSize(16f);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 0, 0, 32);
        root.addView(info);

        Button logoutBtn = new Button(this);
        logoutBtn.setText("Logout / Change Key");
        logoutBtn.setTextColor(Color.parseColor("#FEE2E2"));
        logoutBtn.setBackground(makeCard("#450A0A", "#DC2626", 16f));
        logoutBtn.setPadding(0, 22, 0, 22);
        logoutBtn.setOnClickListener(v -> {
            prefs.edit().remove(KEY_SAVED_LICENSE).apply();
            showLoginScreen();
        });
        root.addView(logoutBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        setContentView(scroll);
    }

    private String maskKey(String key) {
        if (key.length() <= 4) return "****";
        return key.substring(0, 2) + "****" + key.substring(key.length() - 2);
    }

    private GradientDrawable makeCard(String fillHex, String strokeHex, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setStroke(3, Color.parseColor(strokeHex));
        gd.setCornerRadius(radiusPx);
        return gd;
    }
}
