# Gestion des notes des étudiants d'un institut

Projet de Conception Orientée Objet et Programmation Java - Groupe 3 - 2026-2027

Application de bureau Java (Swing) : étudiants, classes, matières, évaluations, notes,
relevés, classement et statistiques.

## Prérequis

- JDK 11 ou supérieur (développé avec le JDK 25)

## Lancement

Depuis la racine du projet :

```
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

## Comptes de test

## Comptes de test

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur principal | admin | groupe3 |
| Agent de scolarité | Baya | Baya01 |
| Enseignant (Java, Réseaux) | Kaboré | Tanguy01 |
| Enseignant (Marketing, Communication) | noh | noh001|

Seul l'administrateur principal peut créer et gérer les comptes.

## Données

Au premier lancement, des données fictives de démonstration sont créées dans
`data/notes.dat`. Supprimer le dossier `data` pour repartir de zéro.

## Organisation du code

| Package | Rôle |
|---|---|
| `presentation` | interfaces graphiques |
| `metier` | classes métier et calculs |
| `dao` | sauvegarde et chargement (sérialisation) |

## Règles de gestion

- Toute note est comprise entre 0 et 20.
- Moyenne d'une matière : devoir coefficient 1, examen coefficient 2.
- Moyenne générale : pondérée par les coefficients des matières évaluées.
- Une seule note par étudiant et par évaluation.
- Admis si la moyenne générale est supérieure ou égale à 10.

## Membres du groupe 3

- Compaoré Inoussa : 	
Diagramme de cas d’utilisation et descriptions
- Belem Kiswendsida Hassane
- Coulibaly Rahïnatou Sheïda : Règles de gestion
- Diarra Issa
- Yaogo Charles
