package com.bishnoi.loader;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class MainActivity extends Activity {

    private static final String VERIFY_URL = "https://bishnoi-verify.rkb491926.workers.dev";
    private static final String LOADER_NAME = "BISHNOI";
    private static final String PREFS_NAME = "bishnoi_loader_prefs";
    private static final String KEY_SAVED = "saved_license_key";

    private EditText keyInput;
    private Button verifyButton;
    private TextView statusText;
    private ProgressBar progressBar;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(Color.parseColor("#0D1117"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(24);
        root.setPadding(pad, pad, pad, pad);
        scrollView.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView title = new TextView(this);
        title.setText("BiSHNOI LOADER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("License Verification");
        subtitle.setTextColor(Color.parseColor("#8B949E"));
        subtitle.setTextSize(14f);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subParams.topMargin = dp(4);
        subParams.bottomMargin = dp(24);
        root.addView(subtitle, subParams);

        keyInput = new EditText(this);
        keyInput.setHint("Enter License Key");
        keyInput.setHintTextColor(Color.parseColor("#6E7681"));
        keyInput.setTextColor(Color.WHITE);
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        keyInput.setSingleLine(true);
        keyInput.setPadding(dp(16), dp(14), dp(16), dp(14));
        keyInput.setBackground(createRoundedBg("#161B22", "#30363D", 12));

        String savedKey = prefs.getString(KEY_SAVED, "");
        if (!savedKey.isEmpty()) {
            keyInput.setText(savedKey);
        }

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        inputParams.bottomMargin = dp(16);
        root.addView(keyInput, inputParams);

        verifyButton = new Button(this);
        verifyButton.setText("VERIFY KEY");
        verifyButton.setTextColor(Color.WHITE);
        verifyButton.setTypeface(Typeface.DEFAULT_BOLD);
        verifyButton.setAllCaps(true);
        verifyButton.setPadding(dp(16), dp(14), dp(16), dp(14));
        verifyButton.setBackground(createRoundedBg("#238636", "#2EA043", 12));

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        root.addView(verifyButton, btnParams);

        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        pbParams.gravity = Gravity.CENTER_HORIZONTAL;
        pbParams.topMargin = dp(16);
        root.addView(progressBar, pbParams);

        statusText = new TextView(this);
        statusText.setText("Ready");
        statusText.setTextColor(Color.parseColor("#8B949E"));
        statusText.setTextSize(13f);
        statusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        statusParams.topMargin = dp(12);
        root.addView(statusText, statusParams);

        verifyButton.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim().toUpperCase();
            if (key.isEmpty()) {
                setStatus("Please enter a license key.", "#F85149");
                return;
            }
            verifyLicenseKey(key);
        });

        setContentView(scrollView);
    }

    private void verifyLicenseKey(final String key) {
        setLoading(true);
        setStatus("Verifying key...", "#58A6FF");

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String urlStr = VERIFY_URL
                        + "?key=" + URLEncoder.encode(key, "UTF-8")
                        + "&loader=" + URLEncoder.encode(LOADER_NAME, "UTF-8");

                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                InputStream stream = (code >= 200 && code < 300)
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                StringBuilder response = new StringBuilder();
                if (stream != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                JSONObject json = new JSONObject(response.toString());
                String status = json.optString("status", "INVALID");
                final boolean isValid = "VALID".equalsIgnoreCase(status);

                runOnUiThread(() -> {
                    setLoading(false);
                    if (isValid) {
                        prefs.edit().putString(KEY_SAVED, key).apply();
                        setStatus("VALID - Access Granted", "#3FB950");
                        Toast.makeText(MainActivity.this, "Key Verified!", Toast.LENGTH_SHORT).show();
                        onLicenseVerified(key);
                    } else {
                        setStatus("INVALID - License Key Rejected", "#F85149");
                        Toast.makeText(MainActivity.this, "Invalid Key!", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                final String errMsg = (e.getMessage() != null && !e.getMessage().isEmpty())
                        ? e.getMessage()
                        : "Network error";
                runOnUiThread(() -> {
                    setLoading(false);
                    setStatus("Error: " + errMsg, "#F85149");
                    Toast.makeText(MainActivity.this, "Verification failed", Toast.LENGTH_SHORT).show();
                });
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void onLicenseVerified(String validKey) {
        // यहाँ आगे का loader screen / next activity खोलें
    }

    private void setLoading(boolean loading) {
        verifyButton.setEnabled(!loading);
        keyInput.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void setStatus(String message, String hexColor) {
        statusText.setText(message);
        statusText.setTextColor(Color.parseColor(hexColor));
    }

    private GradientDrawable createRoundedBg(String fillHex, String strokeHex, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setStroke(dp(1), Color.parseColor(strokeHex));
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
