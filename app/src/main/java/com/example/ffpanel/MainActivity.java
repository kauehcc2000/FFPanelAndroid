package com.example.ffpanel;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private int activePointers = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);
        layout.setBackgroundColor(Color.rgb(18,18,18));

        TextView title = new TextView(this);
        title.setText("FF PANEL");
        title.setTextColor(Color.rgb(244,67,54));
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setTextColor(Color.WHITE);
        info.setTextSize(15);
        info.setPadding(0, 24, 0, 24);
        info.setText("Painel visual de apoio. O gesto de três dedos é detectado somente nesta tela.\n\nPara exibir sobre outros aplicativos, conceda a permissão de sobreposição.");
        layout.addView(info);

        Button permission = new Button(this);
        permission.setText("Permitir / iniciar painel flutuante");
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else {
                startService(new Intent(this, OverlayService.class));
            }
        });
        layout.addView(permission);

        TextView gesture = new TextView(this);
        gesture.setTextColor(Color.LTGRAY);
        gesture.setTextSize(14);
        gesture.setPadding(0, 28, 0, 0);
        gesture.setText("Teste: toque nesta área com três dedos ao mesmo tempo.");
        gesture.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_POINTER_DOWN:
                    activePointers = event.getPointerCount();
                    if (activePointers >= 3) {
                        gesture.setText("Gesto de três dedos detectado!");
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_POINTER_UP:
                    activePointers = Math.max(0, event.getPointerCount() - 1);
                    break;
            }
            return true;
        });
        layout.addView(gesture);
        setContentView(layout);
    }
}
