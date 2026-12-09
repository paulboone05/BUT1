# Git

**PULL** avant de commencer à bosser : `git pull origin main`

*Bien se rendre sur **sa branche**  et **COMMIT** avant de pull le main* 

Travailler sur une **BRANCHE** : `git checkout -b <type>/nom-travail` Ex : 

- `git checkout -b fix/correction-methode-a`
- `git checkout -b feature/ajout-de-classe-b`

Commits clairs : 

- `feat:` -> Nouvelle fonctionnalité 
- `fix:` -> Correction de bugs
- `refactor:` -> Restructuration sans changer le comportement
- `docs:` -> Documentation 
- `test:` -> Ajout / Modification de test

**PUSH** la branche : `git push feature/nom-feature`

[Convention de commits](https://www.conventionalcommits.org/fr/v1.0.0/).

Puis Merge Request sur gitlab

## Commandes pratiques 
- `git commit --amend -m "feature: le bon message"` -> Pour changer le message du commit précédent en cas d'erreur

-`git log --oneline --graph` -> pour voir l'historique des commits

## A eviter 

`git push --force origin main` -> NE **JAMAIS** forcer le push sur main

`git add .` -> déconseillé, c'est préférable d'ajouter les fichiers 1 à 1 pour éviter les commits de fichiers indésirables

## Les tags 

Pour les livrables du projet, c'est des commits spécifiques qui seront vérifiés, les commits tagués.

- `git tag` -> lister les tags existants 
- `git tag -a <nom-du-tag>` -> Créer un tag
- `git tag -a <nom-du-tag> <commit-id>` -> Etiqueter un commit
- `git checkout <nom-du-tag>` -> Consulter l'état du dépot à un tag donné (les livrables attendus)
- `git -d <nom-du-tag>` -> Supprimer un tag

# Tests

## Activer les test (dans l'IDE)

Installer le pack d'extensions 'Extension Pack for Java' de Microsoft.

Aller dans l'onglet Test tout à gauche de l'IDE, puis cliquer sur 'Activer les test' puis sélectionner Junit Jupiter.

## Executer les test dans le terminal avec MAVEN (au cas ou)

```bash
# Tous les tests
mvn test

# Une seule classe de test
mvn test -Dtest=NomDeLaClasseTest

# Un seul test spécifique
mvn test -Dtest=NomDeLaClasseTest#nomDeLaMethodeTest
```

## Ecrire des test 

Creer une classe test dans le package test ayant pour nom \<classe-a-tester>Test (ex : Pour tester la classe Sommet : SommetTest)

Bien faire un test par methode et ne pas tester trop de choses dans la meme methode

**Convention de nommage des méthodes de test** : should [ Résultat ] When [ Condition ]. Ex : 

- `ShouldAddTwoPositivesNumbers`
- `ShouldHandleNegativeNumbers`

Pour éviter l'affichage des noms à ralonge dans la console de test ajouter ça juste au dessus de la ligne de signature de la fonction: 

`@DisplayName("<Nom de la methode de test>")`

Pour préciser qu'une méthode est une méthode de test, mettre un `@Test` au dessus

Autres possibilités d'@ : 

- `@BeforeAll` -> Methode qui va s'executer avant tout les tests 
- `@BeforeEach` -> Methode qui va s'executer avant chaque test
- `@AfterAll` -> Methode qui va s'executer après tout les tests
- `@AfterEach` -> Methode qui va s'executer après chaque test

Pour les tests en eux même, il faut utiliser des Assert. ex : 

`AssertEquals(2, (1+1));`

Liste des possibilitées d'assert : 

- `assertEquals()` / `assertNotEquals()` -> pour vérifier l’égalité ou la différence entre deux valeurs de type primitif ou deux objets (via equals())
- `assertTrue()` / `assertFalse()` -> pour vérifier que la valeur fournie en paramètre est vraie ou fausse
- `assertNull()` / `assertNotNull()` -> pour vérifier que l’objet fourni en paramètre est ou n’est pas null
- `assertSame()` / `assertNotSame()` -> pour vérifier que les deux objets fournis en paramètre font ou ne font pas référence à la même entité

L'ordre des paramètres dans un assert est important : Assert...(\<valeur-attendue>, \<appel-de-la-fonction-a-tester>)



# Ecrire du code propre

## Convention de nommage 

|type|Convention|
|:--:|:--------:|
|classe|PascalCase|
|methode|camelCase|
|variable|camelCase|
constante|UPPER_SNAKE_CASE|
|package|tout.en.minuscules|


Les fonctions et variables doivent avoir un nom clair et identifiable en fonction de leur rôle

Une classe = une responsabilité 

Une méthode doit pouvoir être résumée en une phrase, sinon c'est qu'elle est pas assez découpée.

## Ecriture de code

Ecrire les cas d'erreurs puis a la fin le cas de réussite. Ex : 

```java
public boolean isUserEligible(User user){
    if(user == null){
        return false;
    }
    if(user.salaire > User.SMIC){
        return false;
    }
    return true;
}
```

# Javadoc 

Tout les commentaires javadoc sont sous la forme `/** ... */` ou `/// ... `

## Javadoc de classe

```java
/**
 * Résumé explicatif de ce que représente la classe
 * <p>
 * Légers détails sur la classe (ses attributs, certaines fonctionnalitées)
 * </p>
 * 
 * @author Prénom Nom
 * @version 1.0 (ou 2.0 ou 3.0 selon le livrable)
 * @since date de création de la classe (AAAA-MM-JJ)
 */ 
public class Class{
    ...
}
```

## Javadoc de méthodes 

Tags pricipaux : 
- `@param` -> décrit un paramètre
- `@return` -> Décrit la valeur de retour
- `@throws` -> Décrit une exception possible

```java
/**
 * Résumé explicatif de la fonction de la méthode
 * <p>
 * Détails sur le fonctionnement / l'utilisation
 * </p>
 * 
 * @param paramètre1 description du premier paramètre
 * @param paramètre2 description du 2e paramètre
 * ...
 * @return description du retour
 * @throws TypeException si <condition pour le throws>
 */
public String methode(String parametre1, int parametre2){
    ...
}
```

## Documenter un champs si c'est pertinent

Exemple: 

```java
/// Nombre maximum de tentatives de connexion avant le blocage du comtpe
private static final int MAX_LOGIN_ATTEMPS = 3;
```

## Ce qu'il faut évite de documenter

Les methodes transparentes (getter, setter, etc)

Commentaire qui paraphrase le code.

## Pour générer la javadoc 

### Avec Maven (voir plus bas)

```bash
mvn javadoc:javadoc
```

Doc générée dans `target/reports/apidocs/` -> ouvrir `index.html `

# MAVEN

Maven est un outil qui permet la gestion de projet : 
- la gestion des dépendaces 
- la compilation 
- l'execution des tests
- la création du jar

## Ajouter une dépendance 

se rendre sur ce site [https://mvnrepository.com/](https://mvnrepository.com/)

puis rechercher la dépendance, la version et copier coller le code \<dependency> dans la partie \<dependencies> du pom.xml

Le téléchargement sera automatique

## Commandes maven

| **Commande** | **Ce qu'elle fait** |
| --- | --- |
| **`mvn compile`** | Compile le code source |
| **`mvn test`** | Compile + exécute tous les tests |
| **`mvn package`** | Compile + teste + crée le .jar dans target/ |
| **`mvn clean`** | Supprime le dossier target/ |
| **`mvn clean install`** |nettoie, compile, teste, package |
| **`mvn javadoc:javadoc`** | Génère la Javadoc  |