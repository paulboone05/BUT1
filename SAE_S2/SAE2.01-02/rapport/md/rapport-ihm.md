---
title: Rapport IHM SAé 2.02 
author: Paul BOONE, Lucas DUBOIS, Mathias THIEBAUT
date: 2026-06-12
---

# Lancement du projet

## Vidéo

Lien de la vidéo : 

[https://www.youtube.com/watch?v=fFy2iCXvXfc](https://www.youtube.com/watch?v=fFy2iCXvXfc)

## Positionnement des ressources

Le code de la partie IHM est intégré au même projet Maven que la partie POO :

- `src/main/java/fr/ulille/view/` : vues JavaFX (`MainView`, `PreferencesPanelView`, `ResultatsPanelView`, `DetailPanelView`, `HistoriquePanelView`, `PanelView`, `TrajetData`, `TrajetDataFactory`)
- `src/main/java/fr/ulille/view/components/` : composant `ContrastRangeFilter` (slider double poignée)
- `src/main/java/fr/ulille/controller/` : `MapController` (contrôleur de la carte)
- `src/main/java/fr/ulille/` : points d'entrée `AppJFX` (classe `Application` JavaFX) et `LauncherJFX` (initialisation des propriétés de rendu)
- `src/main/resources/fr/ulille/icons/` : icônes de l'interface (modes de transport, flèches, signets, etc.)
- `src/main/resources/fr/ulille/data/coordonees.csv` : coordonnées GPS des villes pour le rendu sur la carte OpenStreetMap

## Commande de lancement

Un seul JAR exécutable est produit à la racine du projet par `mvn package`. Pour lancer la version graphique :

```
java -jar F2-1.0.jar IHM
```

Le lanceur `fr.ulille.Launcher` lit le premier argument et délègue à `LauncherJFX.main` qui démarre l'application JavaFX. Toutes les exceptions remontées par l'IHM sont interceptées et reportées sur la sortie d'erreur avec un code de sortie distinct, ce qui évite tout plantage brutal.

# Capture d'écran de l'application

![Capture d'écran de l'application IHM](./rapport/img/screenshot.png){width=90%}

# Justification des choix de conception (critères ergonomiques)

Pour la conception de l'interface, nous nous sommes appuyés sur les **8 critères ergonomiques de Bastien et Scapin** présentés au cours 6.

## 1. Guidage

### Incitation

A chaque etape l'utilisateur sait ce qu'il peut faire : les boutons portent un libelle clair ("Rechercher", "Valider ce trajet"), la fleche vers le bas a droite de chaque champ ville indique qu'une liste deroulante est disponible et la poignee de drag sur chaque slider invite explicitement au glisser-deposer.

### Groupement / distinction entre items

Les sliders Temps / CO2 / Prix sont regroupés visuellement dans un encadré pointillé, séparé du bloc « Villes » et du bouton « Rechercher ». Sur une carte de trajet, les trois coûts (prix, CO2, durée) sont séparés par un petit séparateur graphique pour qu'on les distingue d'un coup d'oeil. La barre filtres Avion / Train / Bus est isolée dans sa propre pastille blanche au-dessus de la carte.

### Feedback immédiat

Toute action utilisateur produit un retour visible : un slider déplacé met à jour les valeurs affichées à côté du sous-titre, un bouton-filtre cliqué change de couleur instantanément et la liste de résultats est redessinée, un trajet coché reçoit une bordure verte épaisse et apparaît sur la carte, le signet favori change d'image dès le clic.

### Lisibilité

Les libellés utilisent une seule police (Arial) avec deux graisses (gras pour les titres, normal pour le reste). Les couleurs ont été choisies pour un bon contraste sur fond blanc (texte gris foncé `#222`, gris `#555` pour les sous-titres, jamais de texte clair sur fond clair). Les tailles de police restent au-dessus de 12 pt.

## 2. Charge de travail

### Brièveté (concision, actions minimales)

L'ordre d'importance des trois critères est exprimé en réordonnant les sliders par glisser-déposer plutôt qu'en saisissant trois nombres dont la somme devrait faire 1. Cela supprime à la fois la frappe et la contrainte mentale de vérifier la somme. De même la version console demande à l'utilisateur de choisir 1, 2 ou 3 au lieu de saisir trois poids décimaux.

Côté villes, l'autocomplétion permet de sélectionner une ville en un seul clic dans la liste déroulante au lieu de la taper entièrement.

### Densité informationnelle

Chaque carte de trajet presente uniquement les informations necessaires a la decision : icone du mode principal, les trois couts totaux avec un indicateur de comparaison (triangle vers le haut si meilleur, vers le bas si pire), la liste des villes traversees et un signet. Le detail complet segment par segment n'apparait qu'au double-clic, pour ne pas surcharger la liste.

## 3. Contrôle explicite

### Actions explicites

Le système n'effectue de recherche qu'au clic sur « Rechercher » (panneau préférences) ou suite à un choix dans une liste déroulante (panneau résultats). Un trajet n'est ajouté à l'historique que lorsque l'utilisateur clique explicitement sur « Valider ce trajet » dans la vue détail.

### Contrôle utilisateur

L'utilisateur peut a tout moment revenir en arriere via la fleche retour presente dans chaque panneau, basculer vers l'historique via l'icone dediee, et deselectionner un trajet de la carte d'un simple clic. Aucun panneau ne se ferme sans une action explicite de l'utilisateur.

## 4. Adaptabilité

### Flexibilité

Plusieurs façons d'accomplir la même action sont proposées : on peut taper une ville au clavier ou la sélectionner dans la liste, déclencher la recherche depuis le panneau préférences ou la relancer depuis l'en-tête du panneau résultats. La barre de filtres Avion / Train / Bus permet de raffiner les résultats sans repasser par une nouvelle recherche.

### Prise en compte de l'expérience de l'utilisateur

Les favoris et l'historique sont chargés depuis le disque au démarrage : un utilisateur récurrent retrouve immédiatement ses trajets habituels. Le panneau d'accueil pré-remplit Paris / Lyon comme exemple, mais ces valeurs sont remplaçables en un clic pour un utilisateur expérimenté.

## 5. Gestion des erreurs

### Protection contre les erreurs

La ville choisie dans le champ départ est automatiquement désactivée dans le menu d'autocomplétion du champ arrivée, ce qui empêche le cas départ = arrivée. La normalisation des accents (`Normalisation.sansAccent`) absorbe silencieusement les divergences d'orthographe.

### Qualité des messages d'erreurs

Les exceptions personnalisées (`VilleInexistanteException`, `DonneeInvalideException`) portent un message lisible précisant la cause (« Ville non trouvée : Berlin », « Ligne (3) non valide : Le champs 2 est vide »).

### Correction des erreurs

Toute saisie incorrecte est rejetée sans interrompre la session : l'utilisateur peut corriger directement sans relancer l'application.

## 6. Homogénéité / cohérence

Les choix graphiques sont conservés pour des contextes identiques : les cartes de trajet ont exactement la même structure dans le panneau résultats, dans la vue favoris et dans l'historique (mêmes icônes, mêmes couleurs, même disposition prix / CO2 / durée). Les modalités utilisent les mêmes couleurs partout (vert `#8BC34A` pour le train, orange pour l'avion, bleu `#42A5F5` pour le bus), aussi bien sur les boutons-filtres que sur la timeline du détail. Tous les panneaux ont les mêmes dimensions et le même ancrage dans l'overlay, ce qui évite tout effet de saut entre deux panneaux.

