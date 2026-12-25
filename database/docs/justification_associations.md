# Tables d'association

Les champs qui acceptent plusieurs valeurs sont représentés par des tables
d'association. Chaque valeur est stockée sur sa propre ligne, ce qui permet de garder
des clés étrangères, des contraintes `CHECK` et une clé primaire composée.

| Champ métier | Table SQLite | Clé primaire |
|---|---|---|
| Traitements | `health_profile_treatments` | (`user_pid`, `treatment_type`) |
| Effets secondaires | `checkin_side_effects` | (`checkin_id`, `side_effect`) |
| Besoins non satisfaits | `survey_unmet_needs` | (`response_id`, `need`) |
| Sources de soutien | `survey_support_sources` | (`response_id`, `source`) |
| Langues de service | `organisation_languages` | (`org_id`, `language`) |

Cette forme évite les doublons, facilite les jointures et permet d'ajouter des
attributs à une relation sans transformer les valeurs enregistrées.
