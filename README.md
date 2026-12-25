# CHIFAA

Application mobile qui accompagne les femmes touchées par le cancer du sein : compagnon
conversationnel, fiches validées par des cliniciens, annuaire de services. Projet étudiant.

> **Données fictives uniquement.** L'application ne pose aucun diagnostic, n'indique aucune
> posologie et oriente vers un humain en cas de détresse.

## Organisation du dépôt

| Dossier | Contenu | Documentation |
|---|---|---|
| [app/](app/) | Application Android (Java) | ci-dessous |
| [backend/](backend/) | API REST Spring Boot et back-office | [backend/README.md](backend/README.md) |
| [database/](database/) | Modèle relationnel et documentation du schéma SQLite | [database/README.md](database/README.md) |

## Démarrage

1. **API et base** : suivre [backend/README.md](backend/README.md). SQLite crée le fichier local automatiquement ; Docker n'est pas requis.
2. **Application** : ouvrir le dossier racine dans Android Studio et lancer `app`.

## Tests

| Partie | Commande | Prérequis |
|---|---|---|
| API | `cd backend && ./mvnw test` | Java 21+ |
| Application | `./gradlew :app:testDebugUnitTest` et `connectedDebugAndroidTest` | SDK Android |

## Sécurité

- Aucun secret dans le dépôt : seuls les fichiers `.env.example` sont versionnés.
- Le téléphone et le nom ne sont stockés que chiffrés, dans `identities`.
- L'API utilise SQLite local avec les clés étrangères activées.
- L'application exclut ses données de la sauvegarde Android et du transfert d'appareil.
