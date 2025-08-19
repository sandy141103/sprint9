#!/bin/bash

nomLIB="Sprint15-2733"
lib="./lib"
src="./src"
classes="./classes"
LIBtest="../test/lib/"
temp_src="./temp_src"

# Création du dossier temporaire s'il n'existe pas
mkdir -p "$temp_src"

# Copier les fichiers .java dans le dossier temporaire
find "$src" -name "*.java" -exec cp {} "$temp_src" \;

# Compilation des fichiers Java
javac -cp "$lib/*" -d "$classes" "$temp_src"/*.java

# Création du fichier JAR
cd "$classes" || exit
jar cvf "../$nomLIB.jar" .
cd ..

# Copier le JAR dans le dossier de test
cp "./$nomLIB.jar" "$LIBtest"

echo "Compilation et création du JAR terminées."
