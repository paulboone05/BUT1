---
title: Rapport Version 3 SAé 2.01 2.02 (POO et IHM)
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


# Version 3

## Lancement du projet

### Positionnement des ressources

Le code source de la partie IHM est intégré au même projet Maven, dans `src/main/java/fr/ulille/view/` pour les vues JavaFX, `src/main/java/fr/ulille/controller/` pour le contrôleur de carte et `src/main/java/fr/ulille/` pour les points d'entrée `AppJFX` et `LauncherJFX`.

Les **icônes** de l'interface sont positionnées dans `src/main/resources/fr/ulille/icons/`.

Les **coordonnées GPS des villes** (utilisées pour le rendu sur la carte OpenStreetMap) sont dans `src/main/resources/fr/ulille/data/coordonees.csv`.

### Commandes de lancement

- Pour lancer l'application il faut modifer le `pom.xml` afin de changer la classe exécutée par défaut. Ce qui a été fait pour les 2 tags différents disponibles sur le GitLab.
La commande à executer est `mvn clean compile exec:exec` pour l'*IHM* ou `mvn clean compile exec:java` pour la *POO*. Une autre solution consiste en l'execution des JAR disponibles a la racine du projet dans les différents tags.

## Réflexion sur les mécanismes objets et UML

### UML

![Diagramme UML de la V3](./uml/UML_Version3.png){width=85%}

Le diagramme `UML_Version3.puml` est disponible dans `/uml/`. Il rajoute toute la partie `view` ajoutée pour cette version, qui s'appuie sur le modèle objet déjà mis en place en V1 et V2 sans le modifier.

### Architecture MVC

La V3 sépare clairement les trois rôles vus en cours :

- **Modèle** : les classes `Voyage`, `Voyageur`, `Plateforme`, `Arete`, `Correspondance`, `MoteurRecherche` héritées des V1 et V2 - aucune modification n'a été apportée pour préserver la cohérence du code des versions précédentes. Une seule surcharge de `MoteurRecherche.rechercher(Voyageur, ...)` a été ajoutée.
- **Vue** : la classe abstraite `PanelView` (qui hérite de `VBox`) sert de base aux quatre panneaux flottants : `PreferencesPanelView`, `ResultatsPanelView`, `DetailPanelView`, `HistoriquePanelView`.
- **Contrôleur** : `MapController` gère l'affichage des trajets sur la carte (ajout/retrait de tracés, marqueurs). La `MainView` est le point d'entree de la vue mais gère aussi les transitions netre les panneaux.

### Mécanismes objets mis en oeuvre

**Sérialisation.** Les favoris et l'historique sont sauvegardés grace a la sérialisation java utilisée ici dans le dossier utilisateur (`~/.f2/favoris.ser` et `historique.ser`) pour que les données survivent à la fermeture de l'application. La classe utilitaire dédiée est `TrajetStorage`.

**Factory** `TrajetDataFactory` reconstruit un `TrajetData` (modèle de la couche vue) à partir d'un `Voyage` désérialisé. Elle est utilisée au démarrage pour reconstruire les cartes d'affichage des favoris et de l'historique sans dépendre des résultats d'une recherche courante.

### Modèle multi-critères et adaptation du graphe

La nouveauté de la V3 par rapport aux versions précédentes est le passage d'une optimisation mono-critère à une **optimisation pondérée sur les trois critères simultanément** (temps, CO2, prix), conformément à la consigne d'« adapter le modèle de calcul afin de prendre en compte une combinaison des différents critères ».

- La classe `Voyageur` porte désormais trois poids (`poidsTemps`, `poidsCo2`, `poidsPrix`). Le constructeur vérifie que leur somme vaut 1.0 (à 0,0001 près) et lève une `IllegalArgumentException` sinon, ce qui garantit qu'aucun voyageur incohérent ne peut exister dans le système.
- `Plateforme.construireGraphe(poidsTemps, poidsCo2, poidsPrix)` construit un `MultiGrapheOrienteValue` dont chaque arête reçoit un coût qui vaut : `cout = poidsTemps * duree + poidsCo2 * CO2 + poidsPrix * prix`. Les sommets sont dédoublés par modalité (`Ville-TRAIN`, `Ville-AVION`, `Ville-BUS`) et les correspondances ajoutent les arêtes inter-modalités. Ainsi un seul calcul de plus courts chemins sur ce graphe pondéré donne directement les meilleurs voyahes pour les préférences du voyageur.
- `AlgorithmeKPCCEnhanced.kpccEnhanced(...)` exploite la bibliothèque de graphes fournie pour calculer les *k* plus courts chemins : il explore toutes les combinaisons de modalités de départ et d'arrivée, filtre les voyages hors bornes via `Voyage.respecteBornes(...)` puis élimine les cycles, avant de renvoyer les *k* meilleurs voyages.
- `ComparateurVoyage(poidsTemps, poidsCo2, poidsPrix)` réutilise la même pondération pour trier les résultats, ce qui assure la cohérence entre la construction du graphe et l'ordre d'affichage.

