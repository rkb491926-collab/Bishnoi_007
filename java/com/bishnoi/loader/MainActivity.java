package com.bishnoi.loader;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "bishnoi_auth";
    private static final String KEY_SAVED = "license_key";
    // ज़रूरत पड़ने पर अपने पैनल की सही API फ़ाइल का नाम (जैसे verify.php या login.php) बदलें
    private static final String API_URL = "https://bishnoipanel.ct.ws/verify.php";
    private static final String LOADER_NAME = "JALBA";

    private EditText keyInput;
    private Button okButton;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
                runOnUiThread(() -> showError(throwable)));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(48, 80, 48, 80);
        root.setBackgroundColor(Color.parseColor("#111318"));

        TextView title = new TextView(this);
        title.setText("Bishnoi Loader Login");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setPadding(0, 0, 0, 24);
        root.addView(title);

        keyInput = new EditText(this);
        keyInput.setHint("Enter License Key");
        keyInput.setTextColor(Color.WHITE);
        keyInput.setHintTextColor(Color.parseColor("#9AA4B2"));
        keyInput.setBackgroundColor(Color.parseColor("#1E2430"));
        keyInput.setPadding(32, 28, 32, 28);
        keyInput.setSingleLine(true);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedKey = prefs.getString(KEY_SAVED, "");
        if (!savedKey.isEmpty()) {
            keyInput.setText(savedKey);
        }
        root.addView(keyInput);

        okButton = new Button(this);
        okButton.setText("OK");
        okButton.setTextColor(Color.WHITE);
        okButton.setBackgroundColor(Color.parseColor("#1F6FEB"));
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.topMargin = 28;
        okButton.setLayoutParams(btnParams);
        root.addView(okButton);

        statusText = new TextView(this);
        statusText.setText("की डालें और OK दबाएँ");
        statusText.setTextColor(Color.parseColor("#C9D1D9"));
        statusText.setTextSize(14f);
        statusText.setPadding(0, 28, 0, 0);
        root.addView(statusText);

        setContentView(root);

        okButton.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim();
            if (key.isEmpty()) {
                Toast.makeText(this, "कृपया की (Key) डालें", Toast.LENGTH_SHORT).show();
                return;
            }
            verifyKeyAsync(key);
        });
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
                boolean valid = body.toLowerCase().contains("success")
                        || body.toLowerCase().contains("valid")
                        || body.contains("\"status\":true");

                runOnUiThread(() -> {
                    okButton.setEnabled(true);
                    if (valid) {
                        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                                .edit()
                                .putString(KEY_SAVED, key)
                                .apply();
                        statusText.setText("लॉगिन सफल!");
                        onLoginSuccess(key);
                    } else {
                        statusText.setText(body.isEmpty() ? "अमान्य की / रिस्पॉन्स खाली है" : body);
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
        Toast.makeText(this, "Key verified", Toast.LENGTH_SHORT).show();
        // यहाँ अपने लोडर की अगली Activity या फ़ंक्शन खोलें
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
