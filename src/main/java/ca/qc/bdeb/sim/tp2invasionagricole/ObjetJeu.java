package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;

/**
 * Classe de base des entites du jeu (position, taille, rendu).
 */
public abstract class ObjetJeu {
    protected double x, y; // Position
    protected double largeur, hauteur; // Taille

    public ObjetJeu(double x, double y, double largeur, double hauteur) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
    }

    public void dessiner(GraphicsContext gc,Camera camera) {
        // Par défaut, rien à dessiner. Les classes dérivées implémenteront cette méthode si nécessaire.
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
}
