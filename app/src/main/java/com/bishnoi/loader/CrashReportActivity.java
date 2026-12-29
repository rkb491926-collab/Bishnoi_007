package com.bishnoi.loader;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

public class CrashReportActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String log = getIntent().getStringExtra("error_log");
        if (log == null) {
            log = "No stack trace captured.";
        }

        ScrollView sv = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setPadding(24, 24, 24, 24);
        tv.setTextSize(13f);
        tv.setTextIsSelectable(true);
        tv.setText("ERROR REPORT:\n\n" + log);
        sv.addView(tv);
        setContentView(sv);
    }
}
