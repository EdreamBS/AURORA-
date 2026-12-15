package com.aurora.assistant;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.os.Handler;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(12, 8, 28));
        getWindow().setNavigationBarColor(Color.rgb(12, 8, 28));

        mostrarCarga();

        handler.postDelayed(this::mostrarMenu, 3000);
    }

    private void mostrarCarga() {
        LinearLayout carga = new LinearLayout(this);
        carga.setOrientation(LinearLayout.VERTICAL);
        carga.setGravity(Gravity.CENTER);
        carga.setBackgroundColor(Color.rgb(12, 8, 28));

        TextView orb = new TextView(this);
        orb.setText("✦");
        orb.setTextSize(100);
        orb.setTextColor(Color.rgb(175, 120, 255));
        orb.setGravity(Gravity.CENTER);

        TextView nombre = new TextView(this);
        nombre.setText("A U R O R A");
        nombre.setTextSize(30);
        nombre.setTextColor(Color.WHITE);
        nombre.setTypeface(Typeface.DEFAULT_BOLD);
        nombre.setGravity(Gravity.CENTER);

        TextView estado = new TextView(this);
        estado.setText("Iniciando...");
        estado.setTextSize(15);
        estado.setTextColor(Color.LTGRAY);
        estado.setGravity(Gravity.CENTER);

        carga.addView(orb);
        carga.addView(nombre);
        carga.addView(estado);

        setContentView(carga);
    }

    private void mostrarMenu() {
        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setGravity(Gravity.CENTER);
        menu.setPadding(25, 25, 25, 25);
        menu.setBackgroundColor(Color.rgb(15, 10, 35));

        TextView titulo = new TextView(this);
        titulo.setText("AURORA");
        titulo.setTextSize(32);
        titulo.setTextColor(Color.rgb(190, 140, 255));
        titulo.setTypeface(Typeface.DEFAULT_BOLD);
        titulo.setGravity(Gravity.CENTER);

        TextView saludo = new TextView(this);
        saludo.setText("Hola, ¿qué hacemos hoy?");
        saludo.setTextSize(20);
        saludo.setTextColor(Color.WHITE);
        saludo.setGravity(Gravity.CENTER);

        TextView orbe = new TextView(this);
        orbe.setText("✦");
        orbe.setTextSize(85);
        orbe.setTextColor(Color.rgb(175, 120, 255));
        orbe.setGravity(Gravity.CENTER);

        TextView chat = new TextView(this);
        chat.setText("💬  Conversar");
        chat.setTextSize(19);
        chat.setTextColor(Color.WHITE);
        chat.setGravity(Gravity.CENTER);
        chat.setPadding(20, 25, 20, 25);

        menu.addView(titulo);
        menu.addView(orbe);
        menu.addView(saludo);
        menu.addView(chat);
chat.setOnClickListener(v -> {
    android.widget.Toast.makeText(
        MainActivity.this,
        "Botón detectado",
        android.widget.Toast.LENGTH_SHORT
    ).show();

    Intent intent = new Intent(MainActivity.this, ChatActivity.class);
    startActivity(intent);
});

        setContentView(menu);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
