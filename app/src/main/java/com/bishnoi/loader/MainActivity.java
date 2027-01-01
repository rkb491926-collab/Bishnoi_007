package com.bishnoi.loader;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "bishnoi_loader_prefs";
    private static final String KEY_VERIFIED_HASH = "verified_key_hash";

    // Apni valid license keys ke SHA-256 (lowercase hex) hashes yahan dalein.
    // Har random key reject hogi.
    private static final Set<String> VALID_KEY_SHA256_HASHES = new HashSet<>(Arrays.asList(
            "REPLACE_WITH_SHA256_HASH_OF_KEY_1",
            "REPLACE_WITH_SHA256_HASH_OF_KEY_2"
    ));

    private EditText keyInput;
    private TextView statusText;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        String savedHash = prefs.getString(KEY_VERIFIED_HASH, "");
        if (!TextUtils.isEmpty(savedHash) && VALID_KEY_SHA256_HASHES.contains(savedHash)) {
            openLoaderPanel("VERIFIED-SESSION", false);
            return;
        }

        prefs.edit().remove(KEY_VERIFIED_HASH).apply();
        showLoginScreen();
    }

    private void showLoginScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#06030D"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(40, 48, 40, 56);
        scroll.addView(root);

        int logoResId = getResources().getIdentifier("bg_bishnoi_loader", "drawable", getPackageName());
        if (logoResId != 0) {
            ImageView logo = new ImageView(this);
            logo.setImageResource(logoResId);
            logo.setAdjustViewBounds(true);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    520
            );
            lp.bottomMargin = 20;
            root.addView(logo, lp);
        }

        TextView badge = new TextView(this);
        badge.setText("BGMI • LICENSE REQUIRED");
        badge.setTextColor(Color.parseColor("#E9D5FF"));
        badge.setTextSize(13f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setBackground(makeCard("#2E1065", "#A855F7", 999f));
        badge.setPadding(32, 10, 32, 10);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        badgeLp.bottomMargin = 22;
        root.addView(badge, badgeLp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(makeCard("#120922", "#7E22CE", 26f));
        card.setPadding(36, 36, 36, 36);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardLp.bottomMargin = 28;
        root.addView(card, cardLp);

        keyInput = new EditText(this);
        keyInput.setHint("Enter Verified License Key");
        keyInput.setHintTextColor(Color.parseColor("#94A3B8"));
        keyInput.setTextColor(Color.WHITE);
        keyInput.setTextSize(16f);
        keyInput.setSingleLine(true);
        keyInput.setBackground(makeCard("#06030D", "#581C87", 16f));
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
        okBtn.setBackground(makeCard("#7E22CE", "#C084FC", 16f));
        okBtn.setPadding(0, 26, 0, 26);
        card.addView(okBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        statusText = new TextView(this);
        statusText.setText("Panel Connection • Strict License Verification");
        statusText.setTextColor(Color.parseColor("#C4B5FD"));
        statusText.setTextSize(13f);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 20, 0, 0);
        card.addView(statusText);

        okBtn.setOnClickListener(v -> {
            String rawKey = keyInput.getText().toString().trim();
            if (TextUtils.isEmpty(rawKey)) {
                statusText.setText("License key required.");
                Toast.makeText(this, "Enter license key", Toast.LENGTH_SHORT).show();
                return;
            }

            String keyHash = sha256(rawKey);
            if (!TextUtils.isEmpty(keyHash) && VALID_KEY_SHA256_HASHES.contains(keyHash)) {
                prefs.edit().putString(KEY_VERIFIED_HASH, keyHash).apply();
                openLoaderPanel(maskKey(rawKey), true);
            } else {
                statusText.setText("Access Denied: Invalid license key.");
                Toast.makeText(this, "Invalid license key", Toast.LENGTH_SHORT).show();
            }
        });

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.addView(makeGridSocialBtn("Facebook", "#1877F2", "https://facebook.com", 0, 0, 12, 16));
        grid.addView(makeGridSocialBtn("Twitter", "#1DA1F2", "https://x.com", 12, 0, 0, 16));
        grid.addView(makeGridSocialBtn("Google", "#DB4437", "https://google.com", 0, 0, 12, 0));
        grid.addView(makeGridSocialBtn("WhatsApp", "#25D366", "https://whatsapp.com", 12, 0, 0, 0));
        root.addView(grid);

        setContentView(scroll);
    }

    private void openLoaderPanel(String maskedKey, boolean showToast) {
        if (showToast) {
            Toast.makeText(this, "License verified", Toast.LENGTH_SHORT).show();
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
        info.setText("Key: " + maskedKey + "\nStatus: Authenticated");
        info.setTextColor(Color.WHITE);
        info.setTextSize(16f);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 0, 0, 32);
        root.addView(info);

        Button logoutBtn = new Button(this);
        logoutBtn.setText("Logout / Change Key");
        logoutBtn.setTextColor(Color.parseColor("#E9D5FF"));
        logoutBtn.setBackground(makeCard("#1E1336", "#7E22CE", 16f));
        logoutBtn.setPadding(0, 22, 0, 22);
        logoutBtn.setOnClickListener(v -> {
            prefs.edit().remove(KEY_VERIFIED_HASH).apply();
            showLoginScreen();
        });
        root.addView(logoutBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        setContentView(scroll);
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format(Locale.US, "%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private String maskKey(String key) {
        if (key.length() <= 4) return "****";
        return key.substring(0, 2) + "****" + key.substring(key.length() - 2);
    }

    private Button makeGridSocialBtn(String label, String colorHex, String url,
                                     int left, int top, int right, int bottom) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(14f);
        btn.setAllCaps(false);
        btn.setBackground(makeCard(colorHex, colorHex, 16f));
        btn.setPadding(24, 20, 24, 20);

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(left, top, right, bottom);
        btn.setLayoutParams(lp);

        btn.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Cannot open link", Toast.LENGTH_SHORT).show();
            }
        });
        return btn;
    }

    private GradientDrawable makeCard(String fillHex, String strokeHex, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setStroke(3, Color.parseColor(strokeHex));
        gd.setCornerRadius(radiusPx);
        return gd;
    }
}
