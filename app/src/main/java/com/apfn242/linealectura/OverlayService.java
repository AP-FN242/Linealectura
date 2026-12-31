package com.apfn242.linealectura;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private FrameLayout contenedor;
    private WindowManager.LayoutParams params;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (contenedor != null) {
            return START_STICKY;
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        int color = getSharedPreferences("config", MODE_PRIVATE)
            .getInt("color", Color.RED);

        contenedor = new FrameLayout(this);

        View linea = new View(this);
        linea.setBackgroundColor(color);
        FrameLayout.LayoutParams lineaParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, 6);
        lineaParams.gravity = Gravity.CENTER_VERTICAL;
        contenedor.addView(linea, lineaParams);

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            80,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 600;

        contenedor.setOnTouchListener(new View.OnTouchListener() {
            private int inicioY;
            private float toqueY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        inicioY = params.y;
                        toqueY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.y = inicioY + (int) (event.getRawY() - toqueY);
                        windowManager.updateViewLayout(contenedor, params);
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(contenedor, params);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (contenedor != null) {
            windowManager.removeView(contenedor);
            contenedor = null;
        }
    }
}
