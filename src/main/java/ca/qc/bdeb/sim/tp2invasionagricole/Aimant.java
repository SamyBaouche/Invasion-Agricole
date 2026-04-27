package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.image.Image;

public class Aimant extends Projectile {
    private static final double CHARGE_Q1 = 100; // Charge de l'aimant
    private static final double CHARGE_Q2 = -900; // Charge du vaisseau
    private static final double K = 1500; // Constante de Coulomb
    private static final double MAX_VITESSE = 300; // Vitesse maximale

    public Aimant(double x, double y, Vaisseau vaisseau) {
        // Centrer l'aimant sur l'humain au moment de la création
        super(x, y, 42, 40);
    }

    @Override
    public void mettreAJour(double deltaTime, Vaisseau vaisseau) {
        // Calcul des centres de l'aimant et du vaisseau
        double aimantCentreX = this.x + this.largeur / 2;
        double aimantCentreY = this.y + this.hauteur / 2;
        double vaisseauCentreX = vaisseau.getX() + vaisseau.getLargeurVitre() / 2;
        double vaisseauCentreY = vaisseau.getY() + vaisseau.getHauteurVaisseau() / 2;

        // Différences en X et Y pour calculer la direction
        double dx = vaisseauCentreX - aimantCentreX;
        double dy = vaisseauCentreY - aimantCentreY;

        // Distance euclidienne
        double distance = Math.sqrt(dx * dx + dy * dy);

        // Éviter une division par zéro
        if (distance < 1) {
            distance = 1; // Petite valeur pour éviter une division par zéro
        }

        // Calcul de la force électrique (magnitude)
        double force = (K * Math.abs(CHARGE_Q1) * Math.abs(CHARGE_Q2)) / (distance * distance);

        // Normalisation (vecteur unitaire pour la direction)
        double proportionX = dx / distance;
        double proportionY = dy / distance;

        // Calcul de l'accélération en X et Y
        double ax = force * proportionX;
        double ay = force * proportionY;

        // Mise à jour des vitesses avec les accélérations
        vx += ax * deltaTime;
        vy += ay * deltaTime;

        // Limiter la magnitude de la vitesse pour respecter MAX_VITESSE
        double vitesseMagnitude = Math.sqrt(vx * vx + vy * vy);
        if (vitesseMagnitude > MAX_VITESSE) {
            vx = (vx / vitesseMagnitude) * MAX_VITESSE;
            vy = (vy / vitesseMagnitude) * MAX_VITESSE;
        }

        // Mise à jour des positions
        x += vx * deltaTime;
        y += vy * deltaTime;
    }

    @Override
    protected Image getImage() {
        // Retourne l'image de l'aimant
        return new Image("aimant.png");
    }
}
