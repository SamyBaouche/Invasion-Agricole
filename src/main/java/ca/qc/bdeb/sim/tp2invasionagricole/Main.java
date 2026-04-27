package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Point d'entree JavaFX du jeu.
 * Gere les scenes (accueil, infos, jeu), la boucle de jeu et les raccourcis clavier.
 */
public class Main extends Application {
    public static final double LARGEUR = 900, HAUTEUR = 520;

    private Stage stage;
    private Vaisseau vaisseau;
    private List<Vache> vaches; // Liste de vaches

    private List<Humain> humains;
    private Decor decor;
    private Rayon rayon;
    private Batterie batterie;
    private Camera camera;
    private Partie partie; // Gestion des niveaux

    private boolean jeuEnCours = true;

    private Debogage debug;

    protected static final long DELAI_APPUI_MS = 750; // Délai de 500 ms
    protected long dernierAppuiQ = 0;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Invasion Agricole");
        stage.setResizable(false);

        // Définir l'icône de la fenêtre
        var icone = new Image("icone.png");
        stage.getIcons().add(icone);

        // Affiche la scène d'accueil au démarrage
        stage.setScene(sceneAccueil());
        stage.show();
    }

    private Scene sceneAccueil() {
        // Ecran d'accueil statique: fond + image d'intro + boutons.
        var canvas = new Canvas(LARGEUR, HAUTEUR);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#1A1A1A"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        var imageIntro = new Image("intro.png");
        var imageIntroView = new ImageView(imageIntro);

        var boutonJouer = new Button("Jouer!");
        boutonJouer.setMinWidth(100);
        boutonJouer.setMinHeight(50);
        boutonJouer.setFont(new Font(25));
        boutonJouer.setOnAction(e -> {
            reinitialiserJeu();
            stage.setScene(sceneJeu());
        });

        var boutonInfos = new Button("Infos");
        boutonInfos.setMinWidth(100);
        boutonInfos.setMinHeight(50);
        boutonInfos.setFont(new Font(25));
        boutonInfos.setOnAction(e -> stage.setScene(sceneInfos()));

        var affichageBoutons = new VBox(30, boutonJouer, boutonInfos);
        affichageBoutons.setAlignment(Pos.CENTER);

        var affichageScene = new StackPane(canvas, imageIntroView, affichageBoutons);
        var sceneAccueil = new Scene(affichageScene, LARGEUR, HAUTEUR);

        sceneAccueil.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });

        return sceneAccueil;
    }

    private Scene sceneInfos() {
        // Ecran d'informations avec credits, description et retour au menu.
        var canvas = new Canvas(LARGEUR, HAUTEUR);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#1A1A1A"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        var imageVache = new Image("mini-vache.png");
        var imageAlien = new Image("extraterrestre.png");
        var banniereImages = new HBox(5);
        banniereImages.setAlignment(Pos.CENTER);

        for (int i = 0; i < 24; i++) {
            var imageView = new ImageView(i % 2 == 0 ? imageVache : imageAlien);
            imageView.setFitHeight(40);
            imageView.setPreserveRatio(true);
            banniereImages.getChildren().add(imageView);
        }

        var banniereAffichage = new VBox(banniereImages);
        banniereAffichage.setPadding(new Insets(2, 2, 0, 2));
        banniereAffichage.setAlignment(Pos.TOP_CENTER);

        var titre = new Text("Invasion Agricole");
        titre.setFont(new Font(75));
        titre.setFill(Color.WHITE);

        var nomsEquipe = new Text(" Samy Baouche 2233418\n Hugo Nathan Bele-Binda 2233597");
        nomsEquipe.setFont(new Font(30));
        nomsEquipe.setFill(Color.WHITE);

        Text descriptionTravail = getDescriptionTravail();

        var retourBouton = new Button("Retour");
        retourBouton.setFont(new Font(16));
        retourBouton.setMinSize(40, 20);
        retourBouton.setOnAction(e -> stage.setScene(sceneAccueil()));

        var contenuSceneInfos = new VBox(30, titre, nomsEquipe, descriptionTravail, retourBouton);
        contenuSceneInfos.setAlignment(Pos.CENTER);

        var affichageSceneInfos = new StackPane(canvas, banniereAffichage, contenuSceneInfos);
        var sceneInfos = new Scene(affichageSceneInfos, LARGEUR, HAUTEUR);

        sceneInfos.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                stage.setScene(sceneAccueil());
            }
        });

        return sceneInfos;
    }

    private static Text getDescriptionTravail() {
        Text descriptionTravail;
        descriptionTravail = new Text(
                """
                        Travail remis à Nicolas Hurtubise et Salwa Mbarek. Graphismes adaptés de
                        https://game-icons.net/ et de https://openclipart.org/. Développé dans le cadre du cours
                        420-203-RE - Développement de programmes dans un environnement graphique, au
                        Collège de Bois-de-Boulogne."""
        );
        descriptionTravail.setFont(new Font(16));
        descriptionTravail.setFill(Color.WHITE);
        return descriptionTravail;
    }

    private Scene sceneJeu() {
        // Initialisation complete d'une partie jouable.
        var root = new Pane();
        var canvas = new Canvas(LARGEUR, HAUTEUR);
        decor = new Decor();
        camera = new Camera();
        root.getChildren().add(canvas);

        GraphicsContext gc = canvas.getGraphicsContext2D();
        vaisseau = new Vaisseau(400, 100, camera, this);
        batterie = new Batterie(0.25, 0.20, "batterie.png");
        rayon = new Rayon(100, batterie);
        vaches = new ArrayList<>();
        partie = new Partie(vaisseau, vaches, humains); // Initialiser la gestion des niveaux
        partie.reinitialiserNiveau(); // Générer les vaches du premier niveau


        AnimationTimer timer = new AnimationTimer() {
            private long dernierTemps = System.nanoTime();

            @Override
            public void handle(long maintenant) {
                if (!jeuEnCours) {
                    stop(); // Arrêter l'animation si le jeu est terminé
                    return;
                }

                // Delta en secondes pour des mouvements independants du FPS.
                double deltaTime = (maintenant - dernierTemps) * 1e-9;

                mettreAJour(deltaTime);
                dessiner(gc);

                // Vérifier la fin du niveau
                partie.verifierFinNiveau(gc);

                dernierTemps = maintenant;
            }
        };

        timer.start();

        Scene sceneJeu = getScene(root, timer);


        return sceneJeu;
    }

    private Scene getScene(Pane root, AnimationTimer timer) {
        Scene sceneJeu = new Scene(root, LARGEUR, HAUTEUR);

        // Les touches de deplacement sont memorisees dans Input pour un controle continu.
        sceneJeu.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                timer.stop();
                stage.setScene(sceneAccueil());
            } else if (e.getCode() == KeyCode.SPACE) {
                rayon.activer(0); // Activer le rayon uniquement lorsque SPACE est pressée
            } else {
                Input.setKeyPressed(e.getCode(), true); // Enregistre la touche appuyée
            }

            long tempsActuel = System.currentTimeMillis();

            // Gestion des touches de triche/débogage
            if (e.getCode() == KeyCode.Q) {
                if (tempsActuel - dernierAppuiQ > DELAI_APPUI_MS) { // Vérifie si le délai est respecté
                    vaisseau.activerModeInvincible(); // Active ou désactive le mode invincible
                    dernierAppuiQ = tempsActuel; // Met à jour le dernier temps d'appui
                }
            } else if (e.getCode() == KeyCode.W) {
                vaisseau.ajouterVie(); // Ajoute une vie
            } else if (e.getCode() == KeyCode.E) {
                rayon.rechargerCompletement(); // Recharge complètement le rayon
            } else if (e.getCode() == KeyCode.I) {
                partie.forcerFinNiveau(); // Force la fin du niveau
            }else if (e.getCode() == KeyCode.D) {
                Debogage.modeDebug = !Debogage.modeDebug;
            }
        });

        sceneJeu.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.SPACE) {
                rayon.desactiver(); // Désactiver le rayon lorsque SPACE est relâchée
            }
            Input.setKeyPressed(e.getCode(), false);
        });
        return sceneJeu;
    }

    private void mettreAJour(double deltaTime) {
        // 1) Mise a jour du joueur et du suivi camera.
        vaisseau.mettreAJour(deltaTime);
        camera.mettreAJour(vaisseau.getX());

        // 2) Gestion du rayon (consommation batterie quand actif, recharge sinon).
        if (rayon.estActif()) {
            rayon.activer(deltaTime);
        } else {
            rayon.recharger(deltaTime);
        }
        rayon.positionner(vaisseau.getX(), vaisseau.getPositionBasOval());

        // 3) Mise a jour des vaches + validation des captures par collision avec le vaisseau.
        for (int i = 0; i < vaches.size(); i++) {
            Vache vache = vaches.get(i);
            vache.mettreAJour(deltaTime, rayon.estActif(), rayon.getX(), rayon.getY(), rayon.getLargeur(), rayon.getHauteur());

            if (vache.collisionAvecVaisseau(vaisseau.getX(), vaisseau.getY(), vaisseau.getLargeurVitre(), vaisseau.getHauteurVaisseau())) {
                vaches.remove(i);
                i--;
                Partie.incrementerVachesCapturees(1);
            }
        }

        // 4) Mise a jour des humains + capture eventuelle par le vaisseau.
        for (int i = 0; i < partie.getHumains().size(); i++) {
            Humain humain = partie.getHumains().get(i);
            humain.mettreAJour(deltaTime, rayon.estActif(), rayon.getX(), rayon.getY(), rayon.getLargeur(), rayon.getHauteur(), vaisseau,camera);

            // Supprimer l'humain s'il touche le vaisseau
            if (humain.collisionAvecVaisseau(vaisseau.getX(), vaisseau.getY(), vaisseau.getLargeurVitre(), vaisseau.getHauteurVaisseau())) {
                partie.getHumains().remove(i);
                i--; // Ajuster l'index après suppression

                partie.humainCapture();
            }
        }

        // 5) Verification des collisions projectiles -> vaisseau.
        for (Humain humain : partie.getHumains()) {
            humain.mettreAJour(deltaTime, rayon.estActif(), rayon.getX(), rayon.getY(), rayon.getLargeur(), rayon.getHauteur(), vaisseau,camera);

            for (Projectile projectile : humain.getProjectilesLances()) {
                if (projectile.collisionAvecVaisseau(vaisseau)) {
                    vaisseau.perdreVie(); // Réduit le nombre de vies
                    humain.getProjectilesLances().remove(projectile); // Supprime le projectile
                    break; // Quitte la boucle après la collision
                }
            }
        }

    }

    private void dessiner(GraphicsContext gc) {
        // Ordre de rendu: decor -> gameplay -> HUD/debug.
        gc.clearRect(0, 0, LARGEUR, HAUTEUR);
        // Dessiner le décor
        decor.dessiner(gc, camera);
        // Dessiner les rayons
        rayon.dessiner(gc, camera);
        // Dessiner le vaisseau
        vaisseau.dessiner(gc, camera);
        // Dessiner les vaches
        for (Vache vache : vaches) {
            vache.dessiner(gc, camera);
        }

        // Dessiner les humains
        for (Humain humain : partie.getHumains()) {
            humain.dessiner(gc, camera);
        }

        // Dessiner la batterie et la partie
        batterie.dessiner(gc);
        partie.dessiner(gc);
        debug.dessiner(gc);
    }


    public void finDePartie() {
        // Arrêter le jeu si nécessaire
        if (jeuEnCours) {
            jeuEnCours = false; // Empêche les appels multiples
            partie.reinitialiserCompteurs(); // Réinitialiser les compteurs
            stage.setScene(sceneAccueil()); // Afficher la scène d'accueil
        }
    }

    public void reinitialiserJeu() {

        decor = new Decor();
        camera = new Camera();
        vaisseau = new Vaisseau(400, 100, camera, this);
        batterie = new Batterie(0.25, 0.20, "batterie.png");
        rayon = new Rayon(100, batterie);
        vaches = new ArrayList<>();
        humains = new ArrayList<>();
        partie = new Partie(vaisseau, vaches, humains);
        debug = new Debogage(vaisseau, rayon, partie,camera);
        jeuEnCours = true;// Réinitialiser l'état du jeu
    }




    public static void main(String[] args) {
        launch();
    }
}