package com.aurora.assistant;

public class NativeBridge {

    private static final boolean DISPONIBLE;

    static {
        boolean disponible;

        try {
            System.loadLibrary("aurora_native");
            disponible = true;
        } catch (UnsatisfiedLinkError e) {
            disponible = false;
        }

        DISPONIBLE = disponible;
    }

    public boolean disponible() {
        return DISPONIBLE;
    }

    public native String saludoNativo();

    public native boolean cargarModelo(String ruta);

    public native boolean modeloCargado();

    public native String generar(String texto, int maxTokens);

    public native String ultimoError();

    public native void descargarModelo();
}