## Implémentation des fonctionnalités demandées

La V3 livre deux interfaces qui s'appuient sur le même coeur métier : une **version console** (POO et graphes, point d'entrée `App`) et une **version graphique** (IHM JavaFX, point d'entrée `AppJFX`). Les fonctionnalités ci-dessous précisent à chaque fois de quelle interface il s'agit.

### Expression des préférences multi-critères en console (POO)

En console, l'utilisateur ne saisit pas trois nombres mais **ordonne les trois critères** par importance. Le premier critère choisi reçoit le poids 0.5, le deuxième 0.3, le troisième 0.2 (constantes `POIDS_PRINCIPAL`, `POIDS_SECONDAIRE`, `POIDS_TERTIAIRE` de `App`). L'utilisateur peut ensuite fixer des **bornes maximales** facultatives (durée, CO2, prix).

### Saisie des villes en évitant les erreurs

Les champs villes de départ et d'arrivée sont implémentés comme des `TextField` avec un `ContextMenu` d'autocomplétion (méthode `createSearchableComboBox`). Au fur et a mesure de la saisie, le menu est filtré dynamiquement. La ville déjà choisie dans l'autre champ est marquée désactivée pour empêcher le cas `départ = arrivée`. Les accents sont gérés via `Normalisation.sansAccent`, ce qui permet d'écrire "Saint-Étienne" ou "Saint-Etienne".

### Expression des préférences sur les trois critères

Le composant `ContrastRangeFilter` est un double slider. Il permet à l'utilisateur de fixer simultanément la borne minimale et la borne maximale du critère. Les trois sliders (Temps, CO2, Prix) sont empilés dans une `VBox` et peuvent être **réordonnés par glisser-déposer** : le critère placé en première position reçoit le poids 0.5, le deuxième 0.3, le troisième 0.2. Cette mécanique remplace une saisie numérique par une interaction visuelle directe et garantit que la somme des poids fait toujours 1.

### Représentation intelligible des résultats

Chaque trajet est représenté par une **"carte"** contenant : l'icône du mode principal, les trois coûts totaux (prix, CO2, durée) accompagnés d'un petit triangle indicateur (vert si meilleur, rouge si pire) par rapport au premier voyage de la liste, l'itinéraire sous forme `Ville1 > Ville2 > ...` avec une icône de transport sous chaque chevron, et un signet favori cliquable.

Le trajet le moins polluant reçoit une petite icône feuille verte au centre de la carte, ce qui constitue le mécanisme de *nudging* écoresponsable.

### Visualisation de l'historique

Le panneau `HistoriquePanelView` propose deux onglets : "Tous" (historique complet) et "Favoris" (uniquement les trajets marqués). Chaque trajet est représenté par la même carte que dans les résultats, ce qui assure la cohérence visuelle (critère 6 de Bastien et Scapin, *Homogénéité / cohérence*). Un clic sur une "carte" rouvre la vue détail correspondante. Le signet favori reste cliquable directement depuis l'historique.

### Carte interactive

La carte `MapJFX` affiche en arrière-plan une vue OpenStreetMap centrée sur la France. Quand un utilisateur sélectionne un trajet dans le panneau des résultats, le tracé correspondant apparaît sur la carte. Plusieurs trajets peuvent être sélectionnés en même temps pour faciliter la comparaison visuelle.

### Filtre global par mode de transport

Une barre flottante en haut à droite des panels expose trois boutons (Avion, Train, Bus). Cliquer dessus active ou désactive le mode correspondant. Le filtre est global : il s'applique à la fois aux résultats de recherche, à l'historique et aux favoris, via la methode `refreshFilter()` du panneau courant.

### Jeu de données et scénario de validation

Le réseau de test est décrit dans `reseau.csv` : chaque ligne représente un tronçon orienté `ville de départ ; ville d'arrivée ; modalité ; prix (€) ; CO2 (kg) ; durée (min)`. Les tronçons existent dans les deux sens et pour plusieurs modalités (un même couple de villes peut être relié en TRAIN et en BUS, avec des coûts différents : le bus est typiquement moins cher mais plus lent et plus polluant). Le fichier `correspondances.csv` décrit les changements de modalité possibles au sein d'une même ville, et `coordonees.csv` fournit les coordonnées GPS pour le rendu sur la carte de l'IHM.

Scénario de validation type (console) : pour un trajet Paris vers Dijon en privilégiant le CO2 (poids 0.5) puis la durée (0.3) puis le prix (0.2), le moteur retourne en priorité l'itinéraire en TRAIN (CO2 faible) plutôt que l'itinéraire BUS direct, ce qui confirme que la pondération est bien prise en compte de bout en bout. En changeant l'ordre des critères pour privilégier le prix, le classement des voyages proposés est modifié en conséquence.

## Justification des choix de conception (critères ergonomiques)

Pour la conception de l'interface, nous nous sommes appuyés sur les **8 critères ergonomiques de Bastien et Scapin** présentés au cours 6.

### 1. Guidage

#### Incitation

A chaque etape l'utilisateur sait ce qu'il peut faire : les boutons portent un libelle clair ("Rechercher", "Valider ce trajet"), la fleche vers le bas a droite de chaque champ ville indique qu'une liste deroulante est disponible et la poignee de drag sur chaque slider invite explicitement au glisser-deposer.

#### Groupement / distinction entre items

Les sliders Temps / CO2 / Prix sont regroupés visuellement dans un encadré pointillé, séparé du bloc « Villes » et du bouton « Rechercher ». Sur une carte de trajet, les trois coûts (prix, CO2, durée) sont séparés par un petit séparateur graphique pour qu'on les distingue d'un coup d'œil. La barre filtres Avion / Train / Bus est isolée dans sa propre pastille blanche au-dessus de la carte.

#### Feedback immédiat

Toute action utilisateur produit un retour visible : un slider déplacé met à jour les valeurs affichées à côté du sous-titre, un bouton-filtre cliqué change de couleur instantanément et la liste de résultats est redessinée, un trajet coché reçoit une bordure verte épaisse et apparaît sur la carte, le signet favori change d'image dès le clic.

#### Lisibilité

Les libellés utilisent une seule police (Arial) avec deux graisses (gras pour les titres, normal pour le reste). Les couleurs ont été choisies pour un bon contraste sur fond blanc (texte gris foncé `#222`, gris `#555` pour les sous-titres, jamais de texte clair sur fond clair). Les tailles de police restent au-dessus de 12 pt.

### 2. Charge de travail

#### Brièveté (concision, actions minimales)

L'ordre d'importance des trois critères est exprimé en réordonnant les sliders par glisser-déposer plutôt qu'en saisissant trois nombres dont la somme devrait faire 1. Cela supprime à la fois la frappe et la contrainte mentale de vérifier la somme. De même la version console demande à l'utilisateur de choisir 1, 2 ou 3 au lieu de saisir trois poids décimaux.

Côté villes, l'autocomplétion permet de sélectionner une ville en un seul clic dans la liste déroulante au lieu de la taper entièrement.

#### Densité informationnelle

Chaque carte de trajet presente uniquement les informations necessaires a la decision : icone du mode principal, les trois couts totaux avec un indicateur de comparaison (triangle vers le haut si meilleur, vers le bas si pire), la liste des villes traversees et un signet. Le detail complet segment par segment n'apparait qu'au double-clic, pour ne pas surcharger la liste.

### 3. Contrôle explicite

#### Actions explicites

Le système n'effectue de recherche qu'au clic sur « Rechercher » (panneau préférences) ou suite à un choix dans une liste déroulante (panneau résultats). Un trajet n'est ajouté à l'historique que lorsque l'utilisateur clique explicitement sur « Valider ce trajet » dans la vue détail.

#### Contrôle utilisateur

L'utilisateur peut a tout moment revenir en arriere via la fleche retour presente dans chaque panneau, basculer vers l'historique via l'icone dediee, et deselectionner un trajet de la carte d'un simple clic. Aucun panneau ne se ferme sans une action explicite de l'utilisateur.

### 4. Adaptabilité

#### Flexibilité

Plusieurs façons d'accomplir la même action sont proposées : on peut taper une ville au clavier ou la sélectionner dans la liste, déclencher la recherche depuis le panneau préférences ou la relancer depuis l'en-tête du panneau résultats. La barre de filtres Avion / Train / Bus permet de raffiner les résultats sans repasser par une nouvelle recherche.

#### Prise en compte de l'expérience de l'utilisateur

Les favoris et l'historique sont chargés depuis le disque au démarrage : un utilisateur récurrent retrouve immédiatement ses trajets habituels. Le panneau d'accueil pré-remplit Paris / Lyon comme exemple, mais ces valeurs sont remplaçables en un clic pour un utilisateur expérimenté.

### 5. Gestion des erreurs

#### Protection contre les erreurs

La ville choisie dans le champ départ est automatiquement désactivée dans le menu d'autocomplétion du champ arrivée, ce qui empêche le cas  départ = arrivée. La normalisation des accents (`Normalisation.sansAccent`) absorbe silencieusement les divergences d'orthographe.

Dans la version console, les saisies non numériques pour les poids ou les bornes sont rejetées par une boucle qui redemande tant que l'entrée n'est pas correcte (`NumberFormatException` interceptée).

#### Qualité des messages d'erreurs

Les exceptions personnalisées (`VilleInexistanteException`, `DonneeInvalideException`) portent un message lisible précisant la cause (« Ville non trouvée : Berlin », « Ligne (3) non valide : Le champs 2 est vide »).

#### Correction des erreurs

Dans la version console, lorsque la saisie est rejetée, l'application réaffiche immédiatement la même invite plutôt que d'interrompre la session, permettant à l'utilisateur de corriger sans repartir de zéro.

### 6. Homogénéité / cohérence

Les choix graphiques sont conservés pour des contextes identiques : les cartes de trajet ont exactement la même structure dans le panneau résultats, dans la vue favoris et dans l'historique (mêmes icônes, mêmes couleurs, même disposition prix / CO2 / durée). Les modalités utilisent les mêmes couleurs partout (vert `#8BC34A` pour le train, orange pour l'avion, bleu `#42A5F5` pour le bus), aussi bien sur les boutons-filtres que sur la timeline du détail. Tous les panneaux ont les mêmes dimensions et le même ancrage dans l'overlay, ce qui évite tout effet de saut entre deux panneaux.

