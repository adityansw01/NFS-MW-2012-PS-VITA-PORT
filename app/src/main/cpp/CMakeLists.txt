cmake_minimum_required(VERSION 3.22.1)
project(nfsmw_core LANGUAGES CXX)

add_library(nfsmw_core SHARED native-lib.cpp)
target_compile_features(nfsmw_core PRIVATE cxx_std_17)
target_compile_options(nfsmw_core PRIVATE -O2 -Wall -Wextra)
