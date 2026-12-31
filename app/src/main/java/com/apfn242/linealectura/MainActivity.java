package com.apfn242.linealectura;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("config", MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(60, 60, 60, 60);
        scroll.addView(layout);

        TextView titulo = new TextView(this);
        titulo.setText("Linea de lectura");
        titulo.setTextSize(26);
        titulo.setGravity(Gravity.CENTER);
        layout.addView(titulo);

        Button permiso = new Button(this);
        permiso.setText("1. Dar permiso para sobreponer");
        permiso.setOnClickListener(v -> {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });
        layout.addView(permiso);

        TextView txtColor = new TextView(this);
        txtColor.setText("\nColor");
        txtColor.setTextSize(18);
        layout.addView(txtColor);

        int[] colores = {
            Color.RED, Color.rgb(255,128,0), Color.YELLOW,
            Color.GREEN, Color.CYAN, Color.BLUE,
            Color.MAGENTA, Color.rgb(255,105,180),
            Color.WHITE, Color.BLACK
        };
        String[] nombres = {
            "Rojo","Naranja","Amarillo","Verde","Celeste",
            "Azul","Morado","Rosado","Blanco","Negro"
        };

        for (int i = 0; i < colores.length; i++) {
            final int color = colores[i];
            Button b = new Button(this);
            b.setText(nombres[i]);
            b.setOnClickListener(v -> {
                prefs.edit().putInt("color", color).apply();
                Toast.makeText(this, "Color guardado", Toast.LENGTH_SHORT).show();
            });
            layout.addView(b);
        }

        TextView txtPersonalizado = new TextView(this);
        txtPersonalizado.setText("\nColor personalizado");
        txtPersonalizado.setTextSize(18);
        layout.addView(txtPersonalizado);

        SeekBar barraColor = new SeekBar(this);
        barraColor.setMax(360);
        barraColor.setProgress(0);
        barraColor.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progreso, boolean usuario) {
                if (usuario) {
                    int color = Color.HSVToColor(new float[]{progreso, 1f, 1f});
                    prefs.edit().putInt("color", color).apply();
                }
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                Toast.makeText(MainActivity.this, "Color guardado", Toast.LENGTH_SHORT).show();
            }
        });
        layout.addView(barraColor);

        TextView txtGrosor = new TextView(this);
        txtGrosor.setText("\nGrosor: " + prefs.getInt("grosor", 6));
        txtGrosor.setTextSize(18);
        layout.addView(txtGrosor);

        SeekBar barraGrosor = new SeekBar(this);
        barraGrosor.setMax(28);
        barraGrosor.setProgress(prefs.getInt("grosor", 6) - 2);
        barraGrosor.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progreso, boolean usuario) {
                int grosor = progreso + 2;
                prefs.edit().putInt("grosor", grosor).apply();
                txtGrosor.setText("\nGrosor: " + grosor);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        layout.addView(barraGrosor);

        TextView txtOpacidad = new TextView(this);
        txtOpacidad.setText("\nTransparencia: " + prefs.getInt("opacidad", 100) + "%");
        txtOpacidad.setTextSize(18);
        layout.addView(txtOpacidad);

        SeekBar barraOpacidad = new SeekBar(this);
        barraOpacidad.setMax(80);
        barraOpacidad.setProgress(prefs.getInt("opacidad", 100) - 20);
        barraOpacidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progreso, boolean usuario) {
                int opacidad = progreso + 20;
                prefs.edit().putInt("opacidad", opacidad).apply();
                txtOpacidad.setText("\nTransparencia: " + opacidad + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        layout.addView(barraOpacidad);

        Button iniciar = new Button(this);
        iniciar.setText("2. Mostrar linea");
        iniciar.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Primero da el permiso", Toast.LENGTH_LONG).show();
                return;
            }
            stopService(new Intent(this, OverlayService.class));
            startService(new Intent(this, OverlayService.class));
        });
        layout.addView(iniciar);

        Button detener = new Button(this);
        detener.setText("Ocultar linea");
        detener.setOnClickListener(v ->
            stopService(new Intent(this, OverlayService.class)));
        layout.addView(detener);

        setContentView(scroll);
    }
}
