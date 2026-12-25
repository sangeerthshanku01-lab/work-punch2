package com.example.workpunch;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.widget.*;
import android.view.*;
import android.content.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    TextView clock, worked, overtime, status, punchInfo;
    Button punchIn, punchOut;
    Handler handler = new Handler();
    SharedPreferences prefs;

    String today() {
        return new SimpleDateFormat("yyyy-MM-dd",
            Locale.getDefault()).format(new Date());
    }

    String format(long ms) {
        long m = Math.max(0, ms / 60000);
        return String.format(Locale.getDefault(),
            "%02d:%02d", m / 60, m % 60);
    }

    long start() {
        return prefs.getLong(today() + "_in", 0);
    }

    long end() {
        return prefs.getLong(today() + "_out", 0);
    }

    long duration() {
        if (start() == 0) return 0;
        return Math.max(0, (end() == 0 ?
            System.currentTimeMillis() : end()) - start());
    }

    void refresh() {
        long d = duration();
        long ot = Math.max(0, d - 9 * 60 * 60 * 1000L);

        clock.setText(new SimpleDateFormat(
            "hh:mm:ss a", Locale.getDefault()).format(new Date()));

        worked.setText("WORKED: " + format(d));
        overtime.setText("OVERTIME: " + format(ot));

        status.setText(start() == 0 ? "READY TO PUNCH IN" :
            end() == 0 ? "YOU ARE WORKING" : "WORK COMPLETED");

        punchInfo.setText("IN: " + (start() == 0 ? "--" :
            new Date(start()).toString()) +
            "\nOUT: " + (end() == 0 ? "--" :
            new Date(end()).toString()));

        punchIn.setEnabled(start() == 0);
        punchOut.setEnabled(start() != 0 && end() == 0);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences("WorkPunch", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 45, 35, 35);
        layout.setBackgroundColor(0xFF101B2B);

        clock = new TextView(this);
        clock.setTextColor(-1);
        clock.setTextSize(32);
        clock.setGravity(Gravity.CENTER);

        TextView title = new TextView(this);
        title.setText("WORK PUNCH");
        title.setTextColor(0xFF20B77A);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextColor(-1);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);

        worked = new TextView(this);
        worked.setTextColor(-1);
        worked.setTextSize(22);

        overtime = new TextView(this);
        overtime.setTextColor(0xFF20B77A);
        overtime.setTextSize(22);

        punchInfo = new TextView(this);
        punchInfo.setTextColor(-1);
        punchInfo.setTextSize(14);

        punchIn = new Button(this);
        punchIn.setText("PUNCH IN");

        punchOut = new Button(this);
        punchOut.setText("PUNCH OUT");

        layout.addView(title);
        layout.addView(clock);
        layout.addView(status);
        layout.addView(worked);
        layout.addView(overtime);
        layout.addView(punchIn);
        layout.addView(punchOut);
        layout.addView(punchInfo);

        setContentView(layout);

        punchIn.setOnClickListener(v -> {
            prefs.edit().putLong(today() + "_in",
                System.currentTimeMillis()).apply();
            refresh();
        });

        punchOut.setOnClickListener(v -> {
            prefs.edit().putLong(today() + "_out",
                System.currentTimeMillis()).apply();
            refresh();
        });

        handler.post(new Runnable() {
            public void run() {
                refresh();
                handler.postDelayed(this, 1000);
            }
        });
    }
}