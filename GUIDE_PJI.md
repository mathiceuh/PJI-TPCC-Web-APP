# Guide de Lancement PJI - Mathis Lefevre

Ce fichier est ton mémo complet pour lancer ton projet TPC-C et faire tes tests de charge d'énergie sous Linux ou Mac !

---

## L'Architecture en 3 Briques
Ton système complet est composé de 3 éléments qui doivent fonctionner ENSEMBLE :
1. **La Base de Données** (PostgreSQL via Docker)
2. **Le Serveur Web / L'API** (Ton code Spring Boot)
3. **L'Injecteur BenchBase** (Le programme qui bombarde le serveur)

---

## Étape 1 : Lancer la Base de Données
Il faut toujours démarrer la base de données en premier pour que le serveur Web puisse s'y connecter.

**Commande Docker (à lancer dans n'importe quel terminal) :**
```bash
docker start postgres-tpcc
```

*(Si le conteneur n'existe pas encore sur ta machine Linux, tu peux le créer avec cette commande :)*
```bash
docker run --name postgres-tpcc -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=password -e POSTGRES_DB=benchbase -p 5432:5432 -d postgres
```

---

## Étape 2 : Lancer l'API Web (Ton code Spring)
Ouvre un terminal dans le dossier **`tpcc-web-app`** (celui qui contient tes contrôleurs REST et GraphQL).

**Commande pour démarrer le serveur :**
```bash
./mvnw clean spring-boot:run
```
> **Info :** Le serveur va se connecter à PostgreSQL et écouter sur le port `8080`. Ne ferme pas ce terminal, c'est lui qui va attraper toutes les requêtes !

---

## Étape 3 : Configurer et Lancer l'Injecteur
C'est ici que tu envoies la charge TPC-C ! 
Ouvre un **deuxième terminal** dans le dossier **`tpcc-injecteur`** (la fameuse copie du dossier qui est sur la branche `workload-toolkit`).

### Si la base de données est vide (À faire 1 seule fois) :
Il faut ordonner à l'injecteur de créer les millions de clients et d'entrepôts :
```bash
./mvnw clean package
java -jar target/benchbase-tpcc-http.jar -b tpcc -c config/postgres/sample_tpcc_config.xml --create=true --load=true
```

### ⚡ L'Exécution du Test (Le moment pour Joule-Profiler)
C'est la commande finale. Pendant 60 secondes, l'injecteur va bombarder ton API Web.
```bash
java -jar target/benchbase-tpcc-http.jar -b tpcc -c config/postgres/sample_tpcc_config.xml --execute=true
```

> **Astuce Linux :** Juste avant de lancer cette commande, n'oublie pas d'allumer ton `joule-profiler` pour qu'il écoute le processeur pendant l'attaque. Les balises `__AUTH_START__` apparaîtront dans le terminal de l'API (Étape 2).

---

## En cas de problème
- *Mon Spring Boot plante au démarrage :* Vérifie que tu as bien allumé Docker (Étape 1).
- *L'injecteur met des erreurs 500 :* C'est sûrement que la base est vide. Refais la commande avec `--load=true`.
- *Le compilateur plante :* N'oublie pas de faire un `git clean -fd` si tu viens de changer de branche pour nettoyer les fichiers fantômes.

**Bonnes mesures !** ⚡
