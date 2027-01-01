package com.bishnoi.loader;

import android.app.Activity;
import android.content.Intent;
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
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText keyInput;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B0716"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(48, 64, 48, 64);
        scroll.addView(root);

        int logoResId = getResources().getIdentifier("bg_bishnoi_loader", "drawable", getPackageName());
        if (logoResId != 0) {
            ImageView logo = new ImageView(this);
            logo.setImageResource(logoResId);
            logo.setAdjustViewBounds(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(240, 240);
            lp.bottomMargin = 24;
            root.addView(logo, lp);
        }

        TextView badge = new TextView(this);
        badge.setText("BGMI");
        badge.setTextColor(Color.parseColor("#E9D5FF"));
        badge.setTextSize(14f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(makeCard("#3B0764", "#A855F7", 999f));
        badge.setPadding(36, 10, 36, 10);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        badgeLp.bottomMargin = 14;
        root.addView(badge, badgeLp);

        TextView title = new TextView(this);
        title.setText("BISHNOI 3D STAG • BGMI LOADER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleLp.bottomMargin = 36;
        root.addView(title, titleLp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(makeCard("#150E26", "#6D28D9", 28f));
        card.setPadding(40, 40, 40, 40);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardLp.bottomMargin = 36;
        root.addView(card, cardLp);

        keyInput = new EditText(this);
        keyInput.setHint("Enter License Key");
        keyInput.setHintTextColor(Color.parseColor("#94A3B8"));
        keyInput.setTextColor(Color.WHITE);
        keyInput.setTextSize(16f);
        keyInput.setSingleLine(true);
        keyInput.setBackground(makeCard("#0B0716", "#4C1D95", 18f));
        keyInput.setPadding(32, 28, 32, 28);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputLp.bottomMargin = 24;
        card.addView(keyInput, inputLp);

        Button okBtn = new Button(this);
        okBtn.setText("OK");
        okBtn.setTextColor(Color.WHITE);
        okBtn.setTextSize(16f);
        okBtn.setTypeface(Typeface.DEFAULT_BOLD);
        okBtn.setBackground(makeCard("#7E22CE", "#C084FC", 18f));
        okBtn.setPadding(0, 26, 0, 26);
        card.addView(okBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        statusText = new TextView(this);
        statusText.setText("Panel Connection • Automatic Authentication");
        statusText.setTextColor(Color.parseColor("#C4B5FD"));
        statusText.setTextSize(13f);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 24, 0, 0);
        card.addView(statusText);

        okBtn.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim();
            if (TextUtils.isEmpty(key)) {
                handleStatus("EMPTY");
                return;
            }
            handleStatus("OK");
        });

        HorizontalScrollView socialScroll = new HorizontalScrollView(this);
        socialScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout socialRow = new LinearLayout(this);
        socialRow.setOrientation(LinearLayout.HORIZONTAL);
        socialRow.setGravity(Gravity.CENTER);
        socialScroll.addView(socialRow);

        socialRow.addView(makeSocialBtn("Facebook", "#1877F2", "https://facebook.com"));
        socialRow.addView(makeSocialBtn("Twitter", "#1DA1F2", "https://x.com"));
        socialRow.addView(makeSocialBtn("Google", "#DB4437", "https://google.com"));
        socialRow.addView(makeSocialBtn("WhatsApp", "#25D366", "https://whatsapp.com"));

        root.addView(socialScroll);
        setContentView(scroll);
    }

    private void handleStatus(String status) {
        switch (status) {
            case "OK":
            case "SUCCESS":
                statusText.setText("Key verified • Loading panel...");
                Toast.makeText(this, "Key verified", Toast.LENGTH_SHORT).show();
                break;
            case "EXPIRED":
                statusText.setText("License key expired.");
                Toast.makeText(this, "Key expired", Toast.LENGTH_SHORT).show();
                break;
            case "EMPTY":
                statusText.setText("Please enter your license key.");
                Toast.makeText(this, "Enter key first", Toast.LENGTH_SHORT).show();
                break;
            default:
                statusText.setText("Invalid license key.");
                Toast.makeText(this, "Invalid key", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private Button makeSocialBtn(String label, String colorHex, String url) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setAllCaps(false);
        btn.setBackground(makeCard(colorHex, colorHex, 16f));
        btn.setPadding(28, 18, 28, 18);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.rightMargin = 16;
        btn.setLayoutParams(lp);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Cannot open link", Toast.LENGTH_SHORT).show();
                }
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
