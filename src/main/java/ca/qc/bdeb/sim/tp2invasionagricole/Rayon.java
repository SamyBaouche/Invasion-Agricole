package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Rayon tracteur du vaisseau.
 * Sa hauteur augmente tant qu'il est actif et que la batterie peut etre consommee.
 */
public class Rayon {
    private double x, y; // Position du haut du rayon
    private double largeur, hauteur; // Taille du rayon
    private boolean actif;
    private final double vitesseExtension = 150; // px/s
    private Batterie batterie;

    public Rayon(double largeur, Batterie batterie) {
        this.largeur = largeur;
        this.hauteur = 0;
        this.actif = false;
        this.batterie = batterie;
    }

    public void activer(double deltaTime) {
        if (batterie.consommer(deltaTime)) { // Vérifie si la batterie peut encore consommer
            actif = true;
            hauteur += vitesseExtension * deltaTime; // Augmenter la hauteur
        } else {
            // La batterie vide force la coupure immediate du rayon.
            desactiver(); // Désactiver le rayon si la batterie est vide
        }
    }

    public void desactiver() {
        // A la relache de SPACE, on remet la hauteur a 0 pour eviter un rayon "memorise".
        actif = false;
        hauteur = 0;
    }

    public void positionner(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void dessiner(GraphicsContext gc, Camera camera) {
        if (actif) {
            // Calculer les coordonnées relatives à la caméra
            double ecranX = camera.calculerEcranX(x);
            double ecranY = y;

            // Dessiner le rayon
            gc.setFill(Color.rgb(255, 255, 0, 0.5)); // Couleur jaune translucide
            gc.fillRect(ecranX, ecranY, largeur, hauteur);

            // Mode débogage : Dessiner un rectangle jaune autour du rayon
            if (Debogage.modeDebug) {
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(4);
                gc.strokeRect(ecranX, ecranY, largeur, hauteur);

            }
        }
    }

    public void rechargerCompletement() {
        batterie.rechargerCompletement(); // Recharge complètement la batterie
    }


    public boolean estActif() {
        return actif;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }

    public void recharger(double deltaTime) {
        batterie.recharger(deltaTime);
    }

}
