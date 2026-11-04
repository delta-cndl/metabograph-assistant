# Metabograph Assistant

Assistant basé sur un **graphe de connaissances du métabolisme**. Il s'appuie sur Neo4j pour représenter les métabolites, les réactions, les enzymes et les voies métaboliques, ainsi que les relations entre eux.

> 🚧 Projet en cours de démarrage. Cette page donne les grandes lignes ; la documentation détaillée viendra plus tard.

## But du projet

- Modéliser le métabolisme sous forme de graphe (nœuds et relations) plutôt qu'en tables.
- Permettre d'explorer et d'interroger ce graphe facilement : retrouver une voie, suivre la transformation d'un métabolite, voir les liens entre réactions.
- Exposer ces fonctionnalités via une API REST, utilisable ensuite par un assistant ou une interface.

## Stack technique

- **Java 17** et **Spring Boot 4** (Web MVC, Validation, Actuator)
- **Spring Data Neo4j** pour l'accès au graphe
- **Neo4j** (Community), lancé via Docker Compose
- **Testcontainers** pour les tests d'intégration

## Démarrage rapide

Prérequis : Java 17+ et Docker.

```bash
# 1. Configurer les variables d'environnement
cp .env.example .env   # puis modifier NEO4J_PASSWORD

# 2. Lancer l'application (Neo4j démarre automatiquement via compose.yaml)
./mvnw spring-boot:run
```

L'interface Neo4j est disponible sur http://localhost:7474.

## Tests

```bash
./mvnw test
```

## Statut

Initialisation du projet : structure Spring Boot et base Neo4j en place. Le modèle de données et les fonctionnalités sont à venir.