## 7. Signifiance des codes et dénominations

Les libelles utilisent un vocabulaire metier directement comprehensible ("Train", "Avion", "Bus", "kg CO2", "euros", "min") et jamais de jargon informatique. Les indicateurs de comparaison (triangle vers le haut, vers le bas, ou tiret pour la reference) sont universellement lus comme "meilleur / pire / equivalent". La feuille verte sur le trajet le moins polluant signifie "ecologique" sans avoir besoin d'un libelle.

## 8. Compatibilité

L'interface reprend des codes connus de l'utilisateur : un champ de saisie avec flèche déroulante (comme un combo box standard), un trait pointillé entre deux pins pour représenter un trajet (comme dans les applications de cartographie grand public), une timeline verticale pour le détail d'un voyage (comme dans les applis de réservation de transport), un signet pour les favoris. La carte OpenStreetMap utilisée par MapJFX est familière à tout utilisateur d'un navigateur web.

La cohérence entre la version console et la version graphique est également préservée : les deux utilisent les mêmes fichiers CSV, le même moteur de recherche et la même définition des poids principal / secondaire / tertiaire (0.5 / 0.3 / 0.2).

# Fonctionnalités de l'interface

## Saisie des villes

Les champs villes de départ et d'arrivée sont implémentés comme des `TextField` couplés à un `ContextMenu` d'autocomplétion (méthode `createSearchableComboBox`). Au fur et à mesure de la saisie, le menu est filtré dynamiquement. La ville déjà choisie dans l'autre champ est marquée désactivée pour empêcher le cas `départ = arrivée`. Les accents sont gérés via `Normalisation.sansAccent`.

