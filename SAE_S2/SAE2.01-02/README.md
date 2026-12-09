# Sae Développement d'application S2 

BOONE Paul
THIEBAUT Mathias
DUBOIS Lucas


## Structure du projet 

- **Fichiers sources** : les fichiers sources de l'application se trouvent dans `src/main/java/fr/ulille`.
- **Fichiers de test** : les fichiers sources de l'application se trouvent dans `src/test/java/fr/ulille`.
- **Librairies** : Toutes les librairies sont référencées dans le pom.xml, y compris la librairie de la sae, qui est en plus présente dans le `local-repo`.
- **Les diagrammes UML** :  les diagrammes sont générés par l'outil [PlantUML](https://plantuml.com/), les fichiers de création de l'UML ainsi que le png du diagramme UML de l'application se trouvent dans `uml`

## Compiler / Executer le projet 

Le projet est fait avec *Maven*, par conséquent les commandes de compilation et d'execution sont très simples : 

```bash
mvn package
java -jar *F2-1.0.jar* [IHM|POO] 
```

L'appel de java -jar  avec IHM ouvrira l'interface graphique tandis que POO ouvrira l'interface console
## Compiler les rapports

Pour compiler les rapports il suffit d'executer les commandes suivantes : 

```bash
pandoc rapport/md/rapport.md -o rapport.pdf  --pdf-engine=pdflatex  -V geometry:margin=2cm  -V figurePosition=H -H rapport/style/header.tex --toc --toc-depth=4 --number-sections --syntax-highlighting=tango


pandoc rapport/md/rapport-poo.md -o rapportpoo.pdf  --pdf-engine=pdflatex  -V geometry:margin=2cm  -V figurePosition=H -H rapport/style/header.tex --toc --toc-depth=4 --number-sections --syntax-highlighting=tango


pandoc rapport/md/rapport-ihm.md -o rapportihm.pdf  --pdf-engine=pdflatex  -V geometry:margin=2cm  -V figurePosition=H -H rapport/style/header.tex --toc --toc-depth=4 --number-sections --syntax-highlighting=tango
```
