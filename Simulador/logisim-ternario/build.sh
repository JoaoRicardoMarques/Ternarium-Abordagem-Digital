#!/bin/sh
# Compila a biblioteca Ternaria.jar e o Logisim-evolution com fios coloridos.
# Uso: ./build.sh caminho/para/logisim-evolution-5.1.0-all.jar
set -e
LOGISIM="${1:-logisim-evolution-5.1.0-all.jar}"
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/lib build/patch dist
javac -nowarn --release 21 -encoding UTF-8 -cp "$LOGISIM" -d build/lib src/br/ternario/*.java
printf 'Library-Class: br.ternario.TernariaLibrary\n' > build/manifest.txt
jar cfm dist/Ternaria.jar build/manifest.txt -C build/lib .
javac -nowarn --release 21 -encoding UTF-8 -cp "$LOGISIM" -d build/patch $(find patch -name "*.java")
cp "$LOGISIM" dist/logisim-evolution-5.1.0-ternario.jar
(cd build/patch && jar uf ../../dist/logisim-evolution-5.1.0-ternario.jar $(find . -name "*.class" | sed "s#^./##"))
echo "Pronto: dist/Ternaria.jar e dist/logisim-evolution-5.1.0-ternario.jar"
