#include <jni.h>
#include <string>
#include <vector>
#include <mutex>
#include <algorithm>
#include <cstdint>

#include "llama.h"

static std::mutex motorMutex;

static llama_model* modelo = nullptr;
static llama_context* contexto = nullptr;
static const llama_vocab* vocabulario = nullptr;

static bool backendInicializado = false;
static std::string ultimoError = "Motor preparado.";

static void liberarModelo() {
    if (contexto != nullptr) {
        llama_free(contexto);
        contexto = nullptr;
    }

    if (modelo != nullptr) {
        llama_model_free(modelo);
        modelo = nullptr;
    }

    vocabulario = nullptr;
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_aurora_assistant_NativeBridge_cargarModelo(
        JNIEnv* env,
        jobject,
        jstring rutaJava) {

    std::lock_guard<std::mutex> bloqueo(motorMutex);

    if (rutaJava == nullptr) {
        ultimoError = "La ruta del modelo está vacía.";
        return JNI_FALSE;
    }

    const char* ruta = env->GetStringUTFChars(rutaJava, nullptr);

    if (ruta == nullptr) {
        ultimoError = "No se pudo leer la ruta.";
        return JNI_FALSE;
    }

    std::string rutaModelo(ruta);
    env->ReleaseStringUTFChars(rutaJava, ruta);

    liberarModelo();

    if (!backendInicializado) {
        llama_backend_init();
        backendInicializado = true;
    }

    llama_model_params parametrosModelo =
        llama_model_default_params();

    parametrosModelo.n_gpu_layers = 0;

    modelo = llama_model_load_from_file(
        rutaModelo.c_str(),
        parametrosModelo
    );

    if (modelo == nullptr) {
        ultimoError = "No se pudo cargar el modelo GGUF.";
        return JNI_FALSE;
    }

    llama_context_params parametrosContexto =
        llama_context_default_params();

    parametrosContexto.n_ctx = 512;
    parametrosContexto.n_batch = 128;
    parametrosContexto.n_ubatch = 64;
    parametrosContexto.n_seq_max = 1;
    parametrosContexto.n_threads = 3;
    parametrosContexto.n_threads_batch = 3;

    parametrosContexto.offload_kqv = false;
    parametrosContexto.op_offload = false;

    contexto = llama_init_from_model(
        modelo,
        parametrosContexto
    );

    if (contexto == nullptr) {
        liberarModelo();
        ultimoError = "No se pudo inicializar el contexto.";
        return JNI_FALSE;
    }

    vocabulario = llama_model_get_vocab(modelo);

    ultimoError = "Modelo cargado correctamente.";

    return JNI_TRUE;
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_aurora_assistant_NativeBridge_modeloCargado(
        JNIEnv*,
        jobject) {

    std::lock_guard<std::mutex> bloqueo(motorMutex);

    return (modelo != nullptr && contexto != nullptr)
        ? JNI_TRUE : JNI_FALSE;
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_aurora_assistant_NativeBridge_ultimoError(
        JNIEnv* env,
        jobject) {

    std::lock_guard<std::mutex> bloqueo(motorMutex);

    return env->NewStringUTF(ultimoError.c_str());
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_aurora_assistant_NativeBridge_generar(
        JNIEnv* env,
        jobject,
        jstring textoJava,
        jint maxTokens) {

    std::lock_guard<std::mutex> bloqueo(motorMutex);

    if (modelo == nullptr || contexto == nullptr ||
        vocabulario == nullptr) {
        return env->NewStringUTF(
            "Primero debes cargar un modelo GGUF."
        );
    }

    if (textoJava == nullptr) {
        return env->NewStringUTF(
            "El mensaje está vacío."
        );
    }

    const char* texto = env->GetStringUTFChars(
        textoJava, nullptr
    );

    if (texto == nullptr) {
        return env->NewStringUTF(
            "No se pudo leer el mensaje."
        );
    }

    std::string prompt(texto);

    env->ReleaseStringUTFChars(textoJava, texto);

    if (prompt.empty()) {
        return env->NewStringUTF(
            "Escribe un mensaje para Aurora."
        );
    }

    // Limpiar el contexto de la generación anterior.
    llama_memory_clear(llama_get_memory(contexto), true);

    maxTokens = std::max(1, std::min(maxTokens, 128));

    // Convertir el mensaje en tokens.
    int32_t cantidad = llama_tokenize(
        vocabulario,
        prompt.c_str(),
        static_cast<int32_t>(prompt.size()),
        nullptr,
        0,
        true,
        false
    );

    if (cantidad >= 0) {
        return env->NewStringUTF(
            "No se pudo calcular la cantidad de tokens."
        );
    }

    cantidad = -cantidad;

    if (cantidad <= 0) {
        return env->NewStringUTF(
            "No se pudieron generar los tokens del mensaje."
        );
    }

    std::vector<llama_token> tokens(cantidad);

    int32_t resultado = llama_tokenize(
        vocabulario,
        prompt.c_str(),
        static_cast<int32_t>(prompt.size()),
        tokens.data(),
        cantidad,
        true,
        false
    );

    if (resultado < 0) {
        return env->NewStringUTF(
            "Error al convertir el mensaje en tokens."
        );
    }

    tokens.resize(resultado);

    uint32_t limiteContexto = llama_n_ctx(contexto);

    if (tokens.size() >= limiteContexto - 1) {
        tokens.erase(
            tokens.begin(),
            tokens.end() - (limiteContexto - 2)
        );
    }

    if (tokens.empty()) {
        return env->NewStringUTF(
            "El mensaje no contiene texto procesable."
        );
    }

    llama_batch_ext* lote =
        llama_batch_ext_init(contexto);

    if (lote == nullptr) {
        return env->NewStringUTF(
            "No se pudo crear el lote de procesamiento."
        );
    }

    bool error = false;

    // Procesar el mensaje en grupos de 64 tokens.
    for (size_t inicio = 0;
         inicio < tokens.size();
         inicio += 64) {

        llama_batch_ext_clear(lote);

        size_t final = std::min(
            inicio + 64,
            tokens.size()
        );

        for (size_t i = inicio; i < final; i++) {

            int32_t indice = llama_batch_ext_add_token(
                lote, 0, tokens[i]
            );

            if (indice < 0) {
                error = true;
                break;
            }

            llama_pos posicion =
                static_cast<llama_pos>(i);

            if (!llama_batch_ext_set_pos(
                    lote, indice, &posicion)) {
                error = true;
                break;
            }

            if (i == tokens.size() - 1) {
                llama_batch_ext_set_output_logits(
                    lote, indice, true
                );
            }
        }

        if (error) break;

        int estado = llama_process(
            contexto,
            LLAMA_PROCESS_TYPE_DECODE,
            lote
        );

        if (estado != 0) {
            error = true;
            break;
        }
    }

    if (error) {
        llama_batch_ext_free(lote);

        return env->NewStringUTF(
            "Error al procesar el mensaje."
        );
    }

    // Comenzar la generación.
    llama_sampler* sampler =
        llama_sampler_init_greedy();

    if (sampler == nullptr) {
        llama_batch_ext_free(lote);

        return env->NewStringUTF(
            "No se pudo inicializar el generador."
        );
    }

    std::string respuesta;

    llama_token tokenEOS = llama_vocab_eos(vocabulario);

    for (int i = 0; i < maxTokens; i++) {

        llama_token siguiente = llama_sampler_sample(
            sampler, contexto, -1
        );

        if (siguiente == tokenEOS) {
            break;
        }

        char buffer[256];

        int32_t longitud = llama_token_to_piece(
            vocabulario,
            siguiente,
            buffer,
            sizeof(buffer),
            0,
            false
        );

        if (longitud < 0) {
            std::vector<char> grande(-longitud);

            longitud = llama_token_to_piece(
                vocabulario,
                siguiente,
                grande.data(),
                static_cast<int32_t>(grande.size()),
                0,
                false
            );

            if (longitud > 0) {
                respuesta.append(
                    grande.data(), longitud
                );
            }

        } else if (longitud > 0) {
            respuesta.append(buffer, longitud);
        }

        if (i == maxTokens - 1) {
            break;
        }

        // Preparar el siguiente token.
        llama_batch_ext_clear(lote);

        int32_t indice = llama_batch_ext_add_token(
            lote, 0, siguiente
        );

        if (indice < 0) {
            break;
        }

        llama_pos posicion =
            static_cast<llama_pos>(tokens.size() + i);

        if (!llama_batch_ext_set_pos(
                lote, indice, &posicion)) {
            break;
        }

        llama_batch_ext_set_output_logits(
            lote, indice, true
        );

        int estado = llama_process(
            contexto,
            LLAMA_PROCESS_TYPE_DECODE,
            lote
        );

        if (estado != 0) {
            break;
        }
    }

    llama_sampler_free(sampler);
    llama_batch_ext_free(lote);

    if (respuesta.empty()) {
        respuesta = "No se pudo generar una respuesta.";
    }

    return env->NewStringUTF(respuesta.c_str());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_aurora_assistant_NativeBridge_descargarModelo(
        JNIEnv*,
        jobject) {

    std::lock_guard<std::mutex> bloqueo(motorMutex);

    liberarModelo();

    ultimoError = "Modelo descargado. Memoria liberada.";
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_aurora_assistant_NativeBridge_saludoNativo(
        JNIEnv* env,
        jobject) {

    std::string respuesta =
        "Motor llama.cpp conectado. Version: ";

    respuesta += llama_version();

    return env->NewStringUTF(respuesta.c_str());
}
