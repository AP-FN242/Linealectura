package com.apfn242.linealectura;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);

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

        int[] colores = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.MAGENTA, Color.BLACK};
        String[] nombres = {"Rojo", "Verde", "Azul", "Amarillo", "Morado", "Negro"};

        for (int i = 0; i < colores.length; i++) {
            final int color = colores[i];
            Button b = new Button(this);
            b.setText("Color: " + nombres[i]);
            b.setOnClickListener(v -> {
                getSharedPreferences("config", MODE_PRIVATE)
                    .edit().putInt("color", color).apply();
                Toast.makeText(this, "Color guardado", Toast.LENGTH_SHORT).show();
            });
            layout.addView(b);
        }

        Button iniciar = new Button(this);
        iniciar.setText("2. Mostrar linea");
        iniciar.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Primero da el permiso", Toast.LENGTH_LONG).show();
                return;
            }
            startService(new Intent(this, OverlayService.class));
        });
        layout.addView(iniciar);

        Button detener = new Button(this);
        detener.setText("Ocultar linea");
        detener.setOnClickListener(v ->
            stopService(new Intent(this, OverlayService.class)));
        layout.addView(detener);

        setContentView(layout);
    }
}
