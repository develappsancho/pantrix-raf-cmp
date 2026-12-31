cmake_minimum_required(VERSION 3.22.1)
project(raf_photo C)

add_library(raf_photo SHARED raf_photo_jni.c)
target_compile_options(raf_photo PRIVATE -Wall -Wextra -Werror)
