package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.image.Image;

public class PotDeFleurs extends Projectile {
    private static final double VITESSE_INITIALE = 1000; // Magnitude de la vitesse initiale
    protected static final double GRAVITE = 1000; // Accélération due à la gravité (px/s²)

    public PotDeFleurs(double x, double y, Vaisseau vaisseau) {
        super(x - 31 / 2.0, y - 61 / 2.0, 31, 61); // Centrer le pot de fleurs sur l'humain

        // Calculer la direction vers un point situé 400px au-dessus du vaisseau
        double dx = (vaisseau.getX() + vaisseau.getLargeurVitre() / 2.0) - x; // Centre du vaisseau en X
        double dy = (vaisseau.getY() - 400) - y; // 400px au-dessus du vaisseau en Y

        // Normaliser le vecteur direction et appliquer la vitesse initiale
        double distance = Math.sqrt(dx * dx + dy * dy);
        this.vx = (dx / distance) * VITESSE_INITIALE;
        this.vy = (dy / distance) * VITESSE_INITIALE;
    }

    @Override
    public void mettreAJour(double deltaTime, Vaisseau vaisseau) {
        // Mettre à jour la position en fonction de la vitesse actuelle
        this.x += vx * deltaTime;
        this.y += vy * deltaTime;

        // Appliquer la gravité sur la composante verticale de la vitesse
        this.vy += GRAVITE * deltaTime;
    }

    @Override
    protected Image getImage() {
        // Retourner l'image du pot de fleurs
        return new Image("pot-de-fleurs.png");
    }
}

