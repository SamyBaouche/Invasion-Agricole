package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Entite objectif du jeu: marche au sol, peut etre aspiree par le rayon puis capturee par le vaisseau.
 */
public class Vache extends ObjetJeu {
    protected static final double VITESSE_MONTEE = 100; // px/s pour la montée
    protected static final double GRAVITE = 1000;       // px/s² pour la chute
    private static final double LARGEUR_VACHE = 136;
    private static final double HAUTEUR_VACHE = 134;

    private final double vitesseX;
    private double vitesseY;
    private boolean directionDroite;
    private boolean capturee;
    private boolean enMontee;

    private final Image imageDroite = new Image("vache-droite.png");
    private final Image imageGauche = new Image("vache.png");

    public Vache(double y) {
        super(Math.random() * (Decor.LARGEUR_NIVEAU - LARGEUR_VACHE), y, LARGEUR_VACHE, HAUTEUR_VACHE);
        this.vitesseX = 10 + Math.random() * 40;
        this.directionDroite = Math.random() < 0.5;
        this.capturee = false;
        this.enMontee = false;
        this.vitesseY = 0;
    }

    @Override
    public void dessiner(GraphicsContext gc, Camera camera) {
        double positionRelativeX = camera.calculerEcranX(x);
        if (positionRelativeX + largeur > 0 && positionRelativeX < Main.LARGEUR) {
            Image image = directionDroite ? imageDroite : imageGauche;
            gc.drawImage(image, positionRelativeX, y, largeur, hauteur);

            if (Debogage.modeDebug) {
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(4);
                gc.strokeRect(positionRelativeX, y, largeur, hauteur);
            }

        }
    }
    public void mettreAJour(double deltaTime, boolean rayonActif, double rayonX, double rayonY, double rayonLargeur, double rayonHauteur) {
        // Phase de montee tant que la vache reste dans le rayon actif.
        if (capturee && enMontee) {
            if (rayonActif && estDansLeRayon(rayonX, rayonY, rayonLargeur, rayonHauteur)) {
                vitesseY = -VITESSE_MONTEE;
                y += vitesseY * deltaTime;
            } else {
                enMontee = false;
            }
        }

        if (!enMontee) {
            // Gravite appliquee en permanence hors phase de montee.
            vitesseY += GRAVITE * deltaTime;
            y += vitesseY * deltaTime;

            if (y > Main.HAUTEUR - hauteur) {
                y = Main.HAUTEUR - hauteur;
                vitesseY = 0;
                capturee = false;
            }
        }

        if (!capturee) {
            // Deplacement horizontal autonome avec rebond sur les bords du niveau.
            x += directionDroite ? vitesseX * deltaTime : -vitesseX * deltaTime;

            if (x + largeur >= Decor.LARGEUR_NIVEAU || x <= 0) {
                directionDroite = !directionDroite;
            }

            if (rayonActif && estDansLeRayon(rayonX, rayonY, rayonLargeur, rayonHauteur)) {
                // Passage en mode capture: on stoppe la vitesse verticale avant aspiration.
                capturee = true;
                enMontee = true;
                vitesseY = 0;
            }
        }
    }
    private boolean estDansLeRayon(double rayonX, double rayonY, double rayonLargeur, double rayonHauteur) {
        return x < rayonX + rayonLargeur && x + largeur > rayonX &&
                y < rayonY + rayonHauteur && y + hauteur > rayonY;
    }

    public boolean collisionAvecVaisseau(double vaisseauX, double vaisseauY, double vaisseauLargeur, double vaisseauHauteur) {
        return enMontee &&
                x < vaisseauX + vaisseauLargeur && x + LARGEUR_VACHE > vaisseauX &&
                y < vaisseauY + vaisseauHauteur && y + HAUTEUR_VACHE > vaisseauY;
    }
}
