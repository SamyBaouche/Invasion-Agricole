package ca.qc.bdeb.sim.tp2invasionagricole;

import javafx.scene.image.Image;

import static ca.qc.bdeb.sim.tp2invasionagricole.Main.LARGEUR;

public class Girouette extends Projectile {
    private static final double VITESSE = 500; // Vitesse constante de la girouette

    private static final double LARGEUR_GIROUETTE = 53;
    private static final double HAUTEUR_GIROUETTE = 55;

    private static final double GRAVITE = 1000;



    public Girouette(Humain humain, Vaisseau vaisseau) {
        // Calculer la position centrée de la girouette sur l'humain
        super((humain.getX() + (humain.getLargeur() / 2)) - LARGEUR_GIROUETTE / 2, humain.getY() + humain.getHauteur() / 2 - HAUTEUR_GIROUETTE / 2, LARGEUR_GIROUETTE, HAUTEUR_GIROUETTE);

        // Calculer la direction vers le centre du vaisseau
        double dx = (vaisseau.getX() + vaisseau.getLargeurVitre() / 2) - this.x; // Centre du vaisseau en X
        double dy = (vaisseau.getY() + vaisseau.getHauteurVaisseau() / 2) - this.y; // Centre du vaisseau en Y
        double distance = Math.sqrt(dx * dx + dy * dy);

        // Définir les vitesses vx et vy pour obtenir une magnitude constante
        this.vx = (dx / distance) * VITESSE;
        this.vy = (dy / distance) * VITESSE;
    }

    @Override
    public void mettreAJour(double deltaTime, Vaisseau vaisseau) {
        // Mise à jour de la position de la girouette en fonction des vitesses
        this.x += (vx * deltaTime);
        this.y += (vy * deltaTime);
    }

    @Override
    protected Image getImage() {
        // Retourne l'image de la girouette
        return new Image("girouette.png");
    }


}