### 7. Signifiance des codes et dénominations

Les libelles utilisent un vocabulaire metier directement comprehensible ("Train", "Avion", "Bus", "kg CO2", "euros", "min") et jamais de jargon informatique. Les indicateurs de comparaison (triangle vers le haut, vers le bas, ou tiret pour la reference) sont universellement lus comme "meilleur / pire / equivalent". La feuille verte sur le trajet le moins polluant signifie "ecologique" sans avoir besoin d'un libelle.

### 8. Compatibilité

L'interface reprend des codes connus de l'utilisateur : un champ de saisie avec flèche déroulante (comme un combo box standard), un trait pointillé entre deux pins pour représenter un trajet (comme dans les applications de cartographie grand public (google maps ^^)), une timeline verticale pour le détail d'un voyage (comme dans les applis de réservation de transport), un signet pour les favoris. La carte OpenStreetMap utilisée par MapJFX est familière à tout utilisateur d'un navigateur web.

La cohérence entre la version console et la version graphique est également préservée : les deux utilisent les mêmes fichiers CSV, le même moteur de recherche et la même définition des poids principal / secondaire / tertiaire (0.5 / 0.3 / 0.2).

## Analyse qualitative et quantitative des tests

La V3 fait l'objet de deux types de validation : des tests automatisés pour la partie POO/métier, et des tests manuels pour la partie présentation (JavaFX), qui se prête moins bien aux tests unitaires.

