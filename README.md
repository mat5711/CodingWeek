# CodingWeek 2025
**TELECOM Nancy - 06/01 au 10/01**

![img.png](src/main/resources/assets/banner.png/img.png)

# Vidéo du rendu

[![Rendu](https://img.youtube.com/vi/UsKWp8rFVQw/0.jpg)](https://www.youtube.com/watch?v=UsKWp8rFVQw)

(Cliquer dessus pour aller sur youtube)

# Avancement

- [x] **Jour 1** : Création de la structure du projet. Prise en main du jeu et de ses règles. Première ébauche du jeu fonctionnelle sans la fin du jeu. Système de menu opérationnel (settings du jeu, sauvegarde des listes)
- [x] **Jour 2** : Jeu fonctionnel (mode normal). Stylisation en cours. Mode de jeu images (avec liste d'images customisables) en cours.
- [x] **Jour 3** : Sauvegarde des parties. Mode de jeu images. Mode de jeu blitz. Style.
- [x] **Jour 4** : Système requête IA. Statistiques des parties (teams, players). Mode de jeu DUO (en cours). Commencer à préparer readme et rendu final. 
- [x] **Jour 5** : Mode image. DUO et IA. Finalisation du projet. Rendu final.

# Fonctionnalités

## Modes de jeux

### Mode normal

![img_5.png](img_5.png)

C'est le code names que tout le monde connaît :
- 2 équipes
- Au moins 1 espion par équipe
- Chaque espion doit faire deviner à son équipe les mots qui lui sont associés (par couleur) 

Ce mode de jeu assez relax peut être sauvegardé dans un fichier, et restauré n'importe quand !

### Mode images

![img_4.png](img_4.png)

C'est la même chose mais avec des images à la place des mots.

### Mode blitz

Que ce soit en images ou en mots, rajoutez de la difficulté avec un temps limité pour chaque tour !

### Mode duo

Notre implémentation du mode duo permet aussi de le faire en solo contre une IA !
Le principe :
- 2 joueurs
- Chaque joueur doit faire deviner SES cartes vertes de SA carte clé à son partenaire
- Si le partenaire tombe sur une carte noire de la personne qui fait deviner, c'est perdu !
- Il y a un nombre de tours limités

## Gestions des decks

### Mode mots

Les joueurs peuvent customiser le jeu en créant des listes de mots personnalisées !

### Mode images

De même, les joueurs peuvent customiser le jeu en créant des listes d'images personnalisées !

# Exemple déroulement d'une partie normale

## Choix des paramètres

1. Choix des équipes

![img.png](img.png)

2. Choix des paramètres annexes

![img_1.png](img_1.png)

## Déroulement d'une partie

Le panneau de gauche affiche des informations sur la partie actuelle. Par exemple ici les rouges commencent.

Les espsions peuvent savoir quels mots ils doivent faire deviner en affichant la carte clé.
![img_3.png](img_3.png)

Les espions doivent ensuite envoyer un indice aux joueurs, qui va s'afficher dans l'historique des indices à droite.
![img_6.png](img_6.png)

Ensuite les joueurs cliquent sur les cartes qu'ils pensent être associées

# Utilisation

## Pré-requis

Aucun, si ce n'est gradle pour compiler le projet.

## Compilation

Cela génère un jar : `build/libs/grp03.jar`

```
./gradlew build
```

## Lancement


### Gradlew
Pour compiler et lancer le projet, il suffit de lancer la commande suivante depuis le dossier racine du projet. :

```bash
./gradlew run
```

### Jar

Pour lancer le jar : 

```bash
java -jar --module-path $PATH_TO_JAVAFX_SDK/lib --add-modules javafx.controls,javafx.fxml release/grp03.jar
```
# Auteurs

- Mathieu BREIT
- Ewan DECIMA
- Marc LICHTNER
- Lancelot VANRULLEN





