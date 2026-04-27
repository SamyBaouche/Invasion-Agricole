# Invasion Agricole

Jeu 2D en JavaFX dans lequel vous pilotez un vaisseau extraterrestre pour capturer des vaches, éviter les projectiles des humains et progresser de niveau en niveau.

## Aperçu

`Invasion Agricole` est un projet Java modulaire construit avec Gradle.
Le jeu inclut:

- un écran d'accueil et un écran d'informations;
- une boucle de jeu temps réel (`AnimationTimer`);
- une caméra horizontale sur un niveau plus large que l'écran;
- un rayon de capture avec batterie (consommation/recharge);
- des niveaux progressifs avec vaches et humains;
- des collisions, projectiles, vies, mini-carte et mode débogage.

## Prérequis

D'après la configuration du projet (`build.gradle`):

- JDK **19**
- Gradle Wrapper (inclus: `gradlew`, `gradlew.bat`)
- macOS, Linux ou Windows

> Le projet utilise le plugin JavaFX Gradle (`org.openjfx.javafxplugin`), donc JavaFX est géré via Gradle.

## Lancer le jeu

### 1) Depuis le terminal (recommandé)

Dans le dossier racine du projet:

```bash
cd /Users/samybaouche/IdeaProjects/Invasion-Agricole
./gradlew run
```

Sur Windows:

```bat
gradlew.bat run
```

Si `gradlew` n'est pas exécutable (macOS/Linux):

```bash
chmod +x gradlew
./gradlew run
```

### 2) Depuis IntelliJ IDEA

- Ouvrir le dossier `Invasion-Agricole`.
- Laisser IntelliJ importer le projet Gradle.
- Exécuter la tâche Gradle `run` (ou la classe principale `ca.qc.bdeb.sim.tp2invasionagricole.Main`).

## Commandes utiles

```bash
./gradlew clean
./gradlew build
./gradlew test
./gradlew run
./gradlew jlink
```

- `jlink` génère une image runtime optimisée et une archive dans `build/distributions/`.

## Contrôles

### Gameplay

- `Fleche gauche` / `Fleche droite` / `Fleche haut` / `Fleche bas`: deplacer le vaisseau
- `Espace` (maintenir): activer le rayon de capture
- `ESC`: retour au menu (ou quitter depuis l'accueil)

### Touches de debug / triche

- `D`: activer/desactiver l'affichage debug (lignes et boites de collision)
- `Q`: activer/desactiver l'invincibilite
- `W`: ajouter une vie (max 4)
- `E`: recharger completement la batterie
- `I`: forcer la fin du niveau

## Regles du jeu

- Le but est de capturer des vaches avec le rayon puis de les faire toucher le vaisseau.
- Les humains lancent des projectiles (girouette, pot de fleurs, aimant) qui retirent des vies.
- Capturer des humains est possible; tous les 2 humains captures, vous recupererez 1 vie (jusqu'a 4).
- Quand les vies arrivent a 0, le vaisseau entre en chute puis la partie se termine.
- Un niveau est complete quand toutes les vaches ont ete capturees.

## Architecture (classes principales)

- `Main`: point d'entree JavaFX, scenes (accueil/infos/jeu), boucle de jeu, entrées clavier
- `Partie`: progression des niveaux, compteurs (vaches/humains), transitions, HUD
- `Vaisseau`: deplacement, acceleration/freinage, vies, etat invincible/chute
- `Rayon`: activation, extension verticale, interactions avec `Batterie`
- `Batterie`: gestion de charge, consommation et recharge, dessin de la barre
- `Camera`: suivi horizontal du vaisseau et conversion monde -> ecran
- `Decor`: ciel/sol/etoiles, objets de fond (granges/tracteurs)
- `Vache` / `Humain`: entites capturables, comportements et collisions
- `Projectile` + (`Aimant`, `Girouette`, `PotDeFleurs`): projectiles hostiles
- `MiniCarte`: representation simplifiee des positions (vaisseau/vaches)
- `Debogage`: overlays de debug
- `Input`: etat global des touches clavier

## Structure du projet

```text
Invasion-Agricole/
  build.gradle
  settings.gradle
  gradlew
  src/
    main/
      java/
        module-info.java
        ca/qc/bdeb/sim/tp2invasionagricole/
          Main.java
          Partie.java
          Vaisseau.java
          Camera.java
          ...
      resources/
        *.png
```

## Ressources graphiques

Les sprites et icones sont dans `src/main/resources/` (vaisseau, vaches, humains, projectiles, decor, intro, icone, etc.).

## Debogage et developpement

- Le mode debug (`D`) aide a visualiser:
  - zones de collision;
  - repères de camera (lignes verticales/horizontales).
- Les touches `Q/W/E/I` facilitent le test rapide de mecaniques (vies, batterie, transition de niveau).

## Depannage rapide

- **Erreur de version Java**: verifier que le JDK actif est bien la version 19.
- **`./gradlew` refuse l'execution**: appliquer `chmod +x gradlew`.
- **Le projet ne se lance pas dans l'IDE**:
  - reimporter le projet Gradle;
  - verifier la configuration JDK du projet;
  - lancer la tache Gradle `run` plutot qu'une configuration Java manuelle.

## Credits

Projet realise dans le cadre du cours **420-203-RE - Developpement de programmes dans un environnement graphique** (College de Bois-de-Boulogne).

Auteurs (selon l'ecran Infos du jeu):

- Samy Baouche
- Hugo Nathan Bele-Binda

Graphismes adaptes de:

- https://game-icons.net/
- https://openclipart.org/

