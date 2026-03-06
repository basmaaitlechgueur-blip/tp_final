# Application de Réservation de Salles

## Description du projet

Ce projet consiste à développer une **application de gestion de réservation de salles** en utilisant **Java, JPA et Hibernate**.
L'application permet de gérer les salles, les utilisateurs, les équipements et les réservations.

Le projet met en pratique plusieurs concepts avancés étudiés dans le cours **Hibernate & JPA**, notamment :

* la gestion des entités et des relations
* l’optimistic locking avec `@Version`
* les requêtes avancées
* la pagination
* le cache de second niveau
* les tests de performance

---

# Technologies utilisées

* Java 11
* Maven
* Hibernate / JPA
* MySQL 
* EhCache (cache de second niveau)
* IntelliJ IDEA

---

# Structure du projet

```
src
 ├── main
 │   ├── java
 │   │   └── com.example
 │   │       ├── model
 │   │       │    ├── Utilisateur.java
 │   │       │    ├── Salle.java
 │   │       │    ├── Reservation.java
 │   │       │    ├── Equipement.java
 │   │       │    └── StatutReservation.java
 │   │       │
 │   │       ├── repository
 │   │       │    ├── UtilisateurRepository.java
 │   │       │    ├── SalleRepository.java
 │   │       │    └── ReservationRepository.java
 │   │       │
 │   │       ├── service
 │   │       │    ├── SalleService.java
 │   │       │    └── ReservationService.java
 │   │       │
 │   │       ├── util
 │   │       │    ├── JPAUtil.java
 │   │       │    ├── DataInitializer.java
 │   │       │    └── PaginationResult.java
 │   │       │
 │   │       └── test
 │   │            └── TestScenarios.java
 │   │
 │   └── resources
 │        ├── persistence.xml
 │        └── ehcache.xml
 │
 └── test
```

---

# Modèle de données

L'application repose sur quatre entités principales :

## Utilisateur

Représente un utilisateur du système.

Champs principaux :

* id
* nom
* prenom
* email
* telephone
* departement

Relation :

* un utilisateur peut avoir **plusieurs réservations** (`OneToMany`)

---

## Salle

Représente une salle pouvant être réservée.

Champs principaux :

* nom
* capacite
* description
* batiment
* etage
* numero

Relations :

* une salle peut avoir **plusieurs réservations**
* une salle peut avoir **plusieurs équipements**

---

## Reservation

Représente une réservation de salle.

Champs principaux :

* dateDebut
* dateFin
* motif
* statut

Relations :

* appartient à **un utilisateur**
* concerne **une salle**

---

## Equipement

Représente un équipement présent dans les salles.

Exemples :

* projecteur
* écran interactif
* système audio
* WiFi

Relation :

* un équipement peut appartenir à **plusieurs salles**.

---

# Fonctionnalités principales

L'application permet :

* créer des utilisateurs
* gérer les salles
* ajouter des équipements
* réserver une salle
* vérifier la disponibilité d’une salle
* effectuer des recherches multi-critères
* paginer les résultats
* gérer les conflits avec **Optimistic Locking**

---

# Cache de second niveau

Le projet utilise **EhCache** pour améliorer les performances.

Configuration dans `persistence.xml` :

```
hibernate.cache.use_second_level_cache = true
hibernate.cache.region.factory_class = org.hibernate.cache.ehcache.EhCacheRegionFactory
hibernate.cache.use_query_cache = true
hibernate.generate_statistics = true
```

Le fichier `ehcache.xml` définit la configuration du cache pour chaque entité.

---

# Initialisation des données

La classe `DataInitializer` permet de générer automatiquement :

* 10 équipements
* 20 utilisateurs
* 15 salles
* 100 réservations

Cela permet de simuler un environnement réel pour tester l’application.

---

# Scénarios de test

La classe `TestScenarios` permet de tester plusieurs fonctionnalités :

### Recherche de disponibilité

Recherche des salles libres pour un créneau donné.

### Recherche multi-critères

Recherche par :

* capacité
* bâtiment
* étage
* équipement

### Pagination

Affichage des résultats par pages.

### Optimistic Locking

Simulation de conflits lors de modifications simultanées.

### Test de performance

Comparaison avec et sans cache.

---

# Lancer le projet

1️⃣ Cloner le projet

```
git clone <url-du-projet>
```

2️⃣ Ouvrir dans IntelliJ

3️⃣ Vérifier la configuration dans `persistence.xml`

4️⃣ Lancer la classe principale :

```
TestScenarios
```

---

# Résultats attendus

Après exécution :

* génération automatique des données
* affichage des tests dans la console
* vérification du cache
* simulation de conflits de réservation

---

# Auteur

Projet réalisé dans le cadre du TP **Hibernate & JPA – Capstone**.
