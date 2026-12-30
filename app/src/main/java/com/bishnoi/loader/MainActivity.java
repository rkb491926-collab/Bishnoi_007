package com.bishnoi.loader;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import java.io.PrintWriter;
import java.io.StringWriter;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final Thread.UncaughtExceptionHandler defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            String errorText = sw.toString();

            try {
                Intent intent = new Intent(MainActivity.this, CrashReportActivity.class);
                intent.putExtra("error_log", errorText);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } catch (Exception ignored) {
                if (defaultHandler != null) {
                    defaultHandler.uncaughtException(thread, throwable);
                    return;
                }
            }
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
        });

        TextView tv = new TextView(this);
        tv.setPadding(24, 24, 24, 24);
        tv.setTextSize(18f);
        tv.setText("Bishnoi Loader OK");
        setContentView(tv);
    }
}
