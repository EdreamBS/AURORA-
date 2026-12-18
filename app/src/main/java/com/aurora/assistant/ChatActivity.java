package com.aurora.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends Activity {

    private LinearLayout mensajes;
    private ScrollView scroll;
    private EditText entrada;
    private Button botonEnviar;

    private AuroraBrain cerebro;
    private AuroraMemory memoria;

    private final ExecutorService ejecutor =
            Executors.newSingleThreadExecutor();

    private int fondo = Color.rgb(12, 8, 28);
    private int morado = Color.rgb(175, 120, 255);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        memoria = new AuroraMemory(this);
        cerebro = new AuroraBrain(memoria);

        getWindow().setStatusBarColor(fondo);
        getWindow().setNavigationBarColor(fondo);

        LinearLayout principal = new LinearLayout(this);
        principal.setOrientation(LinearLayout.VERTICAL);
        principal.setPadding(18, 15, 18, 12);
        principal.setBackgroundColor(fondo);

        TextView titulo = new TextView(this);
        titulo.setText("A U R O R A");
        titulo.setTextSize(25);
        titulo.setTextColor(morado);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setGravity(Gravity.CENTER);
        titulo.setPadding(10, 12, 10, 18);

        TextView estado = new TextView(this);
        estado.setText("● En línea · Inteligencia local");
        estado.setTextSize(12);
        estado.setTextColor(Color.rgb(170, 160, 190));
        estado.setGravity(Gravity.CENTER);

        mensajes = new LinearLayout(this);
        mensajes.setOrientation(LinearLayout.VERTICAL);
        mensajes.setPadding(5, 15, 5, 15);

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(mensajes);

        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setPadding(0, 10, 0, 5);

        entrada = new EditText(this);
        entrada.setSingleLine(true);
        entrada.setTextSize(15);
        entrada.setTextColor(Color.WHITE);
        entrada.setHintTextColor(Color.GRAY);
        entrada.setHint("Escribe un mensaje...");
        entrada.setPadding(15, 12, 15, 12);
        entrada.setBackground(crearFondo(
                Color.rgb(30, 22, 52), 25
        ));

        botonEnviar = new Button(this);
        botonEnviar.setText("Enviar");
        botonEnviar.setTextColor(Color.WHITE);
        botonEnviar.setTextSize(13);
        botonEnviar.setAllCaps(false);
        botonEnviar.setBackground(crearFondo(morado, 25));

        barra.addView(entrada,
                new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout.LayoutParams botonParams =
                new LinearLayout.LayoutParams(-2, -2);

        botonParams.setMargins(8, 0, 0, 0);
        barra.addView(botonEnviar, botonParams);

        principal.addView(titulo);
        principal.addView(estado);

        principal.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        principal.addView(barra);

        setContentView(principal);

        agregarMensaje(
                "Aurora",
                "¡Hola! Soy Aurora. ¿En qué puedo ayudarte?",
                false
        );

        botonEnviar.setOnClickListener(v -> enviarMensaje());

        entrada.setOnEditorActionListener((v, actionId, event) -> {
            enviarMensaje();
            return true;
        });
    }

    private GradientDrawable crearFondo(int color, int radio) {
        GradientDrawable forma = new GradientDrawable();
        forma.setColor(color);
        forma.setCornerRadius(radio);
        return forma;
    }

    private void enviarMensaje() {

        String texto = entrada.getText().toString().trim();

        if (texto.isEmpty()) return;

        entrada.setText("");
        botonEnviar.setEnabled(false);

        agregarMensaje("Tú", texto, true);
        memoria.guardar("Tú: " + texto);

        ocultarTeclado();

        ejecutor.execute(() -> {

            String respuesta;

            try {
                respuesta = cerebro.responder(texto);
            } catch (Exception e) {
                respuesta = "Ocurrió un error al procesar tu mensaje.";
            }

            final String resultado = respuesta;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) return;

                agregarMensaje("Aurora", resultado, false);
                memoria.guardar("Aurora: " + resultado);

                botonEnviar.setEnabled(true);
            });
        });
    }

    private void ocultarTeclado() {

        InputMethodManager teclado =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE
                );

        if (teclado != null) {
            teclado.hideSoftInputFromWindow(
                    entrada.getWindowToken(), 0
            );
        }
    }

    private void agregarMensaje(
            String autor,
            String texto,
            boolean usuario) {

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        contenedor.setPadding(13, 10, 13, 10);

        contenedor.setBackground(crearFondo(
                usuario
                        ? Color.rgb(66, 43, 105)
                        : Color.rgb(30, 22, 52),
                18
        ));

        TextView nombre = new TextView(this);
        nombre.setText(autor);
        nombre.setTextSize(12);
        nombre.setTextColor(morado);
        nombre.setTypeface(null, Typeface.BOLD);

        TextView mensaje = new TextView(this);
        mensaje.setText(texto);
        mensaje.setTextSize(15);
        mensaje.setTextColor(Color.WHITE);
        mensaje.setPadding(0, 5, 0, 0);

        contenedor.addView(nombre);
        contenedor.addView(mensaje);

        LinearLayout fila = new LinearLayout(this);
        fila.setGravity(usuario ? Gravity.RIGHT : Gravity.LEFT);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(-2, -2);

        parametros.setMargins(0, 6, 0, 6);
        contenedor.setLayoutParams(parametros);

        fila.addView(contenedor);
        mensajes.addView(fila);

        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ejecutor.shutdown();
    }
}
