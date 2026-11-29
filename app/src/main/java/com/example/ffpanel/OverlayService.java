package com.example.ffpanel;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.View;

public class OverlayService extends Service {
    private WindowManager wm;
    private View bubble;
    private View panel;

    @Override public void onCreate() {
        super.onCreate();
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        TextView button = new TextView(this);
        button.setText("FF");
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundColor(Color.rgb(190,30,30));
        button.setOnClickListener(v -> togglePanel());
        bubble = button;

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            dp(52), dp(52), type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        wm.addView(bubble, p);
    }

    private void togglePanel() {
        if (panel != null) {
            wm.removeView(panel); panel = null; return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        box.setBackgroundColor(Color.rgb(22,22,22));

        TextView heading = new TextView(this);
        heading.setText("FREE FIRE PANEL");
        heading.setTextColor(Color.rgb(255,70,70));
        heading.setTextSize(18);
        box.addView(heading);

        String[] rows = {"Sensibilidade (referência)","HUD personalizado","Fechar painel"};
        for (String row : rows) {
            TextView item = new TextView(this);
            item.setText(row);
            item.setTextColor(Color.WHITE);
            item.setTextSize(15);
            item.setPadding(0, dp(12), 0, dp(12));
            item.setOnClickListener(v -> {
                if (row.equals("Fechar painel")) togglePanel();
            });
            box.addView(item);
        }

        panel = box;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            dp(230), WindowManager.LayoutParams.WRAP_CONTENT,
            Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                                       : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.CENTER;
        wm.addView(panel, p);
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onDestroy() {
        if (wm != null) {
            if (panel != null) wm.removeView(panel);
            if (bubble != null) wm.removeView(bubble);
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
