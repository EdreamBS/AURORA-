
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

public class ChatActivity extends Activity {

    private LinearLayout mensajes;
    private ScrollView scroll;
    private EditText entrada;

    private int fondo = Color.rgb(12, 8, 28);
    private int morado = Color.rgb(175, 120, 255);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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

        Button enviar = new Button(this);
        enviar.setText("Enviar");
        enviar.setTextColor(Color.WHITE);
        enviar.setTextSize(13);
        enviar.setAllCaps(false);
        enviar.setBackground(crearFondo(morado, 25));

        barra.addView(entrada,
            new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout.LayoutParams botonParams =
            new LinearLayout.LayoutParams(-2, -2);
        botonParams.setMargins(8, 0, 0, 0);
        barra.addView(enviar, botonParams);

        principal.addView(titulo);
        principal.addView(estado);

        principal.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        principal.addView(barra);

        setContentView(principal);

        agregarMensaje("Aurora",
            "¡Hola! Soy Aurora. ¿En qué puedo ayudarte?", false);

        enviar.setOnClickListener(v -> enviarMensaje());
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

        agregarMensaje("Tú", texto, true);

        String respuesta = responder(texto);

        agregarMensaje("Aurora", respuesta, false);

        InputMethodManager teclado =
            (InputMethodManager) getSystemService(
                Context.INPUT_METHOD_SERVICE);

        teclado.hideSoftInputFromWindow(
            entrada.getWindowToken(), 0);
    }

    private void agregarMensaje(
        String autor, String texto, boolean usuario) {

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        contenedor.setPadding(13, 10, 13, 10);
        contenedor.setBackground(crearFondo(
            usuario ? Color.rgb(66, 43, 105)
                    : Color.rgb(30, 22, 52), 18));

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

    private String responder(String texto) {
        String mensaje = texto.toLowerCase().trim();

        if (mensaje.contains("hola")) {
            return "¡Hola! Qué gusto conversar contigo.";
        }

        if (mensaje.contains("cómo estás")
                || mensaje.contains("como estas")) {
            return "Estoy funcionando correctamente. ¡Gracias por preguntar!";
        }

        if (mensaje.contains("tu nombre")) {
            return "Me llamo Aurora, soy tu asistente personal.";
        }

        if (mensaje.contains("quién eres")
                || mensaje.contains("quien eres")) {
            return "Soy Aurora, una asistente que estamos construyendo poco a poco.";
        }

        if (mensaje.contains("gracias")) {
            return "¡De nada! Estoy aquí para ayudarte.";
        }

        if (mensaje.contains("adiós")
                || mensaje.contains("adios")) {
            return "¡Hasta pronto! Aquí estaré cuando vuelvas.";
        }

        return "Todavía estoy aprendiendo. ¡Pronto podré comprender mejor tus mensajes!";
    }
}

