#!/bin/sh
# Lance le MENU CONSOLE sans Maven (Linux / macOS). Il faut Java 17 ou plus.
# Pour lancer les tests : ./lancer-console.sh tests
cd "$(dirname "$0")"
mkdir -p out
find src/main/java src/test/java -name "*.java" | grep -v "/ui/fx/" > sources.txt
javac -encoding UTF-8 -d out @sources.txt || exit 1
if [ "$1" = "tests" ]; then
    java -cp "out:lib/*" patisserie.TestsPatisserie
else
    java -cp "out:lib/*" patisserie.app.Main
fi
