#!/bin/bash

# joule-run.sh
# Un script utile pour lancer votre API REST et profiler les phases avec joule-profiler.

echo "======================================================"
echo "⚡ Démarrage du profilage d'énergie avec joule-profiler"
echo "======================================================"

# Nous vérifions si sudo est disponible car joule-profiler requiert de lire les compteurs RAPL
if [ "$EUID" -ne 0 ]
  then echo "Veuillez exécuter ce script avec sudo pour que joule-profiler puisse accéder aux données matérielles"
  # exit
fi

echo "🚀 Lancement de l'API REST avec Spring Boot..."
# On utilise la commande phases avec un pattern qui match __TOKEN__ 
# Le serveur Web va démarrer de manière continue. Pour bien tester, vous pouvez ouvrir le dashboard : http://localhost:8080/
# et déclencher des requêtes.
sudo joule-profiler phases --token-pattern "__([A-Z_]+)__" -- ./mvnw spring-boot:run

# Dès que vous ferez Ctrl+C, joule-profiler finira sa boucle et imprimera le résumé par token !
