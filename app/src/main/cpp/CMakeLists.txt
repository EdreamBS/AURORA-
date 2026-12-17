cmake_minimum_required(VERSION 3.22.1)

project(aurora_native)

add_library(
    aurora_native
    SHARED
    native-lib.cpp
)
