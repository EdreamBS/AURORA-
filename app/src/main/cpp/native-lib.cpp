#include <jni.h>
#include <string>
#include "llama.h"

extern "C"
JNIEXPORT jstring JNICALL
Java_com_aurora_assistant_NativeBridge_saludoNativo(
        JNIEnv* env,
        jobject /* this */) {

    const char* version = llama_version();

    std::string respuesta =
        "Motor llama.cpp conectado. Version: ";

    respuesta += version;

    return env->NewStringUTF(respuesta.c_str());
}
