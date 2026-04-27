package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Batterie {
    private double charge; // Entre 0.0 et 1.0
    private final double vitesseDecharge;
    private final double vitesseRecharge;
    private final Image iconeBatterie;

    public Batterie(double vitesseDecharge, double vitesseRecharge, String cheminIcone) {
        this.charge = 1.0; // Charge initiale pleine
        this.vitesseDecharge = vitesseDecharge;
        this.vitesseRecharge = vitesseRecharge;
        this.iconeBatterie = new Image(cheminIcone);
    }

    public boolean consommer(double deltaTime) {
        if (charge > 0) {
            charge -= vitesseDecharge * deltaTime;
            if (charge < 0) {
                charge = 0;
            }
            return true;
        }
        return false; // Batterie vide
    }

    public void recharger(double deltaTime) {
        if (charge < 1.0) {
            charge += vitesseRecharge * deltaTime;
            if (charge > 1.0) {
                charge = 1.0;
            }
        }
    }

    public void rechargerCompletement() {
        charge = 1.0;
    }

    public double getCharge() {
        return charge;
    }

    public boolean estVide() {
        return charge <= 0;
    }

    public void dessiner(GraphicsContext gc) {
        double barreLargeur = 220; // Largeur totale de la barre
        double barreHauteur = 40;  // Hauteur de la barre
        double barreX = 10;        // Position X de la barre
        double barreY = 10;        // Position Y de la barre

        // Définir la couleur de remplissage
        Color couleurRemplissage;
        if (charge == 0) {
            couleurRemplissage = Color.RED;
        } else if (charge < 0.2) {
            couleurRemplissage = Color.RED;
        } else if (charge < 0.5) {
            couleurRemplissage = Color.ORANGE;
        } else {
            couleurRemplissage = Color.YELLOW;
        }

        // Dessiner la partie remplie de la barre
        double remplissageLargeur = barreLargeur * charge;
        gc.setFill(couleurRemplissage);
        gc.fillRect(barreX, barreY, remplissageLargeur, barreHauteur);

        // Dessiner la bordure autour de la barre
        gc.setStroke(couleurRemplissage);
        gc.setLineWidth(2);
        gc.strokeRect(barreX, barreY, barreLargeur, barreHauteur);

        // Dessiner l'image de la batterie
        gc.drawImage(iconeBatterie, 20, 15, 25, 30);
    }
}
