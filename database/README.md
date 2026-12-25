# Base de données CHIFAA

SQLite est l'unique base utilisée par l'application. Le backend crée et initialise
`backend/data/chifaa.db` au premier démarrage à partir de
`backend/src/main/resources/schema-sqlite.sql`.

Les tests d'intégration créent leur fichier SQLite temporaire dans `backend/target` et
utilisent des données fictives. Ils ne nécessitent aucun serveur de base ni Docker.

Le schéma SQLite est la définition de référence. Après toute modification, exécuter les
tests du backend pour contrôler le schéma et les parcours de persistance. Les diagrammes
et dictionnaires dans `docs/` décrivent le modèle métier.
