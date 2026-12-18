cmake_minimum_required(VERSION 3.22.1)

project(aurora_native)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(aurora_native SHARED native-lib.cpp)

set(LLAMA_LIB_DIR
    "${CMAKE_CURRENT_SOURCE_DIR}/../jniLibs/arm64-v8a"
)

add_library(ggml-base SHARED IMPORTED)
set_target_properties(ggml-base PROPERTIES
    IMPORTED_LOCATION "${LLAMA_LIB_DIR}/libggml-base.so"
)

add_library(ggml-cpu SHARED IMPORTED)
set_target_properties(ggml-cpu PROPERTIES
    IMPORTED_LOCATION "${LLAMA_LIB_DIR}/libggml-cpu.so"
)

add_library(ggml SHARED IMPORTED)
set_target_properties(ggml PROPERTIES
    IMPORTED_LOCATION "${LLAMA_LIB_DIR}/libggml.so"
)

add_library(llama SHARED IMPORTED)
set_target_properties(llama PROPERTIES
    IMPORTED_LOCATION "${LLAMA_LIB_DIR}/libllama.so"
)

target_include_directories(aurora_native PRIVATE
    "${CMAKE_CURRENT_SOURCE_DIR}/include/llama"
    "${CMAKE_CURRENT_SOURCE_DIR}/include/ggml"
)

target_link_libraries(aurora_native
    llama
    ggml
    ggml-cpu
    ggml-base
    android
    log
)
