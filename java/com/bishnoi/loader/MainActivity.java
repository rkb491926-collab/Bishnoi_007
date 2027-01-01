package com.bishnoi.loader;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "bishnoi_auth";
    private static final String KEY_SAVED = "license_key";
    private static final String API_URL = "https://bishnoipanel.ct.ws/verify.php";
    private static final String LOADER_NAME = "BGMI";

    private EditText keyInput;
    private Button okButton;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
                runOnUiThread(() -> showError(throwable)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.parseColor("#0D1117"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(44, 72, 44, 56);
        scroll.addView(root);

        // BGMI Logo Badge (text badge without external drawable dependency)
        TextView logoBadge = new TextView(this);
        logoBadge.setText("BGMI");
        logoBadge.setTextColor(Color.parseColor("#F59E0B"));
        logoBadge.setTextSize(28f);
        logoBadge.setTypeface(Typeface.DEFAULT_BOLD);
        logoBadge.setGravity(Gravity.CENTER);
        logoBadge.setPadding(48, 26, 48, 26);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Color.parseColor("#1A1F2B"));
        badgeBg.setCornerRadius(28f);
        badgeBg.setStroke(4, Color.parseColor("#F59E0B"));
        logoBadge.setBackground(badgeBg);
        root.addView(logoBadge);

        // BGMI Game Heading
        TextView heading = new TextView(this);
        heading.setText("BGMI");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(24f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, 22, 0, 6);
        root.addView(heading);

        TextView subHeading = new TextView(this);
        subHeading.setText("Key Login");
        subHeading.setTextColor(Color.parseColor("#9AA4B2"));
        subHeading.setTextSize(14f);
        subHeading.setGravity(Gravity.CENTER);
        subHeading.setPadding(0, 0, 0, 28);
        root.addView(subHeading);

        // Key Input
        keyInput = new EditText(this);
        keyInput.setHint("Enter License Key");
        keyInput.setTextColor(Color.WHITE);
        keyInput.setHintTextColor(Color.parseColor("#7D8590"));
        keyInput.setSingleLine(true);
        keyInput.setPadding(32, 30, 32, 30);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(Color.parseColor("#161B22"));
        inputBg.setCornerRadius(18f);
        inputBg.setStroke(2, Color.parseColor("#30363D"));
        keyInput.setBackground(inputBg);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedKey = prefs.getString(KEY_SAVED, "");
        if (!savedKey.isEmpty()) {
            keyInput.setText(savedKey);
        }
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        keyInput.setLayoutParams(inputParams);
        root.addView(keyInput);

        // OK Button
        okButton = new Button(this);
        okButton.setText("OK");
        okButton.setTextColor(Color.WHITE);
        okButton.setTextSize(16f);
        okButton.setTypeface(Typeface.DEFAULT_BOLD);
        okButton.setPadding(0, 28, 0, 28);
        GradientDrawable okBg = new GradientDrawable();
        okBg.setColor(Color.parseColor("#1F6FEB"));
        okBg.setCornerRadius(18f);
        okButton.setBackground(okBg);

        LinearLayout.LayoutParams okParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        okParams.topMargin = 22;
        okButton.setLayoutParams(okParams);
        root.addView(okButton);

        statusText = new TextView(this);
        statusText.setText("की डालें और OK दबाएँ");
        statusText.setTextColor(Color.parseColor("#C9D1D9"));
        statusText.setTextSize(13f);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 20, 0, 36);
        root.addView(statusText);

        // Bottom Login / Support Options (no logo icons inside entries)
        TextView altLabel = new TextView(this);
        altLabel.setText("Login / Connect With");
        altLabel.setTextColor(Color.parseColor("#8B949E"));
        altLabel.setTextSize(13f);
        altLabel.setGravity(Gravity.CENTER);
        altLabel.setPadding(0, 8, 0, 16);
        root.addView(altLabel);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        grid.setLayoutParams(gridParams);

        addOptionButton(grid, "Facebook", "#1877F2", "https://www.facebook.com");
        addOptionButton(grid, "Twitter", "#1DA1F2", "https://x.com");
        addOptionButton(grid, "Google", "#374151", "https://accounts.google.com");
        addOptionButton(grid, "WhatsApp", "#16A34A", "https://whatsapp.com");

        root.addView(grid);
        setContentView(scroll);

        okButton.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim();
            if (key.isEmpty()) {
                Toast.makeText(this, "कृपया की (Key) डालें", Toast.LENGTH_SHORT).show();
                return;
            }
            verifyKeyAsync(key);
        });
    }

    private void addOptionButton(GridLayout grid, String title, String hexColor, String url) {
        Button btn = new Button(this);
        btn.setText(title);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(14f);
        btn.setAllCaps(false);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(16f);
        btn.setBackground(bg);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(10, 10, 10, 10);
        btn.setLayoutParams(params);

        btn.setOnClickListener(v -> {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(this, title + " लिंक नहीं खुल सका", Toast.LENGTH_SHORT).show();
            }
        });

        grid.addView(btn);
    }

    private void verifyKeyAsync(String key) {
        okButton.setEnabled(false);
        statusText.setText("सर्वर से जाँच हो रही है...");

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(API_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "key=" + URLEncoder.encode(key, "UTF-8")
                        + "&loader=" + URLEncoder.encode(LOADER_NAME, "UTF-8");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postData.getBytes("UTF-8"));
                    os.flush();
                }

                int code = conn.getResponseCode();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        code >= 200 && code < 400 ? conn.getInputStream() : conn.getErrorStream()
                ));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String body = response.toString().trim();
                boolean valid = false;
                String msg = body;

                try {
                    JSONObject json = new JSONObject(body);
                    valid = code == 200 && json.optBoolean("status", false);
                    msg = json.optString("message", valid ? "लॉगिन सफल!" : "अमान्य की");
                } catch (Exception ignored) {
                    valid = false;
                }

                final boolean isValid = valid;
                final String finalMsg = msg.isEmpty() ? "अमान्य की / रिस्पॉन्स खाली है" : msg;

                runOnUiThread(() -> {
                    okButton.setEnabled(true);
                    if (isValid) {
                        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                                .edit()
                                .putString(KEY_SAVED, key)
                                .apply();
                        statusText.setText("लॉगिन सफल!");
                        onLoginSuccess(key);
                    } else {
                        statusText.setText(finalMsg);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    okButton.setEnabled(true);
                    statusText.setText("कनेक्शन एरर: " + e.getMessage());
                });
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void onLoginSuccess(String key) {
        Toast.makeText(this, "BGMI Key verified", Toast.LENGTH_SHORT).show();
    }

    private void showError(Throwable throwable) {
        ScrollView scroll = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setPadding(40, 100, 40, 40);
        tv.setTextColor(Color.WHITE);
        tv.setBackgroundColor(Color.BLACK);
        tv.setText(throwable.toString());
        scroll.addView(tv);
        setContentView(scroll);
    }
}
