package com.bishnoi.loader;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("Bishnoi Loader Ready");
        tv.setTextSize(22f);
        tv.setPadding(40, 100, 40, 40);
        setContentView(tv);
    }
}
