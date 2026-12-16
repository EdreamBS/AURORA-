package com.aurora.assistant;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AuroraBrain {

    private final List<String> historial = new ArrayList<>();

    public String responder(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return "No he recibido ningún mensaje.";
        }

        String mensaje = texto.toLowerCase(Locale.ROOT).trim();

        String respuesta;

        if (mensaje.contains("hola")) {
            respuesta = "¡Hola! Qué gusto conversar contigo.";
        }
        else if (mensaje.contains("cómo estás")
                || mensaje.contains("como estas")) {
            respuesta = "Estoy funcionando correctamente. ¡Gracias por preguntar!";
        }
        else if (mensaje.contains("tu nombre")) {
            respuesta = "Me llamo Aurora, soy tu asistente personal.";
        }
        else if (mensaje.contains("quién eres")
                || mensaje.contains("quien eres")) {
            respuesta = "Soy Aurora, una asistente que estamos construyendo poco a poco.";
        }
        else if (mensaje.contains("gracias")) {
            respuesta = "¡De nada! Estoy aquí para ayudarte.";
        }
        else if (mensaje.contains("adiós")
                || mensaje.contains("adios")) {
            respuesta = "¡Hasta pronto! Aquí estaré cuando vuelvas.";
        }
        else if (mensaje.contains("qué dijimos")
                || mensaje.contains("que dijimos")
                || mensaje.contains("de qué hablábamos")
                || mensaje.contains("de que hablabamos")) {

            if (historial.isEmpty()) {
                respuesta = "Todavía no hemos hablado de otros temas en esta sesión.";
            } else {
                respuesta = "Recuerdo que me dijiste: "
                        + historial.get(historial.size() - 1);
            }
        }
        else {
            respuesta = "Todavía estoy aprendiendo a comprender mejor. "
                    + "Pero estoy guardando el contexto de nuestra conversación.";
        }

        historial.add(texto);

        return respuesta;
    }

    public void reiniciarConversacion() {
        historial.clear();
    }
}
