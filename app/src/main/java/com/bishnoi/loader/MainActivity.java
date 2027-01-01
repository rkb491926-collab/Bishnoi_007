package com.bishnoi.loader;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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

    private static final String PANEL_VERIFY_URL = "https://bishnoi-verify.rkb491926.workers.dev";
    private static final String LOADER_NAME = "BISHNOI";

    private EditText keyInput;
    private Button loginButton;
    private TextView statusText;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("bishnoi_loader_prefs", MODE_PRIVATE);

        View root = findViewById(android.R.id.content);
        keyInput = findFirstEditText(root);
        loginButton = findFirstButton(root);
        statusText = findStatusTextView(root);

        String savedKey = prefs.getString("saved_key", "");
        if (keyInput != null && !savedKey.isEmpty()) {
            keyInput.setText(savedKey);
        }

        if (loginButton != null) {
            loginButton.setOnClickListener(v -> {
                String enteredKey = (keyInput != null) ? keyInput.getText().toString().trim() : "";
                if (enteredKey.isEmpty()) {
                    showStatus("Please enter License Key");
                    return;
                }
                verifyKeyOnline(enteredKey);
            });
        }
    }

    private void verifyKeyOnline(final String rawKey) {
        setLoading(true, "Verifying key...");
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String cleanKey = rawKey.trim().toUpperCase();
                String fullUrl = PANEL_VERIFY_URL
                        + "?key=" + URLEncoder.encode(cleanKey, "UTF-8")
                        + "&loader=" + URLEncoder.encode(LOADER_NAME, "UTF-8");

                URL url = new URL(fullUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(sb.toString());
                String status = json.optString("status", "INVALID");

                runOnUiThread(() -> {
                    setLoading(false, "");
                    if ("VALID".equalsIgnoreCase(status)) {
                        prefs.edit().putString("saved_key", cleanKey).apply();
                        showStatus("Access Granted! (" + LOADER_NAME + ")");
                        onLicenseVerified(cleanKey);
                    } else {
                        showStatus("Invalid License Key!");
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setLoading(false, "");
                    showStatus("Connection Failed: Check Internet");
                });
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void onLicenseVerified(String validKey) {
        Toast.makeText(this, "Welcome to BiSHNOI LOADER!", Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading, String msg) {
        if (loginButton != null) {
            loginButton.setEnabled(!loading);
        }
        if (!msg.isEmpty()) {
            showStatus(msg);
        }
    }

    private void showStatus(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        if (statusText != null) {
            statusText.setText(message);
        }
    }

    private EditText findFirstEditText(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                EditText found = findFirstEditText(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private Button findFirstButton(View view) {
        if (view instanceof Button) return (Button) view;
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                Button found = findFirstButton(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private TextView findStatusTextView(View view) {
        if (view instanceof TextView && !(view instanceof Button) && !(view instanceof EditText)) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findStatusTextView(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
