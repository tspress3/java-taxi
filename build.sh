#!/usr/bin/env bash
# Сборка и запуск:  ./build.sh        (компиляция)   ./build.sh run   ./build.sh test
set -e
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')
case "$1" in
  run)  java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out taxi.Main ;;
  test) java -cp out taxi.SmokeTest ;;
esac
