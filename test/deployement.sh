#!/bin/bash

nomApplication="Sprint15-2733"
webapps="/Users/admin/Documents/apache-tomcat-10.1.18  2/webapps"
lib="./lib"
src="./src"
classes="./classes"
xml="./web.xml"
web="./web"
temp="./temp"

# Suppression de la structure existante
if [ -d "$temp" ]; then
    rm -rf "$temp"
fi

# Création de la nouvelle structure
mkdir -p "$temp/WEB-INF/classes"
mkdir -p "$temp/WEB-INF/lib"
mkdir -p "$temp/WEB-INF/web"

# Copie des fichiers nécessaires
cp "$xml" "$temp/WEB-INF/"
cp -r "$lib"/* "$temp/WEB-INF/lib/"

# Compilation des fichiers Java
javac -parameters -cp "$lib/*" -d "$classes" "$src"/*.java

# Copie des classes compilées et fichiers web
cp -r "$classes"/* "$temp/WEB-INF/classes/"
cp -r "$web"/* "$temp/"

# Création du fichier WAR
cd "$temp"
jar -cvf "$nomApplication.war" .

# Déploiement sur Tomcat
cp "$nomApplication.war" "$webapps/"
cd ..

echo "Déploiement terminé."
