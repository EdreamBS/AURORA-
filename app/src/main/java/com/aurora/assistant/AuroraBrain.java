package com.aurora.assistant;

import java.util.Locale;

public class AuroraBrain {

    private final AuroraMemory memoria;
    private final NativeBridge puenteNativo;

    public AuroraBrain(AuroraMemory memoria) {
        this.memoria = memoria;
        this.puenteNativo = new NativeBridge();
    }

    public String responder(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return "No he recibido ningún mensaje.";
        }

        String mensaje = texto.toLowerCase(Locale.ROOT).trim();

        if (mensaje.contains("prueba motor nativo")) {
            if (!puenteNativo.disponible()) {
                return "La biblioteca nativa todavía no está disponible.";
            }

            try {
                return puenteNativo.saludoNativo();
            } catch (UnsatisfiedLinkError e) {
                return "La biblioteca está cargada, pero no se encontró la función nativa.";
            }
        }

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

        if (mensaje.contains("qué dijimos")
                || mensaje.contains("que dijimos")
                || mensaje.contains("de qué hablábamos")
                || mensaje.contains("de que hablabamos")
                || mensaje.contains("qué recuerdas")
                || mensaje.contains("que recuerdas")) {

            String recuerdos = memoria.leer();

            if (recuerdos.isEmpty()) {
                return "Todavía no tengo conversaciones guardadas.";
            }

            String[] lineas = recuerdos.trim().split("\n");
            StringBuilder resultado = new StringBuilder();

            resultado.append("Esto es lo que tengo guardado:\n");

            int inicio = Math.max(0, lineas.length - 8);

            for (int i = inicio; i < lineas.length; i++) {
                resultado.append("• ")
                        .append(lineas[i])
                        .append("\n");
            }

            return resultado.toString();
        }

        return "Todavía estoy aprendiendo a comprender mejor. "
                + "Pero puedo conservar nuestras conversaciones.";
    }
}
