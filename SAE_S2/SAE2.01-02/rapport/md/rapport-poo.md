---
title: Rapport POO SAé 2.01 2.02 (Versions 1, 2 et 3)
author: Paul BOONE, Lucas DUBOIS, Mathias THIEBAUT
date: 2026-06-12
---

# Version 1 

## Lancement du projet

### Positionnement des ressources 

Les **fichiers sources** sont positionnés dans le répertoire `src/main/fr/ulille/`, tandis que les **fichiers de test** sont dans le répertoire `src/test/fr/ulille`.

Les **librairies reconnues par Maven** sont répertoriées dans la partie `<dependancies>` du fichier de configuration Maven `pom.xml`.

Les **Librairies non reconnues par Maven** sont quand à elles référencées dans le `pom.xml`.

Les **Données** sont stockées dans une chaine de caractère dans le `App.java`.

### Commandes de lancement

Étant donné que le projet est fait avec maven, les commandes sont très simples et doivent toutes être executées *dans la racine du projet*: 

- Pour **l'execution** : `mvn exec:java`
- Pour **la compilation** : `mvn compile`

Pour **changer les valeurs des paramètres**, il faut se rendre dans la section `Données utilisateur` dans le `App.java`.

## Réflexion sur les mécanismes objets et UML

### UML 

![Diagramme UML du projet](./uml/UML_Version1.png){width=85%}