Côté **POO/métier**, les nouvelles fonctionnalités sont couvertes par des tests automatisés :

- `MoteurRechercheTest` couvre la façade et la nouvelle surcharge `rechercher(Voyageur, ...)` qui prend en compte la pondération multi-critères.
- `PlateformeTest` valide la construction du graphe pondéré (`construireGraphe`) et le dédoublement des sommets par modalité.
- `VoyageurTest` vérifie que la somme des poids est égale à 1.0 (et la levée d'`IllegalArgumentException` sinon).
- `VoyageComparateurTest` contrôle l'ordre de tri pondéré, et `FiltrageBorneTest` le respect des bornes maximales (`respecteBornes`).
- `TrajetStorageTest` vérifie la sauvegarde et le rechargement de la liste de voyages sérialisée en binaire.


Côté **IHM**, les composants visuels (`PreferencesPanelView`, `ResultatsPanelView`, `DetailPanelView`, `HistoriquePanelView`, `ContrastRangeFilter`) ont été validés par **tests manuels** au cours du développement, en suivant les scénarios principaux : recherche simple, recherche multi-critères, sélection multiple, mise en favori, validation d'un trajet vers l'historique, redémarrage de l'application avec persistance.



# Répartition des rôles 

Pour la version 1 et 2, voir le pdf répartition des rôles (`/rapport/repartition-roles.pdf`). Pour la v3, le travail à été réparti mais pas noté dans un document.
La répartition est disponible également dans les auteurs des classes dans la javadoc.