## Expression des préférences sur les trois critères

Le composant `ContrastRangeFilter` est un double slider. Il permet de fixer simultanément la borne minimale et la borne maximale d'un critère. Les trois sliders (Temps, CO2, Prix) sont empilés dans une `VBox` et peuvent être **réordonnés par glisser-déposer** : le critère placé en première position reçoit le poids 0.5, le deuxième 0.3, le troisième 0.2. Cette mécanique remplace une saisie numérique par une interaction visuelle directe et garantit que la somme des poids fait toujours 1.

## Représentation des résultats

Chaque trajet est représenté par une **carte** contenant : l'icône du mode principal, les trois coûts totaux (prix, CO2, durée) accompagnés d'un petit triangle indicateur (vert si meilleur, rouge si pire) par rapport au premier voyage de la liste, l'itinéraire sous forme `Ville1 > Ville2 > ...` avec une icône de transport sous chaque chevron, et un signet favori cliquable.

Le trajet le moins polluant reçoit une petite icône feuille verte au centre de la carte, ce qui constitue le mécanisme de *nudging* écoresponsable demandé par le sujet.

## Visualisation de l'historique

Le panneau `HistoriquePanelView` propose deux onglets : "Tous" (historique complet) et "Favoris" (uniquement les trajets marqués). Chaque trajet est représenté par la même carte que dans les résultats, ce qui assure la cohérence visuelle. Un clic sur une carte rouvre la vue détail correspondante. Le signet favori reste cliquable directement depuis l'historique.

## Carte interactive

La carte `MapJFX` affiche en arrière-plan une vue OpenStreetMap centrée sur la France. Quand un utilisateur sélectionne un trajet dans le panneau des résultats, le tracé correspondant apparaît sur la carte. Plusieurs trajets peuvent être sélectionnés en même temps pour faciliter la comparaison visuelle.

## Filtre global par mode de transport

Une barre flottante en haut à droite expose trois boutons (Avion, Train, Bus). Cliquer dessus active ou désactive le mode correspondant. Le filtre est global : il s'applique à la fois aux résultats de recherche, à l'historique et aux favoris, via la méthode `refreshFilter()` du panneau courant.

# Architecture de la couche vue

La V3 sépare clairement les trois rôles vus en cours :

- **Modèle** : les classes `Voyage`, `Voyageur`, `Plateforme`, `Arete`, `Correspondance`, `MoteurRecherche` héritées des V1 et V2.
- **Vue** : la classe abstraite `PanelView` (qui hérite de `VBox`) sert de base aux quatre panneaux flottants : `PreferencesPanelView`, `ResultatsPanelView`, `DetailPanelView`, `HistoriquePanelView`. La fabrique `TrajetDataFactory` reconstruit les objets `TrajetData` à partir d'un `Voyage` désérialisé (favoris/historique au démarrage).
- **Contrôleur** : `MapController` gère l'affichage des trajets sur la carte (ajout / retrait de tracés, marqueurs). La classe `MainView` est le point d'entrée de la vue et gère également les transitions entre les panneaux.

# Tests

Les composants visuels (`PreferencesPanelView`, `ResultatsPanelView`, `DetailPanelView`, `HistoriquePanelView`, `ContrastRangeFilter`) ont été validés par **tests manuels** au cours du développement, en suivant les scénarios principaux : recherche simple, recherche multi-critères, sélection multiple, mise en favori, validation d'un trajet vers l'historique, redémarrage de l'application avec persistance.

Les tests automatisés sur la couche métier (163 tests, 0 échec) garantissent que la couche vue s'appuie sur un modèle correct et qu'aucune régression n'a été introduite par les ajouts de la V3.

