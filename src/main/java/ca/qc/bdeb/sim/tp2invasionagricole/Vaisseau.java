package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyCode;

/**
 * Joueur principal: deplacement inertiel, gestion des vies et sequence de chute en fin de partie.
 */
public class Vaisseau extends ObjetJeu {
    private double vx, vy; // Vitesse actuelle
    private double ax, ay; // Accélération appliquée

    private final Image teteExtraterrestre;
    private final Image baseOn;
    private final Image baseOff;

    private boolean enMouvement = false;
    protected final double hauteurVitre = 140;
    protected static final double largeurVitre = 100;

    private final double hauteurBaseVaisseau = 41;
    private static final double MARGE_HAUT = -60;
    private final Camera camera;

    private Main main;

    private int vies ;

    private boolean enChute = false;

    protected boolean modeInvincible = false;

    public Vaisseau(double x, double y, Camera camera, Main main) {
        super(x, y, 100, 181);
        this.vx = 0;
        this.vy = 0;
        this.camera = camera;
        this.main = main;
        this.teteExtraterrestre = new Image("extraterrestre.png");
        this.baseOn = new Image("base-vaisseau-on.png");
        this.baseOff = new Image("base-vaisseau-off.png");
    }

    public void mettreAJour(double deltaTime) {
        if (!enChute) {
            if (vies > 0) {
                // Récupérer les entrées
                boolean left = Input.isKeyPressed(KeyCode.LEFT);
                boolean right = Input.isKeyPressed(KeyCode.RIGHT);
                boolean up = Input.isKeyPressed(KeyCode.UP);
                boolean down = Input.isKeyPressed(KeyCode.DOWN);

                enMouvement = left || right || up || down;

                // Ajuster l'accélération
                // Accélération
                double accelValue = 2000;
                ax = left ? -accelValue : (right ? accelValue : 0);
                ay = up ? -accelValue : (down ? accelValue : 0);

                // Integration simple: v = v + a * dt
                vx += ax * deltaTime;
                vy += ay * deltaTime;

                // Freinage passif quand aucune acceleration n'est appliquee sur un axe.
                double freinage = 500;
                if (ax == 0) vx -= Math.signum(vx) * freinage * deltaTime;
                if (ay == 0) vy -= Math.signum(vy) * freinage * deltaTime;

                // Clamp de vitesse pour garder un controle jouable.
                double maxVitesse = 600;
                vx = Math.max(-maxVitesse, Math.min(maxVitesse, vx));
                vy = Math.max(-maxVitesse, Math.min(maxVitesse, vy));

                final double SEUIL_ARRET = 1; // Vitesse minimale pour considérer un arrêt complet
                if (Math.abs(vx) < SEUIL_ARRET) vx = 0;
                if (Math.abs(vy) < SEUIL_ARRET) vy = 0;

                // Mettre à jour la position
                x += vx * deltaTime;
                y += vy * deltaTime;

                // Contrainte de zone de jeu: horizontalement tout le niveau, verticalement 60% haut de l'ecran.
                x = Math.max(0, Math.min(Decor.LARGEUR_NIVEAU - largeur, x));
                y = Math.max(MARGE_HAUT, Math.min(Main.HAUTEUR * 0.6 - hauteurVitre - 41, y));

                // Synchroniser avec la caméra
                camera.mettreAJour(x);
            } else {
                // Quand les vies atteignent 0, la sequence de chute prend la releve.
                declencherChute();
            }
        } else {
            // Chute libre sans limites de controle pour la transition de fin de partie.
            x += vx * deltaTime;
            y += vy * deltaTime;

            // Si le vaisseau sort de l'écran, arrêter le jeu
            if (y > Main.HAUTEUR) {
                vx = 0;
                vy = 0;
                main.finDePartie(); // Appeler la méthode pour revenir à la scène d'accueil
            }
        }
    }



    public void dessiner(GraphicsContext gc, Camera camera) {
        double ecranX = camera.calculerEcranX(x);
        double ecranY = y;


        // Dessiner la tête
        gc.drawImage(teteExtraterrestre, ecranX + (largeur - teteExtraterrestre.getWidth()) / 2, ecranY + 60);


        // Dessiner la vitre
        gc.setFill(Color.rgb(255, 255, 0, 0.6));
        gc.fillOval(ecranX + (largeur - largeurVitre) / 2, ecranY + 40, largeurVitre, hauteurVitre);

        // Dessiner la base
        Image baseActuelle = enMouvement ? baseOn : baseOff;
        gc.drawImage(baseActuelle, ecranX + (largeur - baseActuelle.getWidth()) / 2, ecranY + hauteurVitre);


        if (Debogage.modeDebug) {
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(4);
            gc.strokeRect(ecranX, ecranY + hauteurBaseVaisseau, largeur, hauteur - hauteurBaseVaisseau );
        }


    }

    public double getPositionBasOval() {
        return y + 35 + hauteurVitre;
    }

    public double getLargeurVitre() {
        return largeurVitre;
    }

    public double getHauteurVaisseau() {
        return hauteurVitre + hauteurBaseVaisseau;
    }

    public void reinitialiser() {
        this.x = 400; // Replacer au centre
        this.y = 100; // Position de départ
        this.vx = 0;
        this.vy = 0;
        this.vies = 4; // Réinitialiser les vies
        this.enChute = false;
    }

    public int getVies() {
        return vies;
    }

    public void perdreVie() {
        // Le mode invincible neutralise toutes les pertes de vie (debug/triche).
        if (!modeInvincible) { // Vérifie si le mode invincible est désactivé
            if (vies > 0) {
                vies--;
            }
            if (vies == 0) {
                declencherChute();
            }
        }
    }

    public void declencherChute() {
        // On force une diagonale aleatoire pour rendre la chute visuellement dynamique.
        enChute = true;
        vx = Math.random() < 0.5 ? -100 : 100; // Chute diagonale aléatoire (gauche ou droite)
        vy = 100; // Vitesse de chute constante en Y
        ax = 0;   // Désactiver les accélérations
        ay = 0;   // Désactiver les accélérations
    }

    public boolean estEnChute() {
        return enChute;
    }

    public void ajouterVie() {
        if (vies < 4) { // Limite maximale de vies, par exemple 15
            vies++;
        }
    }

    public void activerModeInvincible() {
        modeInvincible = !modeInvincible; // Inverse l'état du mode invincible
    }


    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }



}
