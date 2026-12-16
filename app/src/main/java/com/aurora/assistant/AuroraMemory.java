package com.aurora.assistant;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class AuroraMemory {

    private static final String ARCHIVO = "aurora_memory.txt";
    private static final int LIMITE_BYTES = 1024 * 1024;

    private final File archivo;

    public AuroraMemory(Context context) {
        archivo = new File(context.getFilesDir(), ARCHIVO);
    }

    public synchronized boolean guardar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }

        try {
            String contenido = leer();
            String nuevoContenido = contenido + texto.trim() + "\n";

            byte[] datos = nuevoContenido.getBytes(StandardCharsets.UTF_8);

            if (datos.length > LIMITE_BYTES) {
                return false;
            }

            try (FileOutputStream salida =
                         new FileOutputStream(archivo)) {
                salida.write(datos);
                salida.flush();
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public synchronized String leer() {
        if (!archivo.exists()) {
            return "";
        }

        try (FileInputStream entrada =
                     new FileInputStream(archivo)) {

            byte[] datos = new byte[(int) archivo.length()];
            int cantidad = entrada.read(datos);

            if (cantidad <= 0) {
                return "";
            }

            return new String(datos, 0, cantidad, StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "";
        }
    }

    public synchronized void borrarTodo() {
        if (archivo.exists()) {
            archivo.delete();
        }
    }

    public synchronized long espacioUtilizado() {
        if (!archivo.exists()) {
            return 0;
        }

        return archivo.length();
    }
}