Ce diagramme a été réalisé avec [PlantUML](https://plantuml.com/), comme décrit dans le README du projet. De plus le fichier `.puml` qui a permis de créer cet UML est disponible ici : `/uml/UML_Version1.puml`

### Réflexion sur les mécanismes objets

#### Comparators 

Le tri des voyages est permi grâce à une classe `ComparateurVoyage` qui implémente comparator et qui permet donc d'utiliser la fonction `.sort()` sur nos objets Voyage.

La classe est codée dans l'optique de pouvoir changer de `TypeCout` très simplement afin de pouvoir trier les Voyage comme l'utilisateur le veut.

#### Algorithme principal 

L'algorithme principal (dans le `main()` dans le fichier `App.java`) est en charge de plusieurs fonctionnalités : 

- Tout d'abord lire les donnés et les convertir en `Plateforme` grâce à l'outil `DataParser`. 
- Ensuite créer le graphe pondéré orienté en fonction du `TypeCout` donnée par l'utilisateur.
- Et enfin calculer puis trier les voyages optimaux entre deux villes données selon l'ordre voulu par l'utilisateur, retirer les voyages excédants les bornes données puis les afficher.

### Implémentation des fonctionnalités demandées

#### Vérification de la validité des données 

La validité des données est vérifiée dans la classe `DataParser` dans la méthode `estValide(String[] champs)`. Cette méthode prend en paramètre un tableau de String, représentant une ligne de données textuelles et vérifie si elles sont valides selon des critères définis (valeurs > 0, toutes les valeurs, etc).

#### Filtrage des données selon la modalité de transport

Le filtrage des données selon la modalité de transport est effectué dans la classe `DataParser`. En effet, la méthode `filtrerParModalite(Plateforme plateforme, ModaliteTransport modalite)` prends en paramètre une plateforme (contenant des lieux et des connexions) et renvoie une nouvelle plateforme, contenant les mêmes lieux mais uniquement les connexions correspondantes à la modalité entrée en paramètre.

### Analyse qualitative et quantitative des tests 

Pour garantir la fiabilité de toutes les classes développées ainsi que le bon fonctionnement de l'application finale, nous avons mis en place une grande quantité de tests (trouvables dans le répertoire `src/test/fr/ulille`). 

On peut y retrouver : 

- des tests unitaires pour chaque **classe modèle** qui à été développée
- des tests majeurs pour garantir la fiabilité du `DataParser`, qui est l'une des classes piliers de l'application
- un test pour l'algorithme principal afin de garantir le bon filtrage des voyages en fonction des bornes données par l'utilisateur. 
- un test pour le `ComparateurVoyage` afin de garantir le bon fonctionnement du tri des voyages en fonction des facteurs donnés.


# Version 2

## Lancement du projet

### Positionnement des ressources 

Les **fichiers sources** sont positionnés dans le répertoire `src/main/fr/ulille/java/`, tandis que les **fichiers de test** sont dans le répertoire `src/test/fr/ulille`.

Les **librairies reconnues par Maven** sont répertoriées dans la partie `<dependencies>` du fichier de configuration Maven `pom.xml`.

Les **Librairies non reconnues par Maven** sont quand à elles référencées dans le `pom.xml`.

Les **Données** sont positionnées dans le répertoire `src/main/fr/ulille/resources/data/`.

### Commandes de lancement

Étant donné que le projet est fait avec maven, les commandes sont très simples et doivent toutes être executées *dans la racine du projet*: 

- Pour **l'execution** : `mvn exec:java`
- Pour **la compilation** : `mvn compile`
- Pour **générer un JAR** : `mvn package` (toutes les configurations sont déjà faites dans le pom.xml)

Pour **changer les valeurs des paramètres**, il faut se rendre dans la section `Données utilisateur` dans le `App.java`.

## Réflexion sur les mécanismes objets et UML

### UML 

![Diagramme UML du projet](./uml/UML_Version2.png){width=85%}

Ce diagramme a été réalisé avec [PlantUML](https://plantuml.com/), comme décrit dans le README du projet. De plus le fichier `.puml` qui a permis de créer cet UML est disponible ici : `/uml/UML_Version2.puml`

### Changements par rapport à la version 1 

La construction du graphe a été sortie du main vers une méthode *`construireGraphe(TypeCout)`* dans *Plateforme*, afin de respecter le principe de responsabilité unique. Ainsi le main se contente d'appeler cette méthode sans savoir comment le graphe est construit. Cela facilitera également l'évolution vers la V3 puisque toute modification du graphe sera localisée dans *Plateforme*

### Implémentation des fonctionnalités demandées

#### Implémentation des correspondances

Pour implémenter les correspondances, nous avons décidé de faire 1 sommet par lieu et par modalité en plus du sommet principal considéré ici comme *virtuel*. Par exemple, pour Lille :

- Le sommet **"Lille"** : Sommet principal, considéré comme *virtuel* car relié à aucune autre ville, il servent seulement pour que l'utilisateur puisse choisir son trajet en tapant seulement les noms de ville, sans choisir de correspondance spécifiquement.

- Les sommets **"Lille-TRAIN"**, **"Lille-AVION"** : Sommets utlisés dans l'algorithmes, ils sont reliés entre eux par une correspondance, et reliés au sommet "Lille" par un trajet à coût NULL.

La méthode *`construireGraphe()`* effectue trois boucles successives : une première pour les *connexions normales* (en créant les sommets dupliqués "Ville-MODALITE"), une deuxième pour les *correspondances* (en reliant les sommets modaux d'une même ville avec le coût de correspondance), et une troisième pour créer les *sommets virtuels* reliés à leurs sommets modaux par des arêtes de coût nul.

### Mécanismes d'exceptions 

Nous avons ajouté du code permettant de gérer certaines exceptions, notamment lors de la lecture de fichier. Mais nous avons également créé 2 exceptions personnalisées : 

- **DonneeInvalideException** : Cette exception survient lors de l'utilisation de la méthode *`estValide()`* dans *DataParser*. Elle permet de repérer les lignes invalides.

- **VilleInexistanteException** : Cette exception est levée dans la methode *`trouverVille()`* dans *Plateforme*. Lorsque l'on essaie de chercher une ville qui n'existe pas.

### Surcharge 

Dans la classe *Plateforme*, la méthode *`getPoids()`* existe en deux versions : une prenant une *Arete* en paramètre, et une prenant une *Correspondance*. Cela évite de dupliquer la logique du switch sur *TypeCout* tout en gérant les deux types d'objets distincts.

### Surcharge de constructeurs

*Arete* a maintenant un constructeur sans couts pour les arêtes dites virtuelles.

### Affichage filtré 

En V2, l'affichage des voyages ne montre plus tous les sommets du graphe mais uniquement les points d'intérêt pour l'utilisateur : la ville de départ, la ville d'arrivée, et les villes où a lieu un changement de modalité de transport. Les sommets virtuels ("Lille", "Angers") et les sommets modaux intermédiaires ("Paris-TRAIN") sont filtrés lors de l'affichage.

## Analyse qualitative et quantitative des tests

En V2 nous avons ajouté des tests pour les nouvelles fonctionnalités : le parsing CSV des correspondances, le mécanisme d'exceptions (vérification que chaque exception est bien levée dans les cas attendus), et l'affichage filtré des points d'intérêt. La couverture globale des tests a été vérifiée avec l'outil de couverture de Visual Studio Code, avec un objectif entre 80% et 100% selon les classes.


# Version 3 (POO)

## Lancement du projet

### Positionnement des ressources

Le code source de la V3 reste organisé selon la même structure que les versions précédentes : `src/main/java/fr/ulille/` pour le code, `src/main/resources/fr/ulille/data/` pour les fichiers CSV et `src/test/java/fr/ulille/` pour les tests.

Trois nouveautés ont été ajoutées à la racine du package :

- `Launcher.java` : lanceur unique qui prend en paramètre le mode (`POO` ou `IHM`) et appelle le point d'entrée correspondant ;
- `App.java` : version console enrichie (saisie au clavier, validation, choix de l'ordre des critères) ;
- `LauncherJFX.java` + `AppJFX.java` : version graphique JavaFX (détaillée dans le rapport IHM).

### Commande de lancement

Un seul JAR exécutable est produit à la racine du projet par `mvn package`. Une seule commande suffit, en précisant le mode souhaité :

- Version console : `java -jar F2-1.0.jar POO`
- Version graphique : `java -jar F2-1.0.jar IHM`

Sans argument ou avec un argument invalide, le lanceur affiche un message d'aide explicatif. Les exceptions levées par les deux modes sont interceptées dans `Launcher.main` et un code de sortie distinct est renvoyé selon la nature de l'erreur (1 : argument manquant, 2 : mode inconnu, 3 : erreur durant l'exécution).

## Réflexion sur les mécanismes objets et UML

### UML

![Diagramme UML de la V3](./uml/UML_Version3.png){width=85%}

Le fichier `.puml` correspondant est dans `/uml/UML_Version3.puml`. La V3 ajoute :

- une classe `Launcher` au niveau racine du package, qui aiguille vers `App` (POO) ou `LauncherJFX` (IHM) ;
- une surcharge de `MoteurRecherche.rechercher(Voyageur, ...)` qui centralise la pondération multi-critères derrière l'objet `Voyageur` plutôt que via trois `double` séparés ;
- la couche `view` (vue uniquement utilisée par l'IHM, détaillée dans le rapport IHM).

### Modèle multi-critères et adaptation du graphe

La nouveauté principale de la V3 par rapport aux versions précédentes est le passage d'une optimisation mono-critère à une **optimisation pondérée sur les trois critères simultanément** (temps, CO2, prix), conformément à la consigne d'« adapter le modèle de calcul afin de prendre en compte une combinaison des différents critères ».

- La classe `Voyageur` porte désormais trois poids (`poidsTemps`, `poidsCo2`, `poidsPrix`). Le constructeur vérifie que leur somme vaut 1.0 (à 0,0001 près) et lève une `IllegalArgumentException` sinon, ce qui garantit qu'aucun voyageur incohérent ne peut exister dans le système.
- `Plateforme.construireGraphe(poidsTemps, poidsCo2, poidsPrix)` construit un `MultiGrapheOrienteValue` dont chaque arête reçoit un coût qui vaut : `cout = poidsTemps * duree + poidsCo2 * CO2 + poidsPrix * prix`. Les sommets sont dédoublés par modalité (`Ville-TRAIN`, `Ville-AVION`, `Ville-BUS`) et les correspondances ajoutent les arêtes inter-modalités. Ainsi un seul calcul de plus courts chemins sur ce graphe pondéré donne directement les meilleurs voyages pour les préférences du voyageur.
- `AlgorithmeKPCCEnhanced.kpccEnhanced(...)` exploite la bibliothèque de graphes fournie pour calculer les *k* plus courts chemins : il explore toutes les combinaisons de modalités de départ et d'arrivée, filtre les voyages hors bornes via `Voyage.respecteBornes(...)` puis élimine les cycles, avant de renvoyer les *k* meilleurs voyages.
- `ComparateurVoyage(poidsTemps, poidsCo2, poidsPrix)` réutilise la même pondération pour trier les résultats, ce qui assure la cohérence entre la construction du graphe et l'ordre d'affichage.

### Sérialisation de l'historique

Conformément à la consigne d'« enregistrer les voyages de l'utilisateur via un mécanisme de sérialisation », la V3 introduit la classe utilitaire `TrajetStorage` qui s'appuie sur la sérialisation binaire Java (`ObjectOutputStream`). Les voyages sont sauvegardés dans le dossier utilisateur (`~/.f2/favoris.ser` et `~/.f2/historique.ser`), ce qui leur permet de survivre à la fermeture de l'application. La classe `Voyage` implémente `Serializable` à cet effet.

### Lanceur unifié

`Launcher.main(String[] args)` lit le premier argument fourni :

- s'il vaut `POO`, il délègue à `App.main(...)` avec les arguments restants ;
- s'il vaut `IHM`, il délègue à `LauncherJFX.main(...)` ;
- sinon, il affiche un message d'aide et sort proprement.

Toute exception remontant de l'un des deux modes est interceptée et reportée sur la sortie d'erreur, accompagnée d'un code de sortie. Ce mécanisme garantit qu'un seul JAR couvre les deux exécutions et qu'aucune erreur d'exécution ne fait planter brutalement l'application.

## Implémentation des fonctionnalités demandées en console

### Expression des préférences multi-critères

L'utilisateur ne saisit pas trois nombres mais **ordonne les trois critères** par importance. Le premier critère choisi reçoit le poids 0.5, le deuxième 0.3, le troisième 0.2 (constantes `POIDS_PRINCIPAL`, `POIDS_SECONDAIRE`, `POIDS_TERTIAIRE` de `App`). L'utilisateur peut ensuite fixer des **bornes maximales** facultatives (durée, CO2, prix). Une saisie vide vaut "pas de limite" (renvoie `Double.MAX_VALUE`).

### Validation des entrées au clavier

Toutes les saisies sont protégées par une boucle qui redemande tant que l'entrée n'est pas valide :

- les villes doivent appartenir à la liste affichée et être différentes l'une de l'autre ;
- les noms sont normalisés via `Normalisation.sansAccent` pour accepter "Saint-Étienne" comme "Saint-Etienne" ;
- les numéros de critères doivent être 1, 2 ou 3 et distincts ;
- les bornes doivent être numériques et positives (la virgule décimale est acceptée).

Les exceptions `NumberFormatException` sont interceptées en interne sans interrompre la session.

### Affichage filtré des points d'intérêt (consigne V2)

La méthode `App.cheminFiltre(Voyage)` affiche un voyage en ne montrant que les villes de départ, d'arrivée et celles où la modalité de transport change. Les arrêts intermédiaires effectués dans le même mode ne sont pas listés. La méthode `App.nomVille(Lieu)` supprime les suffixes de modalité (`-TRAIN`, `-AVION`, `-BUS`) sans tronquer les villes composées comme "Saint-Etienne".

### Exploitation de l'historique

La version console se concentre sur l'utilisation immédiate (calcul et affichage des meilleurs voyages). La persistance de l'historique et son exploitation interactive sont réalisées par la version graphique, qui partage le même fichier `~/.f2/historique.ser`.

## Analyse qualitative et quantitative des tests

La V3 conserve l'intégralité des tests des V1 et V2 (aucune régression côté modèle, 0 échec sur 163 tests) et ajoute des tests dédiés aux nouvelles fonctionnalités :

- `MoteurRechercheTest` couvre la façade et la nouvelle surcharge `rechercher(Voyageur, ...)` qui prend en compte la pondération multi-critères.
- `PlateformeTest` valide la construction du graphe pondéré (`construireGraphe`) et le dédoublement des sommets par modalité.
- `VoyageurTest` vérifie que la somme des poids est égale à 1.0 et la levée d'`IllegalArgumentException` sinon.
- `VoyageComparateurTest` contrôle l'ordre de tri pondéré ; `FiltrageBorneTest` vérifie le respect des bornes maximales (`respecteBornes`).
- `TrajetStorageTest` vérifie la sauvegarde et le rechargement de la liste de voyages sérialisée en binaire.

La couverture a été suivie avec JaCoCo : la commande `mvn test` génère le rapport HTML dans `target/site/jacoco/`.

# Répartition des rôles

Pour les versions 1 et 2, se reporter au document `/rapport/repartition-roles.pdf`. Pour la V3 (et l'ensemble des versions), la répartition est tracée par les annotations `@author` des classes Java.

