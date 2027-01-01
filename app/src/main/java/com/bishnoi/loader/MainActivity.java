package com.bishnoi.loader;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private static final String URL_VERIFY = "https://bishnoi-reseller-panel.rkb491926.workers.dev/api/verify";
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#090D16"));
        root.setPadding(48, 80, 48, 48);

        TextView title = new TextView(this);
        title.setText("BiSHNOi LOADER");
        title.setTextColor(Color.parseColor("#FFD54F"));
        title.setTextSize(24);
        root.addView(title);

        EditText etKey = new EditText(this);
        etKey.setHint("License Key");
        etKey.setTextColor(Color.WHITE);
        etKey.setHintTextColor(Color.GRAY);
        etKey.setText(getSharedPreferences("bsh", MODE_PRIVATE).getString("k", ""));
        root.addView(etKey);

        Button btnLogin = new Button(this);
        btnLogin.setText("LOGIN");
        root.addView(btnLogin);

        TextView tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor("#FCA5A5"));
        tvStatus.setPadding(0, 20, 0, 20);
        root.addView(tvStatus);

        LinearLayout dash = new LinearLayout(this);
        dash.setOrientation(LinearLayout.VERTICAL);
        dash.setVisibility(View.GONE);
        TextView tvInfo = new TextView(this);
        tvInfo.setTextColor(Color.parseColor("#38BDF8"));
        Button btnBgmi = new Button(this);
        btnBgmi.setText("OPEN BGMI");
        Button btnOut = new Button(this);
        btnOut.setText("LOGOUT");
        dash.addView(tvInfo); dash.addView(btnBgmi); dash.addView(btnOut);
        root.addView(dash);
        setContentView(root);

        btnLogin.setOnClickListener(v -> {
            String k = etKey.getText().toString().trim();
            if (k.isEmpty()) { tvStatus.setText("Key डालें"); return; }
            btnLogin.setEnabled(false); tvStatus.setText("Checking...");
            String dev = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            new Thread(() -> {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(URL_VERIFY).openConnection();
                    c.setRequestMethod("POST");
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setDoOutput(true);
                    try (OutputStream os = c.getOutputStream()) {
                        os.write(new JSONObject().put("key", k).put("deviceId", dev).toString().getBytes(StandardCharsets.UTF_8));
                    }
                    InputStream is = c.getResponseCode() < 300 ? c.getInputStream() : c.getErrorStream();
                    String txt = new BufferedReader(new InputStreamReader(is)).lines().reduce("", (a, s) -> a + s);
                    JSONObject r = new JSONObject(txt.isEmpty() ? "{}" : txt);
                    runOnUiThread(() -> {
                        btnLogin.setEnabled(true);
                        if (r.optBoolean("ok")) {
                            getSharedPreferences("bsh", MODE_PRIVATE).edit().putString("k", k).apply();
                            tvInfo.setText("BGMI | " + r.optString("validity", "ACTIVE") + " | Devices: " + r.optInt("devicesCount", 1) + "/" + r.optInt("maxDevices", 1));
                            etKey.setVisibility(View.GONE); btnLogin.setVisibility(View.GONE); tvStatus.setText(""); dash.setVisibility(View.VISIBLE);
                        } else {
                            tvStatus.setText(r.optString("error", "Failed") + " (Max: " + r.optInt("maxDevices", 1) + ")");
                        }
                    });
                } catch (Exception e) { runOnUiThread(() -> { btnLogin.setEnabled(true); tvStatus.setText(e.getMessage()); }); }
            }).start();
        });
        btnBgmi.setOnClickListener(v -> { Intent i = getPackageManager().getLaunchIntentForPackage("com.pubg.imobile"); if (i != null) startActivity(i); else Toast.makeText(this, "BGMI नहीं मिला", Toast.LENGTH_SHORT).show(); });
        btnOut.setOnClickListener(v -> { dash.setVisibility(View.GONE); etKey.setVisibility(View.VISIBLE); btnLogin.setVisibility(View.VISIBLE); });
    }
}
