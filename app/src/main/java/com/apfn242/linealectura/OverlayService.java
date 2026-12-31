package com.apfn242.linealectura;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private FrameLayout contenedor;
    private WindowManager.LayoutParams params;
    private SharedPreferences prefs;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        prefs = getSharedPreferences("config", MODE_PRIVATE);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        if (contenedor != null) {
            windowManager.removeView(contenedor);
            contenedor = null;
        }

        int color = prefs.getInt("color", Color.RED);
        int grosor = prefs.getInt("grosor", 6);
        int opacidad = prefs.getInt("opacidad", 100);
        int posicionY = prefs.getInt("posicionY", 600);

        contenedor = new FrameLayout(this);

        View linea = new View(this);
        linea.setBackgroundColor(color);
        linea.setAlpha(opacidad / 100f);
        FrameLayout.LayoutParams lineaParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, grosor);
        lineaParams.gravity = Gravity.CENTER_VERTICAL;
        contenedor.addView(linea, lineaParams);

        TextView cerrar = new TextView(this);
        cerrar.setText("  ✕  ");
        cerrar.setTextColor(Color.WHITE);
        cerrar.setTextSize(18);
        cerrar.setBackgroundColor(Color.argb(160, 0, 0, 0));
        FrameLayout.LayoutParams cerrarParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT);
        cerrarParams.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        contenedor.addView(cerrar, cerrarParams);
        cerrar.setOnClickListener(v -> stopSelf());

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            90,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = posicionY;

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
                    case MotionEvent.ACTION_UP:
                        prefs.edit().putInt("posicionY", params.y).apply();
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
            prefs.edit().putInt("posicionY", params.y).apply();
            windowManager.removeView(contenedor);
            contenedor = null;
        }
    }
}
