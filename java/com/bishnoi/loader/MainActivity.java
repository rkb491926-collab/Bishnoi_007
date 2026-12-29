package com.bishnoi.loader;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            runOnUiThread(() -> showError(throwable));
        });

        try {
            TextView tv = new TextView(this);
            tv.setPadding(40, 100, 40, 40);
            tv.setTextSize(22f);
            tv.setText("Bishnoi Loader Ready");
            setContentView(tv);
        } catch (Throwable e) {
            showError(e);
        }
    }

    private void showError(Throwable e) {
        ScrollView sv = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setPadding(40, 100, 40, 40);
        tv.setTextSize(16f);
        tv.setText("Crash caught:\n" + e.toString());
        sv.addView(tv);
        setContentView(sv);
    }
}
