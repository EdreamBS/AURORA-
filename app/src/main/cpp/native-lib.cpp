#include <jni.h>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_aurora_assistant_NativeBridge_saludoNativo(
        JNIEnv* env,
        jobject /* this */) {

    return env->NewStringUTF(
        "Motor nativo de Aurora preparado."
    );
}
