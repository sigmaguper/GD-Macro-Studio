cmake_minimum_required(VERSION 3.21)
project(GDMacroStudio VERSION 0.1.0)

add_library(${PROJECT_NAME} SHARED
    src/main.cpp
    src/MacroData.cpp
    src/MacroRecorder.cpp
)

target_include_directories(${PROJECT_NAME} PRIVATE include)
setup_geode_mod(${PROJECT_NAME})
