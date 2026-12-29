package com.bishnoi.loader;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.PrintWriter;
import java.io.StringWriter;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            final String errText = sw.toString();

            runOnUiThread(() -> {
                ScrollView sv = new ScrollView(this);
                TextView tv = new TextView(this);
                tv.setPadding(24, 24, 24, 24);
                tv.setTextSize(13f);
                tv.setTextIsSelectable(true);
                tv.setText("CRASH:\n" + errText);
                sv.addView(tv);
                setContentView(sv);
            });
        });

        TextView tv = new TextView(this);
        tv.setPadding(24, 24, 24, 24);
        tv.setTextSize(18f);
        tv.setText("Bishnoi Loader OK (Crash Catcher Active)");
        setContentView(tv);
    }
}
