package ca.qc.bdeb.sim.tp2invasionagricole;

/**
 * Camera horizontale qui suit le vaisseau avec une zone morte (30%-70% de l'ecran).
 */
public class Camera {
    private double x; // Position actuelle de la caméra
    private static final double LARGEUR_NIVEAU = Main.LARGEUR * 4;

    public Camera() {
        this.x = 0;
    }

    public void mettreAJour(double vaisseauX) {
        // Tant que le vaisseau reste dans cette fenetre, la camera ne bouge pas.
        double limiteGauche = x + Main.LARGEUR * 0.3; // 30% de l'écran à gauche
        double limiteDroite = x + Main.LARGEUR * 0.7 - Vaisseau.largeurVitre; // 70% de l'écran à droite

        // Si le vaisseau dépasse la limite droite
        if (vaisseauX > limiteDroite) {
            x += vaisseauX - limiteDroite;
        }
        // Si le vaisseau dépasse la limite gauche
        else if (vaisseauX < limiteGauche) {
            x -= limiteGauche - vaisseauX;
        }

        // Clamp pour ne jamais afficher de "vide" hors niveau.
        x = Math.max(0, Math.min(LARGEUR_NIVEAU - Main.LARGEUR, x));
    }

    public double calculerEcranX(double xMonde) {
        return xMonde - x;
    }

    public double getX() {
        return x;
    }
}

