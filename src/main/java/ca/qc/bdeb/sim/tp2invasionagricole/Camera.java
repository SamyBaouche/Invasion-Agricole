package ca.qc.bdeb.sim.tp2invasionagricole;

public class Camera {
    private double x; // Position actuelle de la caméra
    private static final double LARGEUR_NIVEAU = Main.LARGEUR * 4;

    public Camera() {
        this.x = 0;
    }

    public void mettreAJour(double vaisseauX) {
        // Calculer les limites gauche et droite pour le vaisseau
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

        // Empêcher la caméra de dépasser les limites du décor
        x = Math.max(0, Math.min(LARGEUR_NIVEAU - Main.LARGEUR, x));
    }

    public double calculerEcranX(double xMonde) {
        return xMonde - x;
    }

    public double getX() {
        return x;
    }
}

