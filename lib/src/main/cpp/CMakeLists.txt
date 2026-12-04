cmake_minimum_required(VERSION 3.22.1)
project(virtualapppubg C)

add_library(virtualapppubg SHARED virtualapppubg.c)
target_link_libraries(virtualapppubg log)
